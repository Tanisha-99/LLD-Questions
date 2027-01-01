package services;

import entities.IdempotencyKey;
import entities.Transaction;
import entities.TransactionRequest;
import entities.Wallet;
import enums.TransactionType;
import enums.WalletOperation;
import strategy.PaymentStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static validation.Validations.nonBlank;
import static validation.Validations.positiveMoney;

/**
 * Every operation is idempotent. Users pass their own key to deposit and withdraw. The operations
 * made by trading build their key from the order or trade id, which is unique.
 */
public class WalletService {
    private final UserService userService;
    private final IdempotencyService idempotencyService;
    private final Map<String, Queue<Transaction>> transactionsByUser = new ConcurrentHashMap<>();

    public WalletService(UserService userService, IdempotencyService idempotencyService) {
        this.userService = userService;
        this.idempotencyService = idempotencyService;
    }

    public void deposit(String userId, BigDecimal amount, PaymentStrategy paymentStrategy, String key) {
        BigDecimal money = positiveMoney("amount", amount);
        Wallet wallet = getWallet(userId);
        execute(userId, userKey(key), WalletOperation.DEPOSIT, money, paymentStrategy.source(), () -> {
            // The payment may be slow, so it runs before the wallet lock is taken.
            paymentStrategy.pay(money);
            wallet.credit(money);
            record(userId, null, money, TransactionType.CREDIT);
        });
    }

    public void withdraw(String userId, BigDecimal amount, String key) {
        BigDecimal money = positiveMoney("amount", amount);
        Wallet wallet = getWallet(userId);
        execute(userId, userKey(key), WalletOperation.WITHDRAW, money, null, () -> {
            wallet.debit(money);
            record(userId, null, money, TransactionType.DEBIT);
        });
    }

    /** Holds money for a buy order. Throws InsufficientBalanceException if it is not available. */
    public void reserve(String userId, String orderId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "reserve:" + orderId, WalletOperation.RESERVE, amount, orderId,
                () -> wallet.reserve(amount));
    }

    /** Makes held money available again: the rest of a cancelled buy order, or the credit of a settled trade. */
    public void release(String userId, String orderOrTradeId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "release:" + orderOrTradeId, WalletOperation.RELEASE, amount, orderOrTradeId,
                () -> wallet.release(amount));
    }

    /** Pays for a trade out of the order's reservation. See {@link Wallet#debitReserved}. */
    public void debit(String userId, String tradeId, BigDecimal amount, BigDecimal reservedAmount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "debit:" + tradeId, WalletOperation.DEBIT, amount, tradeId, () -> {
            wallet.debitReserved(amount, reservedAmount);
            record(userId, tradeId, amount, TransactionType.DEBIT);
        });
    }

    /** Rolls back a debit made with the same arguments. */
    public void undoDebit(String userId, String tradeId, BigDecimal amount, BigDecimal reservedAmount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "undo-debit:" + tradeId, WalletOperation.UNDO_DEBIT, amount, tradeId, () -> {
            wallet.undoDebitReserved(amount, reservedAmount);
            removeRecord(userId, tradeId, TransactionType.DEBIT);
        });
    }

    /**
     * Pays the seller of a trade. The money stays reserved until release is called with the trade id,
     * so the seller cannot withdraw it while the trade can still be rolled back.
     */
    public void credit(String userId, String tradeId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "credit:" + tradeId, WalletOperation.CREDIT, amount, tradeId, () -> {
            wallet.creditReserved(amount);
            record(userId, tradeId, amount, TransactionType.CREDIT);
        });
    }

    /** Rolls back a credit that is not released yet. */
    public void undoCredit(String userId, String tradeId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        execute(userId, "undo-credit:" + tradeId, WalletOperation.UNDO_CREDIT, amount, tradeId, () -> {
            wallet.debitReserved(amount, amount);
            removeRecord(userId, tradeId, TransactionType.CREDIT);
        });
    }

    public Wallet getWallet(String userId) {
        return userService.getUser(userId).getWallet();
    }

    /** Oldest first. */
    public List<Transaction> getTransactions(String userId) {
        Queue<Transaction> transactions = transactionsByUser.get(userService.getUser(userId).getId());
        return transactions == null ? List.of() : List.copyOf(transactions);
    }

    private void execute(String userId, String key, WalletOperation operation, BigDecimal amount,
                         String reference, Runnable action) {
        idempotencyService.execute(new IdempotencyKey(userId, key),
                new TransactionRequest(operation, amount, reference), action);
    }

    // The prefix keeps a key chosen by a user from clashing with the keys made by trading.
    private static String userKey(String key) {
        return "user:" + nonBlank("key", key);
    }

    private void removeRecord(String userId, String tradeId, TransactionType type) {
        Queue<Transaction> transactions = transactionsByUser.get(userId);
        if (transactions != null) {
            transactions.removeIf(transaction ->
                    tradeId.equals(transaction.tradeId()) && transaction.transactionType() == type);
        }
    }

    private void record(String userId, String tradeId, BigDecimal amount, TransactionType type) {
        transactionsByUser.computeIfAbsent(userId, id -> new ConcurrentLinkedQueue<>())
                .add(new Transaction(UUID.randomUUID().toString(), userId, tradeId, amount, type, Instant.now()));
    }
}
