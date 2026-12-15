
package utitlityPackage;

import java.util.*;

public class ChangeCalculator {

    private static final Coin[] DENOMINATIONS = {
            Coin.HUNDRED,
            Coin.FIFTY,
            Coin.TWENTY,
            Coin.TEN,
            Coin.FIVE,
            Coin.TWO,
            Coin.ONE
    };

    public static Map<Coin, Integer> calculateChange(
            int amount,
            Map<Coin, Integer> availableCoins) {

        if (amount < 0) {
            return null;
        }

        Map<Coin, Integer> result = new EnumMap<>(Coin.class);

        if (findChange(0, amount, availableCoins, result)) {
            return result;
        }

        return null;
    }

    private static boolean findChange(
            int index,
            int remaining,
            Map<Coin, Integer> available,
            Map<Coin, Integer> result) {

        if (remaining == 0) {
            return true;
        }

        if (index == DENOMINATIONS.length) {
            return false;
        }

        Coin coin = DENOMINATIONS[index];

        int count = available.getOrDefault(coin, 0);
        int maxUsable = Math.min(
                count,
                remaining / coin.getValue()
        );

        for (int i = maxUsable; i >= 0; i--) {

            if (i > 0) {
                result.put(coin, i);
            } else {
                result.remove(coin);
            }

            int newRemaining =
                    remaining - i * coin.getValue();

            if (findChange(
                    index + 1,
                    newRemaining,
                    available,
                    result)) {
                return true;
            }
        }

        result.remove(coin);
        return false;
    }
}
