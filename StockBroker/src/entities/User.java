package entities;

import java.util.UUID;

public class User {
    private final String id = UUID.randomUUID().toString();
    private final Wallet wallet = new Wallet();

    public String getId() {
        return id;
    }

    public Wallet getWallet() {
        return wallet;
    }
}
