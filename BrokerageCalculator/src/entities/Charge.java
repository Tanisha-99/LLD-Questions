package entities;

import java.math.BigDecimal;

/** Final result for one trade. brokerage is the amount after discount. */
public record Charge(String tradeId, BigDecimal brokerage, BigDecimal discount, BigDecimal stt,
                     BigDecimal gst, BigDecimal transactionFee) {
    public BigDecimal total() {
        return brokerage.add(stt).add(gst).add(transactionFee);
    }
}
