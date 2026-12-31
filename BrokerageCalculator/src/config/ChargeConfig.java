package config;

import enums.TradeType;

import java.math.BigDecimal;
import java.util.Map;

import static validation.Validations.fraction;
import static validation.Validations.nonNegative;
import static validation.Validations.noNulls;

/**
 * All rates in one place. Rates are fractions (0.001 = 0.1%), fees are rupee amounts.
 */
public record ChargeConfig(Map<TradeType, BigDecimal> regularBrokerageRates,
                           Map<TradeType, BigDecimal> proBrokerageFees,
                           BigDecimal ultraBrokerageFee,
                           Map<TradeType, BigDecimal> sttRates,
                           BigDecimal gstRate,
                           BigDecimal transactionFee) {
    public ChargeConfig {
        regularBrokerageRates = complete("regularBrokerageRates", regularBrokerageRates);
        proBrokerageFees = complete("proBrokerageFees", proBrokerageFees);
        sttRates = complete("sttRates", sttRates);

        regularBrokerageRates.forEach((type, rate) -> fraction("regularBrokerageRates." + type, rate));
        proBrokerageFees.forEach((type, fee) -> nonNegative("proBrokerageFees." + type, fee));
        sttRates.forEach((type, rate) -> fraction("sttRates." + type, rate));
        nonNegative("ultraBrokerageFee", ultraBrokerageFee);
        fraction("gstRate", gstRate);
        nonNegative("transactionFee", transactionFee);
    }

    // Fail at startup, not on the first trade of a type that has no rate.
    private static Map<TradeType, BigDecimal> complete(String name, Map<TradeType, BigDecimal> values) {
        Map<TradeType, BigDecimal> copy = noNulls(name, values);
        for (TradeType type : TradeType.values()) {
            if (!copy.containsKey(type)) {
                throw new IllegalArgumentException(name + " has no entry for " + type);
            }
        }
        return copy;
    }
}
