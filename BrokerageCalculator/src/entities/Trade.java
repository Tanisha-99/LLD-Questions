package entities;

import enums.Plan;
import enums.TradeSide;
import enums.TradeType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import static validation.Validations.nonBlank;

public record Trade(String tradeId, String userId, TradeType type, TradeSide tradeSide,
                    BigDecimal tradedAmount, Plan plan, LocalDate tradedDate) {
    public Trade {
        nonBlank("tradeId", tradeId);
        nonBlank("userId", userId);
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(tradeSide, "tradeSide");
        Objects.requireNonNull(tradedAmount, "tradedAmount");
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(tradedDate, "tradedDate");
        if (tradedAmount.signum() <= 0) {
            throw new IllegalArgumentException("tradedAmount must be positive: " + tradedAmount);
        }
    }
}
