package entities;

import java.util.UUID;

public class User {
    private final String userId;
    private final Wallet wallet;

    public User(String userId) {
        this.userId = userId;
        this.wallet = new Wallet(UUID.randomUUID().toString());
    }

    public String getUserId() {
        return userId;
    }

    public Wallet getWallet() {
        return wallet;
    }
}
