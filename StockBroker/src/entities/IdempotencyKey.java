package entities;

import static validation.Validations.nonBlank;

public record IdempotencyKey(String userId, String key) {
    public IdempotencyKey {
        nonBlank("userId", userId);
        nonBlank("key", key);
    }
}
