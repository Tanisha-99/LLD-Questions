import config.ChargeConfig;
import discount.DiscountManager;
import entities.Charge;
import entities.Trade;
import enums.Plan;
import enums.TradeSide;
import enums.TradeType;
import factory.BrokerageCalculatorFactory;
import services.TradeChargeService;

void main() {
    ChargeConfig config = new ChargeConfig(
            Map.of(TradeType.EQUITY_DELIVERY, amount("0.005"),
                    TradeType.EQUITY_INTRADAY, amount("0.0005"),
                    TradeType.FNO, amount("0.0003")),
            Map.of(TradeType.EQUITY_DELIVERY, amount("30"),
                    TradeType.EQUITY_INTRADAY, amount("20"),
                    TradeType.FNO, amount("25")),
            amount("10"),
            Map.of(TradeType.EQUITY_DELIVERY, amount("0.001"),
                    TradeType.EQUITY_INTRADAY, amount("0.00025"),
                    TradeType.FNO, amount("0.000625")),
            amount("0.18"),
            amount("5"));

    LocalDate friday = LocalDate.of(2026, 12, 18);
    LocalDate christmas = LocalDate.of(2026, 12, 25); // also a Friday
    LocalDate monday = LocalDate.of(2026, 12, 28);

    DiscountManager discounts = new DiscountManager(
            Map.of(christmas, amount("0.50")),
            Map.of(DayOfWeek.FRIDAY, amount("0.20")),
            2, amount("0.10"));

    TradeChargeService service =
            new TradeChargeService(config, new BrokerageCalculatorFactory(config, discounts));

    print("Regular, first trade of the day",
            service.calculateCharges(trade("T1", TradeType.EQUITY_DELIVERY, TradeSide.BUY, Plan.REGULAR, monday)));
    print("Pro, sell (STT applies)",
            service.calculateCharges(trade("T2", TradeType.EQUITY_INTRADAY, TradeSide.SELL, Plan.PRO, monday)));
    print("Ultra, third trade (no first-N)",
            service.calculateCharges(trade("T3", TradeType.FNO, TradeSide.BUY, Plan.ULTRA, monday)));
    print("Regular, Friday: day-wise only (first-N used up)",
            service.calculateCharges(trade("T4", TradeType.EQUITY_DELIVERY, TradeSide.BUY, Plan.REGULAR, friday)));
    print("Regular, Christmas: festival beats day-wise",
            service.calculateCharges(trade("T5", TradeType.EQUITY_DELIVERY, TradeSide.BUY, Plan.REGULAR, christmas)));
    print("New user on Christmas: festival + first-N",
            service.calculateCharges(new Trade("T6", "user-2", TradeType.EQUITY_DELIVERY, TradeSide.BUY,
                    amount("100000"), Plan.REGULAR, christmas)));
}

BigDecimal amount(String value) {
    return new BigDecimal(value);
}

Trade trade(String id, TradeType type, TradeSide side, Plan plan, LocalDate date) {
    return new Trade(id, "user-1", type, side, amount("100000"), plan, date);
}

void print(String scenario, Charge charge) {
    IO.println(scenario);
    IO.println("  " + charge + " total=" + charge.total());
}

/*

Requirements

1. brokerage for every trade type - equity, intraday, F&O

2. brokerage based on plan
- Regular - % of traded amount
- pro - flat fee based on trade type
- ultra - flat fee for every trade

3. can provide brokerage discount on particular days
- types of discount - DayWiseDiscount, FirstNTradeDiscount, FestivalDayDiscount
-  FirstNTradeDiscount can be clubbed with either 2
- preference of other two FestivalDayDiscount then DayWiseDiscount

3. Add STT on sell , again depending on type
4. GST
5. transaction fee

Entities

1. Trade type enum - EQUITY_DELIVERY, EQUITY_INTRADAY, F&O
2. Charge - final result
3. Plam enum - REGULAR, PRO, ULTRA
4. Brokerage Calculator Strategy Interface
5. RegularBrokerageCalculator
6. ProBrokerageCalculator
7. UltraBrokerageCalculator
8. Trade - tradeId, type, tradeSide, tradedAmount, plan, tradedDate
9. Trade side enum - BUY, SELL
10. TradeChargeService - the one that ochestrates the entire thing
11. DiscountManager
12 ChargeConfig - to keep all rates regularBrokerageRates, proBrokerageFees, ultraBrokerageFee, sttRates, gstRate,transactionFee


Strategy pattern for brokerage calculator
Decorator for discount
Factory for calculator creation
 */
