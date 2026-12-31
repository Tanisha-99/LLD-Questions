package discount;

import entities.Trade;
import strategy.BrokerageCalculator;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static validation.Validations.fraction;
import static validation.Validations.noNulls;

/**
 * Decides which discounts apply to a trade:
 * - at most one of festival / day-wise, festival first
 * - a user's first N trades (ever, not per day) stacks on top of either
 */
public class DiscountManager {
    private final Map<LocalDate, BigDecimal> festivalDiscounts;
    private final Map<DayOfWeek, BigDecimal> dayWiseDiscounts;
    private final int firstN;
    private final BigDecimal firstNDiscount;

    // userId -> ids of that user's trades that took a first-N slot (never more than firstN)
    private final Map<String, Set<String>> firstNTrades = new ConcurrentHashMap<>();

    public DiscountManager(Map<LocalDate, BigDecimal> festivalDiscounts,
                           Map<DayOfWeek, BigDecimal> dayWiseDiscounts,
                           int firstN, BigDecimal firstNDiscount) {
        this.festivalDiscounts = noNulls("festivalDiscounts", festivalDiscounts);
        this.dayWiseDiscounts = noNulls("dayWiseDiscounts", dayWiseDiscounts);
        this.festivalDiscounts.forEach((date, value) -> fraction("festivalDiscounts." + date, value));
        this.dayWiseDiscounts.forEach((day, value) -> fraction("dayWiseDiscounts." + day, value));
        if (firstN < 0) {
            throw new IllegalArgumentException("firstN must not be negative: " + firstN);
        }
        this.firstN = firstN;
        this.firstNDiscount = fraction("firstNDiscount", firstNDiscount);
    }

    public BrokerageCalculator applyDiscounts(BrokerageCalculator calculator, Trade trade) {
        BigDecimal festival = festivalDiscounts.get(trade.tradedDate());
        BigDecimal dayWise = dayWiseDiscounts.get(trade.tradedDate().getDayOfWeek());

        if (festival != null) {
            calculator = new FestivalDayDiscount(calculator, festival);
        } else if (dayWise != null) {
            calculator = new DayWiseDiscount(calculator, dayWise);
        }

        if (claimFirstNSlot(trade)) {
            calculator = new FirstNTradeDiscount(calculator, firstNDiscount);
        }
        return calculator;
    }

    // Recalculating the same tradeId keeps its discount and never uses up another slot.
    private boolean claimFirstNSlot(Trade trade) {
        Set<String> claimed = firstNTrades.computeIfAbsent(trade.userId(), id -> new HashSet<>());
        // Check and add must happen together, or two concurrent trades could both take the last slot.
        synchronized (claimed) {
            if (claimed.contains(trade.tradeId())) {
                return true;
            }
            if (claimed.size() >= firstN) {
                return false;
            }
            claimed.add(trade.tradeId());
            return true;
        }
    }
}
