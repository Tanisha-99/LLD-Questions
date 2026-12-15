package utitlityPackage;

import java.util.EnumMap;
import java.util.Map;

public class CashInventory {
    private final Map<Coin, Integer> coins;

    public CashInventory() {
        coins = new EnumMap<>(Coin.class);

        for (Coin coin : Coin.values()) {
            coins.put(coin, 0);
        }
    }

    public synchronized void addCoins(
            Map<Coin, Integer> addedCoins) {

        for (Map.Entry<Coin, Integer> entry :
                addedCoins.entrySet()) {

            if (entry.getValue() < 0) {
                continue;
            }

            coins.merge(entry.getKey(),
                    entry.getValue(), Integer::sum);
        }
    }

    public synchronized void addCoin(Coin coin) {
        coins.merge(coin, 1, Integer::sum);
    }

    public synchronized Map<Coin, Integer> getAvailableCoins() {
        return new EnumMap<>(coins);
    }

    public synchronized Map<Coin, Integer> calculateChange(
            int amount,
            Map<Coin, Integer> additionalCoins) {

        Map<Coin, Integer> available = new EnumMap<>(coins);

        for (Map.Entry<Coin, Integer> entry :
                additionalCoins.entrySet()) {

            available.merge(entry.getKey(),
                    entry.getValue(), Integer::sum);
        }

        return ChangeCalculator.calculateChange(
                amount, available
        );
    }

    public synchronized void dispenseChange(
            Map<Coin, Integer> change) {

        // Validate everything before modifying anything.
        for (Map.Entry<Coin, Integer> entry :
                change.entrySet()) {

            if (entry.getValue() < 0 ||
                    coins.getOrDefault(entry.getKey(), 0)
                            < entry.getValue()) {
                throw new IllegalStateException(
                        "Insufficient coins for change"
                );
            }
        }

        for (Map.Entry<Coin, Integer> entry :
                change.entrySet()) {

            coins.merge(
                    entry.getKey(),
                    -entry.getValue(),
                    Integer::sum
            );
        }
    }

    public synchronized void loadCoins(
            Coin coin, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException();
        }

        coins.merge(coin, quantity, Integer::sum);
    }
}
