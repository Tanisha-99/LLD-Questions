package discount;

import strategy.BrokerageCalculator;

import java.math.BigDecimal;

public class FirstNTradeDiscount extends DiscountDecorator {
    public FirstNTradeDiscount(BrokerageCalculator inner, BigDecimal discountFraction) {
        super(inner, discountFraction);
    }
}
