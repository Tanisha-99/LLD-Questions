package entities;

import java.util.concurrent.CompletableFuture;

public class IdempotencyRecord {
    private final RequestDetails requestDetails;
    private volatile TransactionStatus status;
    private final CompletableFuture<Transaction> result;

    public IdempotencyRecord(RequestDetails requestDetails) {
        this.requestDetails = requestDetails;
        this.status = TransactionStatus.IN_PROGRESS;
        this.result = new CompletableFuture<>();
    }

    public RequestDetails getRequestDetails() {
        return requestDetails;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public CompletableFuture<Transaction> getResult() {
        return result;
    }
}
