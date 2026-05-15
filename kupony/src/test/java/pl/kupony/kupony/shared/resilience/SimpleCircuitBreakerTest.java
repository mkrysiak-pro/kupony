package pl.kupony.kupony.shared.resilience;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimpleCircuitBreakerTest {

    @Test
    void opensAfterConfiguredNumberOfFailuresAndAllowsHalfOpenRetryAfterTimeout() {
        MutableClock clock = new MutableClock(Instant.parse("2026-05-13T10:00:00Z"));
        SimpleCircuitBreaker circuitBreaker = new SimpleCircuitBreaker(
                clock,
                "test-breaker",
                2,
                Duration.ofSeconds(10)
        );

        assertThatThrownBy(() -> circuitBreaker.execute(() -> failCall()))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> circuitBreaker.execute(() -> failCall()))
                .isInstanceOf(IllegalStateException.class);

        AtomicBoolean attemptedWhileOpen = new AtomicBoolean(false);
        assertThatThrownBy(() -> circuitBreaker.execute(() -> {
            attemptedWhileOpen.set(true);
            return "not-called";
        })).isInstanceOf(CircuitBreakerOpenException.class);
        assertThat(attemptedWhileOpen).isFalse();

        clock.advance(Duration.ofSeconds(10));

        String result = circuitBreaker.execute(() -> "recovered");

        assertThat(result).isEqualTo("recovered");
    }

    private String failCall() {
        throw new IllegalStateException("Remote service failed.");
    }

    private static final class MutableClock extends Clock {

        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        private void advance(Duration duration) {
            instant = instant.plus(duration);
        }
    }
}
