package strategy;

import entities.BrokerageResult;
import entities.Trade;

public interface BrokerageCalculator {
    BrokerageResult calculate(Trade trade);
}
