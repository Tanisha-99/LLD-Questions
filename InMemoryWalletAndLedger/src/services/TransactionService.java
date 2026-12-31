package services;

import entities.IdempotencyKey;
import entities.LedgerEntry;
import entities.RequestDetails;
import entities.Transaction;
import entities.TransactionStatus;
import entities.TransactionType;
import exceptions.InsufficientBalanceException;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class TransactionService {
    private final UserService userService;
    private final WalletService walletService;
    private final LedgerService ledgerService;
    private final IdempotencyService idempotencyService;

    public TransactionService(UserService userService, WalletService walletService,
                              LedgerService ledgerService, IdempotencyService idempotencyService) {
        this.userService = userService;
        this.walletService = walletService;
        this.ledgerService = ledgerService;
        this.idempotencyService = idempotencyService;
    }

    public Transaction credit(String userId, BigDecimal amount, String key) {
        walletService.validateAmount(amount);
        String walletId = userService.getWallet(userId).getWalletId();
        IdempotencyKey idempotencyKey = new IdempotencyKey(userId, key);

        return idempotencyService.execute(idempotencyKey,
                new RequestDetails(TransactionType.CREDIT, null, userId, amount),
                () -> walletService.withLocks(() -> {
                    Transaction transaction =
                            newTransaction(TransactionType.CREDIT, null, amount, userId, idempotencyKey);
                    applyAtomically(transaction, undo -> {
                        walletService.credit(walletId, amount);
                        undo.push(() -> walletService.debit(walletId, amount));
                        ledgerService.addEntry(transaction, walletId, TransactionType.CREDIT, null);
                    }, walletId);
                    transaction.setStatus(TransactionStatus.SUCCESS);
                    return transaction;
                }, walletId));
    }

    public Transaction debit(String userId, BigDecimal amount, String key) {
        walletService.validateAmount(amount);
        String walletId = userService.getWallet(userId).getWalletId();
        IdempotencyKey idempotencyKey = new IdempotencyKey(userId, key);

        return idempotencyService.execute(idempotencyKey,
                new RequestDetails(TransactionType.DEBIT, userId, null, amount),
                () -> walletService.withLocks(() -> {
                    Transaction transaction =
                            newTransaction(TransactionType.DEBIT, userId, amount, null, idempotencyKey);
                    try {
                        applyAtomically(transaction, undo -> {
                            walletService.debit(walletId, amount);
                            undo.push(() -> walletService.credit(walletId, amount));
                            ledgerService.addEntry(transaction, walletId, TransactionType.DEBIT, null);
                        }, walletId);
                    } catch (InsufficientBalanceException e) {
                        transaction.setStatus(TransactionStatus.FAILED);
                        return transaction;
                    }
                    transaction.setStatus(TransactionStatus.SUCCESS);
                    return transaction;
                }, walletId));
    }

    public Transaction transfer(String sourceUserId, String destinationUserId, BigDecimal amount, String key) {
        walletService.validateAmount(amount);
        if (sourceUserId.equals(destinationUserId)) {
            throw new IllegalArgumentException("Source and destination must be different");
        }
        String sourceWalletId = userService.getWallet(sourceUserId).getWalletId();
        String destinationWalletId = userService.getWallet(destinationUserId).getWalletId();
        IdempotencyKey idempotencyKey = new IdempotencyKey(sourceUserId, key);

        return idempotencyService.execute(idempotencyKey,
                new RequestDetails(TransactionType.TRANSFER, sourceUserId, destinationUserId, amount),
                () -> walletService.withLocks(() -> {
                    Transaction transaction = newTransaction(TransactionType.TRANSFER, sourceUserId, amount,
                            destinationUserId, idempotencyKey);
                    try {
                        applyAtomically(transaction, undo -> {
                            walletService.debit(sourceWalletId, amount);
                            undo.push(() -> walletService.credit(sourceWalletId, amount));
                            walletService.credit(destinationWalletId, amount);
                            undo.push(() -> walletService.debit(destinationWalletId, amount));
                            ledgerService.addEntry(transaction, sourceWalletId, TransactionType.DEBIT,
                                    destinationWalletId);
                            ledgerService.addEntry(transaction, destinationWalletId, TransactionType.CREDIT,
                                    sourceWalletId);
                        }, sourceWalletId, destinationWalletId);
                    } catch (InsufficientBalanceException e) {
                        transaction.setStatus(TransactionStatus.FAILED);
                        return transaction;
                    }
                    transaction.setStatus(TransactionStatus.SUCCESS);
                    return transaction;
                }, sourceWalletId, destinationWalletId));
    }

    // Reads take the wallet lock, so they never see a change that is half done or about to be rolled back.
    public BigDecimal getBalance(String userId) {
        String walletId = userService.getWallet(userId).getWalletId();
        return walletService.withLocks(() -> walletService.getWallet(walletId).getBalance(), walletId);
    }

    public List<LedgerEntry> getHistory(String userId) {
        String walletId = userService.getWallet(userId).getWalletId();
        return walletService.withLocks(() -> ledgerService.getEntries(walletId), walletId);
    }

    // Caller must already hold the locks of all the given wallets.
    private void applyAtomically(Transaction transaction, Consumer<Deque<Runnable>> changes, String... walletIds) {
        // Each completed balance change registers how to reverse it.
        Deque<Runnable> undo = new ArrayDeque<>();
        try {
            changes.accept(undo);
        } catch (RuntimeException | Error e) {
            while (!undo.isEmpty()) {
                undo.pop().run();
            }
            for (String walletId : walletIds) {
                ledgerService.removeEntries(walletId, transaction.getTransactionId());
            }
            transaction.setStatus(TransactionStatus.FAILED);
            throw e;
        }
    }

    private Transaction newTransaction(TransactionType type, String sourceUserId, BigDecimal amount,
                                       String destinationUserId, IdempotencyKey idempotencyKey) {
        return new Transaction(UUID.randomUUID().toString(), type, sourceUserId, amount,
                destinationUserId, idempotencyKey, TransactionStatus.IN_PROGRESS);
    }
}
