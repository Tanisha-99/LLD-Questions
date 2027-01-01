package services;

import entities.Stock;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StockService {
    private final Map<String, Stock> stocks = new ConcurrentHashMap<>();

    public void addStock(Stock stock) {
        if (stocks.putIfAbsent(stock.symbol(), stock) != null) {
            throw new IllegalArgumentException("Stock already exists: " + stock.symbol());
        }
    }

    public Stock getStock(String symbol) {
        Stock stock = stocks.get(symbol);
        if (stock == null) {
            throw new IllegalArgumentException("Stock not found: " + symbol);
        }
        return stock;
    }

    public List<Stock> getAllStocks() {
        return List.copyOf(stocks.values());
    }
}
