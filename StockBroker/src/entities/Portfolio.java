package entities;

import exceptions.InsufficientHoldingsException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Portfolio {
    private final String id = UUID.randomUUID().toString();
    private final String userId;
    private final Map<String, Holding> holdings = new HashMap<>(); // stock symbol -> holding

    public Portfolio(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    /** A snapshot: later trades do not change it. */
    public synchronized Map<String, Holding> getHoldings() {
        return Map.copyOf(holdings);
    }

    public synchronized void add(Stock stock, long quantity, BigDecimal price) {
        Holding current = holdings.getOrDefault(stock.symbol(), new Holding(stock, 0, 0, BigDecimal.ZERO));
        holdings.put(stock.symbol(), current.add(quantity, price));
    }

    public synchronized void reserve(Stock stock, long quantity) {
        Holding current = holdings.get(stock.symbol());
        long available = current == null ? 0 : current.availableQuantity();
        if (quantity > available) {
            throw new InsufficientHoldingsException(
                    "Needed " + quantity + " " + stock.symbol() + " but only " + available + " available");
        }
        holdings.put(stock.symbol(), current.reserve(quantity));
    }

    public synchronized void release(Stock stock, long quantity) {
        holdings.computeIfPresent(stock.symbol(), (symbol, holding) -> holding.release(quantity));
    }

    /** Returns the average buy price of the removed shares, which undoRemoveReserved needs. */
    public synchronized BigDecimal removeReserved(Stock stock, long quantity) {
        Holding current = holdings.get(stock.symbol());
        if (current == null || quantity > current.reservedQuantity()) {
            throw new IllegalStateException("Cannot remove " + quantity + " reserved shares from " + current);
        }
        Holding left = current.removeReserved(quantity);
        if (left.quantity() == 0) {
            holdings.remove(stock.symbol());
        } else {
            holdings.put(stock.symbol(), left);
        }
        return current.avgBuyPrice();
    }

    public synchronized void undoRemoveReserved(Stock stock, long quantity, BigDecimal avgBuyPrice) {
        add(stock, quantity, avgBuyPrice);
        reserve(stock, quantity);
    }
}
