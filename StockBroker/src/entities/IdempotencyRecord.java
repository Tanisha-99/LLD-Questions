package entities;

import enums.TransactionStatus;

import java.util.concurrent.CompletableFuture;

/** The request is in progress until result completes with SUCCESS or FAILED. */
public record IdempotencyRecord(TransactionRequest request, CompletableFuture<TransactionStatus> result) {
    public IdempotencyRecord(TransactionRequest request) {
        this(request, new CompletableFuture<>());
    }

    public TransactionStatus status() {
        return result.getNow(TransactionStatus.IN_PROGRESS);
    }
}
