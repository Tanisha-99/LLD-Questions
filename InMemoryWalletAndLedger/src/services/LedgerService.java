package services;

import entities.LedgerEntry;
import entities.Transaction;
import entities.TransactionType;

import java.util.List;
import java.util.Map;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

public class LedgerService {
    private final Map<String, Deque<LedgerEntry>> entriesByWallet = new ConcurrentHashMap<>();

    public LedgerEntry addEntry(Transaction transaction, String walletId, TransactionType type,
                                String counterpartyId) {
        LedgerEntry entry = new LedgerEntry(UUID.randomUUID().toString(), transaction.getTransactionId(),
                walletId, transaction.getAmount(), type, counterpartyId, transaction.getTimestamp());
        entriesByWallet.computeIfAbsent(walletId, id -> new ConcurrentLinkedDeque<>()).addFirst(entry);
        return entry;
    }

    // Used only to roll back a transaction that failed midway.
    public void removeEntries(String walletId, String transactionId) {
        Deque<LedgerEntry> entries = entriesByWallet.get(walletId);
        if (entries != null) {
            entries.removeIf(entry -> entry.getTransactionId().equals(transactionId));
        }
    }

    // Newest first: entries are added at the head.
    public List<LedgerEntry> getEntries(String walletId) {
        Deque<LedgerEntry> entries = entriesByWallet.get(walletId);
        return entries == null ? List.of() : List.copyOf(entries);
    }
}
