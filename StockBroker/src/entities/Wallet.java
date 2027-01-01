package entities;

import exceptions.InsufficientBalanceException;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * balance is all the money in the wallet, reserved is the part held for open buy orders
 * and for sales that are still being settled.
 * Invariant: 0 <= reserved <= balance. Each method holds the wallet lock only for its own
 * arithmetic, so an open order never blocks withdrawals or other orders.
 */
public class Wallet {
    private final String id = UUID.randomUUID().toString();
    private BigDecimal balance = new BigDecimal("0.00");
    private BigDecimal reserved = new BigDecimal("0.00");

    public String getId() {
        return id;
    }

    public synchronized BigDecimal getBalance() {
        return balance;
    }

    public synchronized BigDecimal getReserved() {
        return reserved;
    }

    public synchronized BigDecimal getAvailableBalance() {
        return balance.subtract(reserved);
    }

    public synchronized void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    /** Takes money that is not reserved. */
    public synchronized void debit(BigDecimal amount) {
        requireAvailable(amount);
        balance = balance.subtract(amount);
    }

    public synchronized void reserve(BigDecimal amount) {
        requireAvailable(amount);
        reserved = reserved.add(amount);
    }

    public synchronized void release(BigDecimal amount) {
        requireReserved(amount);
        reserved = reserved.subtract(amount);
    }

    /** Spends amount out of a reservation of reservedAmount. The unspent part becomes available again. */
    public synchronized void debitReserved(BigDecimal amount, BigDecimal reservedAmount) {
        requireReserved(reservedAmount);
        if (amount.compareTo(reservedAmount) > 0) {
            throw new IllegalStateException("Spending " + amount + " but only " + reservedAmount + " is reserved");
        }
        reserved = reserved.subtract(reservedAmount);
        balance = balance.subtract(amount);
    }

    /** Reverses debitReserved called with the same amounts. */
    public synchronized void undoDebitReserved(BigDecimal amount, BigDecimal reservedAmount) {
        balance = balance.add(amount);
        reserved = reserved.add(reservedAmount);
    }

    /** Adds money that cannot be spent until it is released. */
    public synchronized void creditReserved(BigDecimal amount) {
        balance = balance.add(amount);
        reserved = reserved.add(amount);
    }

    private void requireAvailable(BigDecimal amount) {
        BigDecimal available = balance.subtract(reserved);
        if (amount.compareTo(available) > 0) {
            throw new InsufficientBalanceException("Needed " + amount + " but only " + available + " is available");
        }
    }

    private void requireReserved(BigDecimal amount) {
        if (amount.compareTo(reserved) > 0) {
            throw new IllegalStateException("Needed " + amount + " but only " + reserved + " is reserved");
        }
    }
}
