package pl.kupony.kupony.shared.resilience;

public class CircuitBreakerOpenException extends RuntimeException {

    public CircuitBreakerOpenException(String name) {
        super("Circuit breaker '%s' is open.".formatted(name));
    }
}
