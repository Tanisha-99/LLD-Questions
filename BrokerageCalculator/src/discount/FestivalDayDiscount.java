package discount;

import strategy.BrokerageCalculator;

import java.math.BigDecimal;

public class FestivalDayDiscount extends DiscountDecorator {
    public FestivalDayDiscount(BrokerageCalculator inner, BigDecimal discountFraction) {
        super(inner, discountFraction);
    }
}
