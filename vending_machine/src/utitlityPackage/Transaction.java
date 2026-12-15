package utitlityPackage;

import java.util.*;

public class Transaction {
    private final List<Coin> insertedCoins;
    private Integer selectedShelfCode;

    public Transaction() {
        insertedCoins = new ArrayList<>();
    }

    public void addCoin(Coin coin) {
        if (coin == null) {
            throw new IllegalArgumentException("Invalid coin");
        }

        insertedCoins.add(coin);
    }

    public int getTotalAmount() {
        return insertedCoins.stream()
                .mapToInt(Coin::getValue)
                .sum();
    }

    public Integer getSelectedShelfCode() {
        return selectedShelfCode;
    }

    public void selectShelf(int code) {
        selectedShelfCode = code;
    }

    public List<Coin> getInsertedCoins() {
        return Collections.unmodifiableList(
                new ArrayList<>(insertedCoins)
        );
    }

    public Map<Coin, Integer> getInsertedCoinCounts() {
        Map<Coin, Integer> counts = new EnumMap<>(Coin.class);

        for (Coin coin : insertedCoins) {
            counts.merge(coin, 1, Integer::sum);
        }

        return counts;
    }

    public void reset() {
        insertedCoins.clear();
        selectedShelfCode = null;
    }

    public boolean hasMoney() {
        return !insertedCoins.isEmpty();
    }
}
