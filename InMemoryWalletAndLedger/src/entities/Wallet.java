package entities;

import exceptions.InsufficientBalanceException;

import java.math.BigDecimal;
import java.util.concurrent.locks.ReentrantLock;

/** The balance changes only through credit and debit, which always take the wallet's own lock. */
public class Wallet {
    private final String walletId;
    private final ReentrantLock lock = new ReentrantLock();
    private BigDecimal balance = BigDecimal.ZERO;

    public Wallet(String walletId) {
        this.walletId = walletId;
    }

    public String getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public void credit(BigDecimal amount) {
        validateAmount(amount);
        lock.lock();
        try {
            balance = balance.add(amount);
        } finally {
            lock.unlock();
        }
    }

    public void debit(BigDecimal amount) {
        validateAmount(amount);
        lock.lock();
        try {
            if (amount.compareTo(balance) > 0) {
                throw new InsufficientBalanceException("Insufficient balance in wallet: " + walletId);
            }
            balance = balance.subtract(amount);
        } finally {
            lock.unlock();
        }
    }

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
    }

    // For operations that must hold the lock across several steps, such as a transfer.
    public void lock() {
        lock.lock();
    }

    public void unlock() {
        lock.unlock();
    }
}
