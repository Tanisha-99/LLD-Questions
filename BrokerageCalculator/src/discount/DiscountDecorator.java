package discount;

import entities.BrokerageResult;
import entities.Trade;
import strategy.BrokerageCalculator;

import java.math.BigDecimal;
import java.util.Objects;

import static validation.Validations.fraction;

/** Wraps a calculator and takes a percentage off whatever it returns. */
public abstract class DiscountDecorator implements BrokerageCalculator {
    private final BrokerageCalculator inner;
    private final BigDecimal discountFraction;

    protected DiscountDecorator(BrokerageCalculator inner, BigDecimal discountFraction) {
        this.inner = Objects.requireNonNull(inner, "inner calculator is null");
        this.discountFraction = fraction("discountFraction", discountFraction);
    }

    @Override
    public BrokerageResult calculate(Trade trade) {
        BrokerageResult result = inner.calculate(trade);
        BigDecimal cut = result.brokerage().multiply(discountFraction);
        return new BrokerageResult(result.brokerage().subtract(cut), result.discount().add(cut));
    }
}
