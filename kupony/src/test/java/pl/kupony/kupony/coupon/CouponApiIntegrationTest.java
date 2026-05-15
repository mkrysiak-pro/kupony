package pl.kupony.kupony.coupon;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.kupony.kupony.coupon.application.CouponService;
import pl.kupony.kupony.coupon.application.CouponUsageLimitReachedException;
import pl.kupony.kupony.coupon.application.CreateCouponCommand;
import pl.kupony.kupony.coupon.application.RedeemCouponCommand;
import pl.kupony.kupony.coupon.domain.Coupon;
import pl.kupony.kupony.coupon.domain.CountryCode;
import pl.kupony.kupony.coupon.domain.IpAddress;
import pl.kupony.kupony.coupon.domain.CouponRedemptionRepository;
import pl.kupony.kupony.coupon.domain.CouponRepository;
import pl.kupony.kupony.coupon.infrastructure.geolocation.GeoLocationService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(CouponApiIntegrationTest.TestGeoLocationConfiguration.class)
class CouponApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponRedemptionRepository redemptionRepository;

    @Autowired
    private CouponService couponService;

    @Autowired
    private TestGeoLocationService geoLocationService;

    @BeforeEach
    void setUp() {
        geoLocationService.setCountryCode("PL");
    }

    @AfterEach
    void cleanDatabase() {
        redemptionRepository.deleteAll();
        couponRepository.deleteAll();
    }

    @Test
    void createsCoupon() throws Exception {
        mockMvc.perform(post("/api/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "code", "WIOSNA",
                                "maxUsages", 10,
                                "countryCode", "pl"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("WIOSNA"))
                .andExpect(jsonPath("$.maxUsages").value(10))
                .andExpect(jsonPath("$.currentUsages").value(0))
                .andExpect(jsonPath("$.countryCode").value("PL"));
    }

    @Test
    void rejectsDuplicatedCouponCodeIgnoringCase() throws Exception {
        createCoupon("WIOSNA", 10, "PL");

        mockMvc.perform(post("/api/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "code", "wiosna",
                                "maxUsages", 10,
                                "countryCode", "PL"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COUPON_ALREADY_EXISTS"));
    }

    @Test
    void redeemsCouponForMatchingCountry() throws Exception {
        createCoupon("WIOSNA", 2, "PL");

        mockMvc.perform(post("/api/coupon-redemptions")
                        .header("X-Forwarded-For", "8.8.8.8")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "couponCode", "wiosna",
                                "userId", "user-1"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.couponCode").value("WIOSNA"))
                .andExpect(jsonPath("$.userId").value("user-1"))
                .andExpect(jsonPath("$.countryCode").value("PL"))
                .andExpect(jsonPath("$.currentUsages").value(1))
                .andExpect(jsonPath("$.maxUsages").value(2))
                .andExpect(jsonPath("$.status").value("REDEEMED"));
    }

    @Test
    void rejectsUnknownCoupon() throws Exception {
        mockMvc.perform(post("/api/coupon-redemptions")
                        .header("X-Forwarded-For", "8.8.8.8")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "couponCode", "MISSING",
                                "userId", "user-1"
                        ))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COUPON_NOT_FOUND"));
    }

    @Test
    void rejectsRedemptionFromDifferentCountry() throws Exception {
        createCoupon("WIOSNA", 2, "DE");
        geoLocationService.setCountryCode("PL");

        mockMvc.perform(post("/api/coupon-redemptions")
                        .header("X-Forwarded-For", "8.8.8.8")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "couponCode", "WIOSNA",
                                "userId", "user-1"
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COUPON_COUNTRY_MISMATCH"));
    }

    @Test
    void rejectsSecondRedemptionBySameUser() throws Exception {
        createCoupon("WIOSNA", 2, "PL");
        redeem("WIOSNA", "user-1").andExpect(status().isCreated());

        redeem("WIOSNA", "user-1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COUPON_ALREADY_REDEEMED"));
    }

    @Test
    void rejectsRedemptionAfterUsageLimitIsReached() throws Exception {
        UUID couponId = createCoupon("WIOSNA", 1, "PL");
        redeem("WIOSNA", "user-1").andExpect(status().isCreated());

        redeem("WIOSNA", "user-2")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COUPON_USAGE_LIMIT_REACHED"));

        Coupon coupon = couponRepository.findById(couponId).orElseThrow();
        assertThat(coupon.getCurrentUsages()).isEqualTo(1);
        assertThat(redemptionRepository.countByCouponId(couponId)).isEqualTo(1);
    }

    @Test
    void validatesCreateCouponRequest() throws Exception {
        mockMvc.perform(post("/api/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "code", " ",
                                "maxUsages", 0,
                                "countryCode", "POL"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details.code").exists())
                .andExpect(jsonPath("$.details.maxUsages").exists())
                .andExpect(jsonPath("$.details.countryCode").exists());
    }

    @Test
    void concurrentRedemptionsNeverExceedCouponLimit() throws Exception {
        Coupon coupon = couponService.createCoupon(new CreateCouponCommand("LIMITED", 5, "PL"));
        int attempts = 20;
        CountDownLatch start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(attempts);

        try {
            var futures = IntStream.range(0, attempts)
                    .mapToObj(userIndex -> executor.submit(() -> {
                        assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
                        try {
                            couponService.redeemCoupon(new RedeemCouponCommand(
                                    "limited",
                                    "user-" + userIndex,
                                    "8.8.8." + userIndex
                            ));
                            return true;
                        } catch (CouponUsageLimitReachedException exception) {
                            return false;
                        }
                    }))
                    .toList();

            start.countDown();

            int successfulRedemptions = 0;
            for (Future<Boolean> future : futures) {
                if (future.get(5, TimeUnit.SECONDS)) {
                    successfulRedemptions++;
                }
            }

            Coupon refreshedCoupon = couponRepository.findById(coupon.getId()).orElseThrow();
            assertThat(successfulRedemptions).isEqualTo(5);
            assertThat(refreshedCoupon.getCurrentUsages()).isEqualTo(5);
            assertThat(redemptionRepository.countByCouponId(coupon.getId())).isEqualTo(5);
        } finally {
            executor.shutdownNow();
        }
    }

    private UUID createCoupon(String code, int maxUsages, String countryCode) throws Exception {
        String response = mockMvc.perform(post("/api/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "code", code,
                                "maxUsages", maxUsages,
                                "countryCode", countryCode
                        ))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode body = objectMapper.readTree(response);
        return UUID.fromString(body.get("id").asText());
    }

    private org.springframework.test.web.servlet.ResultActions redeem(String couponCode, String userId) throws Exception {
        return mockMvc.perform(post("/api/coupon-redemptions")
                .header("X-Forwarded-For", "8.8.8.8")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "couponCode", couponCode,
                        "userId", userId
                ))));
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    @TestConfiguration
    static class TestGeoLocationConfiguration {

        @Bean
        @Primary
        TestGeoLocationService testGeoLocationService() {
            return new TestGeoLocationService();
        }
    }

    static class TestGeoLocationService implements GeoLocationService {

        private final AtomicReference<String> countryCode = new AtomicReference<>("PL");

        void setCountryCode(String countryCode) {
            this.countryCode.set(countryCode);
        }

        @Override
        public CountryCode resolveCountryCode(IpAddress ipAddress) {
            return CountryCode.of(countryCode.get());
        }
    }
}
