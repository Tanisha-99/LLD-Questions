package discount;

import strategy.BrokerageCalculator;

import java.math.BigDecimal;

public class DayWiseDiscount extends DiscountDecorator {
    public DayWiseDiscount(BrokerageCalculator inner, BigDecimal discountFraction) {
        super(inner, discountFraction);
    }
}
