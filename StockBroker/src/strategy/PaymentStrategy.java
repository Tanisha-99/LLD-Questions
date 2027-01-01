package strategy;

import java.math.BigDecimal;

/** How money enters the wallet. */
public interface PaymentStrategy {
    /** Collects the amount from the user, or throws PaymentFailedException. */
    void pay(BigDecimal amount);

    /** Identifies the payment source, so a retry from another source counts as a different request. */
    String source();
}
