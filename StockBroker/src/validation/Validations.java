package validation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Validations {
    private Validations() {
    }

    /** Returns the amount with exactly 2 decimals, so equal amounts are also equal by equals(). */
    public static BigDecimal positiveMoney(String name, BigDecimal value) {
        Objects.requireNonNull(value, name + " is null");
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(name + " must have at most 2 decimals: " + value);
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static long positive(String name, long value) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
        return value;
    }

    /** A rate written as a fraction, so 18% is 0.18 and not 18. */
    public static BigDecimal fraction(String name, BigDecimal value) {
        Objects.requireNonNull(value, name + " is null");
        if (value.signum() < 0 || value.compareTo(BigDecimal.ONE) > 0) {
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
}
