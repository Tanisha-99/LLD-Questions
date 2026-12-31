package services;

import config.ChargeConfig;
import entities.BrokerageResult;
import entities.Charge;
import entities.Trade;
import enums.TradeSide;
import factory.BrokerageCalculatorFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class TradeChargeService {
    private final ChargeConfig config;
    private final BrokerageCalculatorFactory factory;

    public TradeChargeService(ChargeConfig config, BrokerageCalculatorFactory factory) {
        this.config = Objects.requireNonNull(config, "config is null");
        this.factory = Objects.requireNonNull(factory, "factory is null");
    }

    public Charge calculateCharges(Trade trade) {
        BrokerageResult result = factory.create(trade).calculate(trade);
        BigDecimal brokerage = round(result.brokerage());
        // Derived from the rounded gross, so brokerage + discount always adds up to it.
        BigDecimal discount = round(result.brokerage().add(result.discount())).subtract(brokerage);

        BigDecimal stt = trade.tradeSide() == TradeSide.SELL
                ? round(trade.tradedAmount().multiply(config.sttRates().get(trade.type())))
                : round(BigDecimal.ZERO);
        BigDecimal transactionFee = round(config.transactionFee());
        // GST is charged on the services (brokerage and transaction fee), not on STT.
        BigDecimal gst = round(brokerage.add(transactionFee).multiply(config.gstRate()));

        return new Charge(trade.tradeId(), brokerage, discount, stt, gst, transactionFee);
    }

    private static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
