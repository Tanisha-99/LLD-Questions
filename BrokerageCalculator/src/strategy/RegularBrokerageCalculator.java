package strategy;

import config.ChargeConfig;
import entities.BrokerageResult;
import entities.Trade;

/** Percentage of the traded amount. */
public class RegularBrokerageCalculator implements BrokerageCalculator {
    private final ChargeConfig config;

    public RegularBrokerageCalculator(ChargeConfig config) {
        this.config = config;
    }

    @Override
    public BrokerageResult calculate(Trade trade) {
        return BrokerageResult.undiscounted(trade.tradedAmount().multiply(config.regularBrokerageRates().get(trade.type())));
    }
}
