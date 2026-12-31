package strategy;

import config.ChargeConfig;
import entities.BrokerageResult;
import entities.Trade;

/** Same flat fee for every trade. */
public class UltraBrokerageCalculator implements BrokerageCalculator {
    private final ChargeConfig config;

    public UltraBrokerageCalculator(ChargeConfig config) {
        this.config = config;
    }

    @Override
    public BrokerageResult calculate(Trade trade) {
        return BrokerageResult.undiscounted(config.ultraBrokerageFee());
    }
}
