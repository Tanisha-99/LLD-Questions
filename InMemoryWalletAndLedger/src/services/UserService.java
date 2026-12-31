package services;

import entities.User;
import entities.Wallet;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserService {
    // Each User holds its Wallet, so this also gives O(1) userId to wallet lookup.
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final WalletService walletService;

    public UserService(WalletService walletService) {
        this.walletService = walletService;
    }

    public User createUser(String userId) {
        User[] created = new User[1];
        users.computeIfAbsent(userId, id -> {
            created[0] = new User(id);
            walletService.registerWallet(created[0].getWallet());
            return created[0];
        });
        if (created[0] == null) {
            throw new IllegalArgumentException("User already exists: " + userId);
        }
        return created[0];
    }

    public User getUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        return user;
    }

    public Wallet getWallet(String userId) {
        return getUser(userId).getWallet();
    }
}
