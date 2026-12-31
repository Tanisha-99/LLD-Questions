package factory;

import config.ChargeConfig;
import discount.DiscountManager;
import entities.Trade;
import enums.Plan;
import strategy.BrokerageCalculator;
import strategy.ProBrokerageCalculator;
import strategy.RegularBrokerageCalculator;
import strategy.UltraBrokerageCalculator;

import java.util.Objects;

public class BrokerageCalculatorFactory {
    private final ChargeConfig config;

    private final DiscountManager discountManager;

    public BrokerageCalculatorFactory(ChargeConfig config, DiscountManager discountManager) {
        this.config = Objects.requireNonNull(config, "config is null");
        this.discountManager = Objects.requireNonNull(discountManager, "discountManager is null");
    }

    /** The plan's calculator, wrapped in every discount that applies to this trade. */
    public BrokerageCalculator create(Trade trade) {
        return discountManager.applyDiscounts(createBase(trade.plan()), trade);
    }

    private BrokerageCalculator createBase(Plan plan) {
        return switch (plan) {
            case REGULAR -> new RegularBrokerageCalculator(config);
            case PRO -> new ProBrokerageCalculator(config);
            case ULTRA -> new UltraBrokerageCalculator(config);
        };
    }
}
