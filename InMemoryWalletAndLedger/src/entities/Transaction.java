package entities;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {
    private final String transactionId;
    private final TransactionType type;
    private final String sourceUserId;
    private final BigDecimal amount;
    private final String destinationUserId;
    private final IdempotencyKey idempotencyKey;
    private TransactionStatus status;
    private final Instant timestamp;

    public Transaction(String transactionId, TransactionType type, String sourceUserId, BigDecimal amount,
                       String destinationUserId, IdempotencyKey idempotencyKey, TransactionStatus status) {
        this.transactionId = transactionId;
        this.type = type;
        this.sourceUserId = sourceUserId;
        this.amount = amount;
        this.destinationUserId = destinationUserId;
        this.idempotencyKey = idempotencyKey;
        this.status = status;
        this.timestamp = Instant.now();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public String getSourceUserId() {
        return sourceUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDestinationUserId() {
        return destinationUserId;
    }

    public IdempotencyKey getIdempotencyKey() {
        return idempotencyKey;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
