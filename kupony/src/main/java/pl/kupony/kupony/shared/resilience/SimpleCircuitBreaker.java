package pl.kupony.kupony.shared.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Supplier;

@Component
public class SimpleCircuitBreaker {

    private final String name;
    private final Clock clock;
    private final int failureThreshold;
    private final Duration openDuration;

    private State state = State.CLOSED;
    private int consecutiveFailures;
    private Instant openUntil = Instant.EPOCH;

    public SimpleCircuitBreaker(
            Clock clock,
            @Value("${kupony.geolocation.circuit-breaker.name:ip-api}") String name,
            @Value("${kupony.geolocation.circuit-breaker.failure-threshold:3}") int failureThreshold,
            @Value("${kupony.geolocation.circuit-breaker.open-duration:30s}") Duration openDuration
    ) {
        this.clock = clock;
        this.name = name;
        this.failureThreshold = Math.max(1, failureThreshold);
        this.openDuration = openDuration;
    }

    public synchronized <T> T execute(Supplier<T> action) {
        if (!canAttemptCall()) {
            throw new CircuitBreakerOpenException(name);
        }

        try {
            T result = action.get();
            recordSuccess();
            return result;
        } catch (RuntimeException exception) {
            recordFailure();
            throw exception;
        }
    }

    private boolean canAttemptCall() {
        if (state != State.OPEN) {
            return true;
        }

        if (Instant.now(clock).isBefore(openUntil)) {
            return false;
        }

        state = State.HALF_OPEN;
        return true;
    }

    private void recordSuccess() {
        consecutiveFailures = 0;
        state = State.CLOSED;
    }

    private void recordFailure() {
        consecutiveFailures++;
        if (state == State.HALF_OPEN || consecutiveFailures >= failureThreshold) {
            state = State.OPEN;
            openUntil = Instant.now(clock).plus(openDuration);
        }
    }

    private enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }
}
