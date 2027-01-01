package entities;

import enums.OrderType;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

/** Open orders of one stock. Every access must hold the lock. */
public class OrderBook {
    // arrival breaks price ties. createdAt cannot: two orders may share a timestamp.
    private record Entry(Order order, long arrival) {
    }

    private static final Comparator<Entry> BY_PRICE = Comparator.comparing(entry -> entry.order().getPrice());

    private final ReentrantLock lock = new ReentrantLock();
    private final PriorityQueue<Entry> buys =
            new PriorityQueue<>(BY_PRICE.reversed().thenComparingLong(Entry::arrival));
    private final PriorityQueue<Entry> sells =
            new PriorityQueue<>(BY_PRICE.thenComparingLong(Entry::arrival));
    private long nextArrival;

    public ReentrantLock getLock() {
        return lock;
    }

    public void add(Order order) {
        heapOf(order).add(new Entry(order, nextArrival++));
    }

    public void remove(Order order) {
        heapOf(order).removeIf(entry -> entry.order() == order);
    }

    public Order bestBuy() {
        return buys.isEmpty() ? null : buys.peek().order();
    }

    public Order bestSell() {
        return sells.isEmpty() ? null : sells.peek().order();
    }

    public void removeBestBuy() {
        buys.poll();
    }

    public void removeBestSell() {
        sells.poll();
    }

    private PriorityQueue<Entry> heapOf(Order order) {
        return order.getOrderType() == OrderType.BUY ? buys : sells;
    }
}
