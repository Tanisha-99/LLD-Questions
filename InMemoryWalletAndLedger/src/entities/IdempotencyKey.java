package entities;

import java.util.Objects;

public class IdempotencyKey {
    private final String userId;
    private final String key;

    public IdempotencyKey(String userId, String key) {
        this.userId = userId;
        this.key = key;
    }

    public String getUserId() {
        return userId;
    }

    public String getKey() {
        return key;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IdempotencyKey)) return false;
        IdempotencyKey other = (IdempotencyKey) o;
        return Objects.equals(userId, other.userId) && Objects.equals(key, other.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, key);
    }
}
