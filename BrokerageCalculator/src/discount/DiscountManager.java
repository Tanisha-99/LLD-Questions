package discount;

import entities.Trade;
import strategy.BrokerageCalculator;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static validation.Validations.fraction;
import static validation.Validations.noNulls;

/**
 * Decides which discounts apply to a trade:
 * - at most one of festival / day-wise, festival first
 * - first-N trades of the day (per user) stacks on top of either
 */
public class DiscountManager {
    private final Map<LocalDate, BigDecimal> festivalDiscounts;
    private final Map<DayOfWeek, BigDecimal> dayWiseDiscounts;
    private final int firstN;
    private final BigDecimal firstNDiscount;

    // user + date -> (tradeId -> position of that trade in the day)
    private final Map<UserDay, Map<String, Integer>> tradePositions = new ConcurrentHashMap<>();

    private record UserDay(String userId, LocalDate date) {
    }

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

        if (positionInDay(trade) <= firstN) {
            calculator = new FirstNTradeDiscount(calculator, firstNDiscount);
        }
        return calculator;
    }

    // Recalculating the same tradeId returns the same position, so it never uses up another slot.
    private int positionInDay(Trade trade) {
        int[] position = new int[1];
        tradePositions.compute(new UserDay(trade.userId(), trade.tradedDate()), (key, positions) -> {
            if (positions == null) {
                positions = new HashMap<>();
            }
            int next = positions.size() + 1;
            position[0] = positions.computeIfAbsent(trade.tradeId(), id -> next);
            return positions;
        });
        return position[0];
    }
}
