package entities;

import java.math.BigDecimal;

/** brokerage is what is payable, discount is what was taken off. */
public record BrokerageResult(BigDecimal brokerage, BigDecimal discount) {
    public static BrokerageResult undiscounted(BigDecimal brokerage) {
        return new BrokerageResult(brokerage, BigDecimal.ZERO);
    }
}
