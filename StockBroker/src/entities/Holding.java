package entities;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Immutable. reservedQuantity is the part of quantity held for open sell orders. */
public record Holding(Stock stock, long quantity, long reservedQuantity, BigDecimal avgBuyPrice) {
    public long availableQuantity() {
        return quantity - reservedQuantity;
    }

    public Holding add(long boughtQuantity, BigDecimal price) {
        long newQuantity = quantity + boughtQuantity;
        BigDecimal cost = avgBuyPrice.multiply(BigDecimal.valueOf(quantity))
                .add(price.multiply(BigDecimal.valueOf(boughtQuantity)));
        return new Holding(stock, newQuantity, reservedQuantity,
                cost.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP));
    }

    public Holding reserve(long quantityToSell) {
        return new Holding(stock, quantity, reservedQuantity + quantityToSell, avgBuyPrice);
    }

    public Holding release(long unsoldQuantity) {
        return new Holding(stock, quantity, reservedQuantity - unsoldQuantity, avgBuyPrice);
    }

    public Holding removeReserved(long soldQuantity) {
        return new Holding(stock, quantity - soldQuantity, reservedQuantity - soldQuantity, avgBuyPrice);
    }
}
