package services;

import entities.IdempotencyKey;
import entities.IdempotencyRecord;
import entities.TransactionRequest;
import enums.TransactionStatus;
import exceptions.IdempotencyConflictException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class IdempotencyService {
    private final Map<IdempotencyKey, IdempotencyRecord> records = new ConcurrentHashMap<>();

    /**
     * Runs the action at most once successfully per key and returns only after it has succeeded.
     * Duplicates wait for the request in progress. If it fails, one of them retries while the rest
     * wait again. A failure is thrown to the caller whose attempt failed.
     */
    public void execute(IdempotencyKey key, TransactionRequest request, Runnable action) {
        while (true) {
            IdempotencyRecord fresh = new IdempotencyRecord(request);
            // Atomic reservation: only one thread can insert the record.
            IdempotencyRecord existing = records.putIfAbsent(key, fresh);
            if (existing == null) {
                run(fresh, action);
                return;
            }
            if (!existing.request().equals(request)) {
                throw new IdempotencyConflictException(
                        "Idempotency key reused with a different request: " + key.key());
            }
            if (existing.result().join() == TransactionStatus.SUCCESS) {
                return;
            }
            // The attempt failed. Only one waiting thread wins the replace, the others loop and wait on it.
            if (records.replace(key, existing, fresh)) {
                run(fresh, action);
                return;
            }
        }
    }

    private void run(IdempotencyRecord record, Runnable action) {
        TransactionStatus status = TransactionStatus.FAILED;
        try {
            action.run();
            status = TransactionStatus.SUCCESS;
        } finally {
            // Always complete, otherwise the waiting threads would block forever.
            record.result().complete(status);
        }
    }
}
