package config;

import enums.StockType;

import java.math.BigDecimal;
import java.util.Map;

import static validation.Validations.fraction;
import static validation.Validations.positiveMoney;

/** Rates are fractions (0.001 = 0.1%). transactionFee is a flat rupee amount per order. */
public record ChargeConfig(Map<StockType, BigDecimal> brokerageRates,
                           Map<StockType, BigDecimal> sttRates,
                           BigDecimal gstRate,
                           BigDecimal transactionFee) {
    public ChargeConfig {
        brokerageRates = Map.copyOf(brokerageRates);
        sttRates = Map.copyOf(sttRates);
        // Fail at startup, not on the first trade of a type that has no rate.
        for (StockType type : StockType.values()) {
            fraction("brokerageRates." + type, brokerageRates.get(type));
            fraction("sttRates." + type, sttRates.get(type));
        }
        fraction("gstRate", gstRate);
        transactionFee = positiveMoney("transactionFee", transactionFee);
    }
}
