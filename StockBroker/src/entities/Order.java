package entities;

import enums.OrderStatus;
import enums.OrderType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import static validation.Validations.positive;
import static validation.Validations.positiveMoney;

/**
 * Once submitted for matching, an order changes only under its stock's lock.
 * The volatile fields let other threads read progress without that lock.
 */
public class Order {
    private final String id = UUID.randomUUID().toString();
    private final String userId;
    private final Stock stock;
    private final OrderType orderType;
    private final BigDecimal price;
    private final long quantity;
    private final Instant createdAt = Instant.now();
    private volatile long remainingQuantity;
    private volatile OrderStatus orderStatus = OrderStatus.OPEN;

    // Money still held in the wallet for this order. Stays zero for a sell.
    private BigDecimal reservedAmount = new BigDecimal("0.00");
    // The flat fee is per order, so later fills must know how much was already collected.
    private BigDecimal transactionFeePaid = new BigDecimal("0.00");

    public Order(String userId, Stock stock, OrderType orderType, BigDecimal price, long quantity) {
        this.userId = Objects.requireNonNull(userId, "userId is null");
        this.stock = Objects.requireNonNull(stock, "stock is null");
        this.orderType = Objects.requireNonNull(orderType, "orderType is null");
        this.price = positiveMoney("price", price);
        this.quantity = positive("quantity", quantity);
        this.remainingQuantity = quantity;
    }

    public void fill(long filledQuantity) {
        if (!isActive() || filledQuantity <= 0 || filledQuantity > remainingQuantity) {
            throw new IllegalStateException("Cannot fill " + filledQuantity + " of " + this);
        }
        remainingQuantity = remainingQuantity - filledQuantity;
        orderStatus = remainingQuantity == 0 ? OrderStatus.FILLED : OrderStatus.PARTIALLY_FILLED;
    }

    /** Cancels whatever is not matched yet. Trades already executed stay. */
    public void cancel() {
        if (!isActive()) {
            throw new IllegalStateException("Cannot cancel " + this);
        }
        orderStatus = OrderStatus.CANCELLED;
    }

    public void reject() {
        orderStatus = OrderStatus.REJECTED;
    }

    public boolean isActive() {
        return orderStatus == OrderStatus.OPEN || orderStatus == OrderStatus.PARTIALLY_FILLED;
    }

    public void addTransactionFeePaid(BigDecimal fee) {
        transactionFeePaid = transactionFeePaid.add(fee);
    }

    public BigDecimal getTransactionFeePaid() {
        return transactionFeePaid;
    }

    public void setReservedAmount(BigDecimal reservedAmount) {
        this.reservedAmount = reservedAmount;
    }

    public BigDecimal getReservedAmount() {
        return reservedAmount;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public Stock getStock() {
        return stock;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getRemainingQuantity() {
        return remainingQuantity;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return orderType + " " + quantity + " " + stock.symbol() + " @ " + price
                + " [" + orderStatus + ", remaining " + remainingQuantity + "]";
    }
}
