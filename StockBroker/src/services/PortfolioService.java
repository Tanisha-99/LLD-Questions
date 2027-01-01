package services;

import entities.Portfolio;
import entities.Stock;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static validation.Validations.positive;
import static validation.Validations.positiveMoney;

public class PortfolioService {
    private final UserService userService;
    private final Map<String, Portfolio> portfolios = new ConcurrentHashMap<>();

    public PortfolioService(UserService userService) {
        this.userService = userService;
    }

    public Portfolio getPortfolio(String userId) {
        return portfolios.computeIfAbsent(userService.getUser(userId).getId(), Portfolio::new);
    }

    /** Adds bought shares. Also used to bring in shares from outside, such as an IPO allotment. */
    public void addShares(String userId, Stock stock, long quantity, BigDecimal price) {
        getPortfolio(userId).add(stock, positive("quantity", quantity), positiveMoney("price", price));
    }

    /** Holds shares for a sell order. Throws InsufficientHoldingsException if they are not available. */
    public void reserveShares(String userId, Stock stock, long quantity) {
        getPortfolio(userId).reserve(stock, quantity);
    }

    public void releaseShares(String userId, Stock stock, long quantity) {
        getPortfolio(userId).release(stock, quantity);
    }

    /** Returns the average buy price of the sold shares, which undoRemoveSoldShares needs. */
    public BigDecimal removeSoldShares(String userId, Stock stock, long quantity) {
        return getPortfolio(userId).removeReserved(stock, quantity);
    }

    public void undoRemoveSoldShares(String userId, Stock stock, long quantity, BigDecimal avgBuyPrice) {
        getPortfolio(userId).undoRemoveReserved(stock, quantity, avgBuyPrice);
    }
}
