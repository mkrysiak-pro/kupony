## Run

```bash
./gradlew bootRun
```

## Docker

Build and run the application with Docker Compose:

```bash
docker compose up --build
```

The API will be available at `http://localhost:8080`.

H2 console is enabled at `/h2-console`. The default JDBC URL is:

```text
jdbc:h2:mem:kupony
```

## Test

```bash
./gradlew test
```

The integration tests cover coupon creation, case-insensitive uniqueness, country validation, per-user redemption, usage limits and concurrent redemption attempts.

## Configuration

Geolocation circuit breaker defaults:

```yaml
kupony:
  geolocation:
    circuit-breaker:
      failure-threshold: 3
      open-duration: 30s
```

## API

Create coupon:

```http
POST /api/coupons
Content-Type: application/json

{
  "code": "WIOSNA",
  "maxUsages": 100,
  "countryCode": "PL"
}
```

Redeem coupon:

```http
POST /api/coupon-redemptions
Content-Type: application/json
X-Forwarded-For: 8.8.8.8

{
  "couponCode": "wiosna",
  "userId": "user-123"
}
```
