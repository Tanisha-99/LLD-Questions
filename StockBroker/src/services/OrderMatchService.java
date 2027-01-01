package services;

import entities.Order;
import entities.OrderBook;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/** Keeps one order book per stock. Orders of different stocks never wait for each other. */
public class OrderMatchService {
    /**
     * Called for every match, under the stock lock and before the quantities of the orders change.
     * If it throws, it must leave nothing behind: the quantities then stay as they were.
     */
    public interface MatchHandler {
        void onMatch(Order buy, Order sell, BigDecimal executionPrice, long quantity);
    }

    private final Map<String, OrderBook> books = new ConcurrentHashMap<>();

    /**
     * Adds the order to its book and matches as much as possible. The rest stays in the book.
     * If a match fails, the rest of the order is cancelled and the failure is thrown. Leaving it in
     * the book would leave two orders there that match each other. Earlier matches stay.
     */
    public void submit(Order order, MatchHandler handler) {
        OrderBook book = bookOf(order);
        ReentrantLock lock = book.getLock();
        lock.lock();
        try {
            // It may have been cancelled before it got here.
            if (!order.isActive()) {
                return;
            }
            book.add(order);
            match(book, order, handler);
        } catch (RuntimeException | Error e) {
            book.remove(order);
            if (order.isActive()) {
                order.cancel();
            }
            throw e;
        } finally {
            lock.unlock();
        }
    }

    /** Throws IllegalStateException if the order is already filled, cancelled or rejected. */
    public void cancel(Order order) {
        OrderBook book = bookOf(order);
        ReentrantLock lock = book.getLock();
        lock.lock();
        try {
            order.cancel();
            book.remove(order);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Before the incoming order arrived nothing in the book could match, so every match here is between
     * the incoming order and a resting one. It executes at the price of the resting order.
     */
    private void match(OrderBook book, Order incoming, MatchHandler handler) {
        while (true) {
            Order buy = book.bestBuy();
            Order sell = book.bestSell();
            if (buy == null || sell == null || buy.getPrice().compareTo(sell.getPrice()) < 0) {
                return;
            }
            long quantity = Math.min(buy.getRemainingQuantity(), sell.getRemainingQuantity());
            Order resting = incoming == buy ? sell : buy;
            handler.onMatch(buy, sell, resting.getPrice(), quantity);

            buy.fill(quantity);
            sell.fill(quantity);
            if (!buy.isActive()) {
                book.removeBestBuy();
            }
            if (!sell.isActive()) {
                book.removeBestSell();
            }
        }
    }

    private OrderBook bookOf(Order order) {
        return books.computeIfAbsent(order.getStock().symbol(), symbol -> new OrderBook());
    }
}
