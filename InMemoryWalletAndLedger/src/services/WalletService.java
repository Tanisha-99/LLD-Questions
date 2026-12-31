package services;

import entities.Wallet;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class WalletService {
    private final Map<String, Wallet> wallets = new ConcurrentHashMap<>();

    public void registerWallet(Wallet wallet) {
        wallets.put(wallet.getWalletId(), wallet);
    }

    public Wallet getWallet(String walletId) {
        Wallet wallet = wallets.get(walletId);
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet not found: " + walletId);
        }
        return wallet;
    }

    public void credit(String walletId, BigDecimal amount) {
        getWallet(walletId).credit(amount);
    }

    public void debit(String walletId, BigDecimal amount) {
        getWallet(walletId).debit(amount);
    }

    public void validateAmount(BigDecimal amount) {
        Wallet.validateAmount(amount);
    }

    /** Runs the action while holding the locks of all given wallets. */
    public <T> T withLocks(Supplier<T> action, String... walletIds) {
        // Always lock in sorted order, so opposite transfers (A to B, B to A) cannot deadlock.
        String[] ordered = walletIds.clone();
        Arrays.sort(ordered);
        int acquired = 0;
        try {
            for (String walletId : ordered) {
                getWallet(walletId).lock();
                acquired++;
            }
            return action.get();
        } finally {
            while (acquired > 0) {
                getWallet(ordered[--acquired]).unlock();
            }
        }
    }
}
