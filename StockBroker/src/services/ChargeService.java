package services;

import config.ChargeConfig;
import entities.Charge;
import entities.Order;
import enums.OrderType;
import enums.StockType;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ChargeService {
    private final ChargeConfig config;

    public ChargeService(ChargeConfig config) {
        this.config = config;
    }

    /**
     * Charges for filling the given quantity of the order at the given price.
     *
     * Every charge is rounded down. That way the charges of many partial fills never add up to more
     * than the charge of one full fill, which is the amount a buy order reserves.
     */
    public Charge calculate(Order order, BigDecimal price, long quantity) {
        StockType stockType = order.getStock().type();
        boolean sell = order.getOrderType() == OrderType.SELL;

        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
        BigDecimal brokerage = round(total.multiply(config.brokerageRates().get(stockType)));
        BigDecimal stt = sell ? round(total.multiply(config.sttRates().get(stockType))) : round(BigDecimal.ZERO);

        BigDecimal transactionFee = config.transactionFee().subtract(order.getTransactionFeePaid());
        if (sell) {
            transactionFee = transactionFee.min(affordableFee(total, brokerage, stt));
        }
        // GST is charged on the services (brokerage and transaction fee), not on STT.
        BigDecimal gst = round(brokerage.add(transactionFee).multiply(config.gstRate()));

        BigDecimal charges = brokerage.add(stt).add(transactionFee).add(gst);
        return new Charge(total, brokerage, stt, transactionFee, gst,
                sell ? total.subtract(charges) : total.add(charges));
    }

    /**
     * A small partial fill may sell for less than the flat fee. The seller's proceeds must not go
     * negative, so this fill pays what it can and the rest of the fee stays due for the next fill.
     */
    private BigDecimal affordableFee(BigDecimal total, BigDecimal brokerage, BigDecimal stt) {
        BigDecimal withGst = BigDecimal.ONE.add(config.gstRate());
        BigDecimal left = total.subtract(stt).subtract(brokerage.multiply(withGst));
        return left.divide(withGst, 2, RoundingMode.DOWN).max(round(BigDecimal.ZERO));
    }

    private static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.DOWN);
    }
}
