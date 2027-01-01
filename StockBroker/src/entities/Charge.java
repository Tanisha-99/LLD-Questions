package entities;

import java.math.BigDecimal;

/**
 * Charges of one side of a trade. finalAmount is what the buyer pays (total plus charges)
 * or what the seller receives (total minus charges).
 */
public record Charge(BigDecimal totalAmount, BigDecimal brokerage, BigDecimal stt,
                     BigDecimal transactionFee, BigDecimal gst, BigDecimal finalAmount) {
}
