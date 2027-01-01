package services;

import entities.Charge;
import entities.Order;
import entities.Trade;
import enums.OrderType;
import exceptions.InsufficientBalanceException;
import exceptions.InsufficientHoldingsException;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Orchestrates an order: reserve, match, settle.
 *
 * Locks are always taken in the order stock, then wallet or portfolio. Wallet and portfolio locks
 * are never held while another lock is taken, so there is no deadlock.
 */
public class TradeService {
    private final StockService stockService;
    private final WalletService walletService;
    private final PortfolioService portfolioService;
    private final ChargeService chargeService;
    private final OrderMatchService orderMatchService;
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Queue<Trade> trades = new ConcurrentLinkedQueue<>();

    public TradeService(StockService stockService, WalletService walletService, PortfolioService portfolioService,
                        ChargeService chargeService, OrderMatchService orderMatchService) {
        this.stockService = stockService;
        this.walletService = walletService;
        this.portfolioService = portfolioService;
        this.chargeService = chargeService;
        this.orderMatchService = orderMatchService;
    }

    public Order buy(String userId, String symbol, BigDecimal price, long quantity) {
        return placeOrder(new Order(userId, stockService.getStock(symbol), OrderType.BUY, price, quantity));
    }

    public Order sell(String userId, String symbol, BigDecimal price, long quantity) {
        return placeOrder(new Order(userId, stockService.getStock(symbol), OrderType.SELL, price, quantity));
    }

    /** Cancels the unmatched part of the order and gives back the money or shares held for it. */
    public void cancelOrder(String userId, String orderId) {
        Order order = getOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Order does not belong to user: " + orderId);
        }
        orderMatchService.cancel(order);
        releaseReservation(order);
    }

    public Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        return order;
    }

    /** Oldest first. */
    public List<Trade> getTrades(String orderId) {
        return trades.stream()
                .filter(trade -> trade.buyOrderId().equals(orderId) || trade.sellOrderId().equals(orderId))
                .toList();
    }

    private Order placeOrder(Order order) {
        try {
            reserve(order);
        } catch (InsufficientBalanceException | InsufficientHoldingsException e) {
            order.reject();
        }
        orders.put(order.getId(), order);
        if (order.isActive()) {
            try {
                orderMatchService.submit(order, this::settle);
            } catch (RuntimeException | Error e) {
                // The failed match was rolled back and the rest of the order cancelled.
                releaseReservation(order);
                throw e;
            }
        }
        return order;
    }

    private void reserve(Order order) {
        if (order.getOrderType() == OrderType.BUY) {
            BigDecimal amount = costOf(order, order.getQuantity());
            walletService.reserve(order.getUserId(), order.getId(), amount);
            order.setReservedAmount(amount);
        } else {
            portfolioService.reserveShares(order.getUserId(), order.getStock(), order.getQuantity());
        }
    }

    // Only for a cancelled order: it is out of the book, so nothing else can touch its reservation.
    private void releaseReservation(Order order) {
        if (order.getOrderType() == OrderType.BUY) {
            walletService.release(order.getUserId(), order.getId(), order.getReservedAmount());
        } else {
            portfolioService.releaseShares(order.getUserId(), order.getStock(), order.getRemainingQuantity());
        }
    }

    /**
     * Runs under the stock lock. Both sides were reserved up front, so neither can run short here.
     * If a step still fails, the completed steps are undone in reverse order and the failure is thrown.
     *
     * Nobody may use what a trade gave them before the trade is certain, or it could not be taken back.
     * So the seller's money stays on hold until the end, and the buyer gets the shares in the last step
     * that can fail.
     */
    private void settle(Order buy, Order sell, BigDecimal price, long quantity) {
        String tradeId = UUID.randomUUID().toString();
        String buyerId = buy.getUserId();
        String sellerId = sell.getUserId();
        Charge buyCharge = chargeService.calculate(buy, price, quantity);
        Charge sellCharge = chargeService.calculate(sell, price, quantity);
        BigDecimal paid = buyCharge.finalAmount();
        BigDecimal received = sellCharge.finalAmount();
        // Zero when the charges used up the whole amount of a very small sale.
        boolean sellerIsPaid = received.signum() > 0;

        Deque<Runnable> undo = new ArrayDeque<>();
        try {
            buy.addTransactionFeePaid(buyCharge.transactionFee());
            undo.push(() -> buy.addTransactionFeePaid(buyCharge.transactionFee().negate()));
            sell.addTransactionFeePaid(sellCharge.transactionFee());
            undo.push(() -> sell.addTransactionFeePaid(sellCharge.transactionFee().negate()));

            // Keep only what the unfilled quantity can still cost. If the trade was cheaper than the buy
            // price, the difference becomes available at once.
            BigDecimal reservedBefore = buy.getReservedAmount();
            BigDecimal stillReserved = costOf(buy, buy.getRemainingQuantity() - quantity);
            BigDecimal usedReservation = reservedBefore.subtract(stillReserved);
            walletService.debit(buyerId, tradeId, paid, usedReservation);
            undo.push(() -> walletService.undoDebit(buyerId, tradeId, paid, usedReservation));
            buy.setReservedAmount(stillReserved);
            undo.push(() -> buy.setReservedAmount(reservedBefore));

            BigDecimal avgBuyPrice = portfolioService.removeSoldShares(sellerId, sell.getStock(), quantity);
            undo.push(() -> portfolioService.undoRemoveSoldShares(
                    sellerId, sell.getStock(), quantity, avgBuyPrice));

            if (sellerIsPaid) {
                walletService.credit(sellerId, tradeId, received);
                undo.push(() -> walletService.undoCredit(sellerId, tradeId, received));
            }

            Trade trade = new Trade(tradeId, buy.getId(), sell.getId(), price, quantity, buyCharge, sellCharge);
            trades.add(trade);
            undo.push(() -> trades.remove(trade));

            portfolioService.addShares(buyerId, buy.getStock(), quantity, price);
        } catch (RuntimeException | Error e) {
            rollBack(undo, e);
            throw e;
        }
        // The trade is certain now. This only lifts the hold placed above.
        if (sellerIsPaid) {
            walletService.release(sellerId, tradeId, received);
        }
    }

    // A failing undo step must not stop the others, and must not hide the original failure.
    private static void rollBack(Deque<Runnable> undo, Throwable failure) {
        while (!undo.isEmpty()) {
            try {
                undo.pop().run();
            } catch (RuntimeException | Error e) {
                failure.addSuppressed(e);
            }
        }
    }

    /** The most the given quantity of a buy order can cost, charges included. */
    private BigDecimal costOf(Order buy, long quantity) {
        return chargeService.calculate(buy, buy.getPrice(), quantity).finalAmount();
    }
}
