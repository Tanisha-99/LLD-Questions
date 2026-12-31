package strategy;

import config.ChargeConfig;
import entities.BrokerageResult;
import entities.Trade;

/** Flat fee that depends on the trade type. */
public class ProBrokerageCalculator implements BrokerageCalculator {
    private final ChargeConfig config;

    public ProBrokerageCalculator(ChargeConfig config) {
        this.config = config;
    }

    @Override
    public BrokerageResult calculate(Trade trade) {
        return BrokerageResult.undiscounted(config.proBrokerageFees().get(trade.type()));
    }
}
