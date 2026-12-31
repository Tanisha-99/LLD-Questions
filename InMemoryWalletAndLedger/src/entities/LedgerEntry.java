package entities;

import java.math.BigDecimal;
import java.time.Instant;

public class LedgerEntry {
    private final String entryId;
    private final String transactionId;
    private final String walletId;
    private final BigDecimal amount;
    private final TransactionType type;
    private final String counterpartyId;
    private final Instant timestamp;

    public LedgerEntry(String entryId, String transactionId, String walletId, BigDecimal amount,
                       TransactionType type, String counterpartyId, Instant timestamp) {
        this.entryId = entryId;
        this.transactionId = transactionId;
        this.walletId = walletId;
        this.amount = amount;
        this.type = type;
        this.counterpartyId = counterpartyId;
        this.timestamp = timestamp;
    }

    public String getEntryId() {
        return entryId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getWalletId() {
        return walletId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public String getCounterpartyId() {
        return counterpartyId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
