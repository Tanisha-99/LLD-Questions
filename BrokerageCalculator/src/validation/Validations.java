package validation;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public final class Validations {
    private Validations() {
    }

    public static BigDecimal nonNegative(String name, BigDecimal value) {
        Objects.requireNonNull(value, name + " is null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative: " + value);
        }
        return value;
    }

    /** A rate or discount written as a fraction, so 18% is 0.18 and not 18. */
    public static BigDecimal fraction(String name, BigDecimal value) {
        nonNegative(name, value);
        if (value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(name + " must be between 0 and 1: " + value);
        }
        return value;
    }

    public static String nonBlank(String name, String value) {
        Objects.requireNonNull(value, name + " is null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " is blank");
        }
        return value;
    }

    /** Rejects a null map, null keys and null values with a message naming the culprit. */
    public static <K, V> Map<K, V> noNulls(String name, Map<K, V> map) {
        Objects.requireNonNull(map, name + " is null");
        map.forEach((key, value) -> {
            Objects.requireNonNull(key, name + " has a null key");
            Objects.requireNonNull(value, name + " has a null value for " + key);
        });
        return Map.copyOf(map);
    }
}
