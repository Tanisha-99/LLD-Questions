package entities;

import java.math.BigDecimal;

/** Buyer and seller are charged differently (only the seller pays STT), so each side has its own charge. */
public record Trade(String id, String buyOrderId, String sellOrderId, BigDecimal executionPrice,
                    long quantity, Charge buyCharge, Charge sellCharge) {
}
