package services;

import entities.IdempotencyKey;
import entities.IdempotencyRecord;
import entities.RequestDetails;
import entities.Transaction;
import entities.TransactionStatus;
import exceptions.IdempotencyConflictException;

import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class IdempotencyService {
    private final Map<IdempotencyKey, IdempotencyRecord> records = new ConcurrentHashMap<>();

    /**
     * Runs the action at most once successfully per key. Duplicates wait for the request in
     * progress and get its result. If that request failed, one duplicate retries.
     */
    public Transaction execute(IdempotencyKey key, RequestDetails requestDetails, Supplier<Transaction> action) {
        while (true) {
            IdempotencyRecord fresh = new IdempotencyRecord(requestDetails);
            // Atomic reservation: only one thread can insert the IN_PROGRESS record.
            IdempotencyRecord existing = records.putIfAbsent(key, fresh);
            if (existing == null) {
                return run(fresh, action);
            }
            if (!existing.getRequestDetails().equals(requestDetails)) {
                throw new IdempotencyConflictException(
                        "Idempotency key reused with a different request: " + key.getKey());
            }
            if (existing.getStatus() == TransactionStatus.FAILED) {
                // Only one retrying thread wins the replace, the others loop and wait on it.
                if (records.replace(key, existing, fresh)) {
                    return run(fresh, action);
                }
                continue;
            }
            try {
                Transaction result = existing.getResult().join();
                if (result.getStatus() == TransactionStatus.SUCCESS) {
                    return result;
                }
            } catch (CompletionException e) {
                // The first request threw. Its record is FAILED, so loop and retry.
            }
        }
    }

    private Transaction run(IdempotencyRecord record, Supplier<Transaction> action) {
        try {
            Transaction result = action.get();
            record.setStatus(result.getStatus());
            record.getResult().complete(result);
            return result;
        } catch (RuntimeException | Error e) {
            // Release the waiting threads, otherwise they would block forever.
            record.setStatus(TransactionStatus.FAILED);
            record.getResult().completeExceptionally(e);
            throw e;
        }
    }
}
