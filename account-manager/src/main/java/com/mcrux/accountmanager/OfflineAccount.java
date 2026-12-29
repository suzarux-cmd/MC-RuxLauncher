package com.mcrux.accountmanager;

import java.util.UUID;

/**
 * Offline Minecraft account. Not authenticated - username only.
 */
public class OfflineAccount {
    private final String username;
    private final UUID uuid;
    private final String avatarPath;
    private final boolean active;

    public OfflineAccount(String username, String avatarPath, boolean active) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (!username.matches("^\\p{L}[\\p{L}\\p{N}_]{2,15}$")) {
            throw new IllegalArgumentException("Invalid username: " + username);
        }
        this.username = username;
        this.uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        this.avatarPath = avatarPath;
        this.active = active;
    }

    public String username() { return username; }
    public String usernameString() { return username; }
    public UUID uuid() { return uuid; }
    public String uuidString() { return uuid.toString(); }
    public String avatarPath() { return avatarPath; }
    public boolean isActive() { return active; }

    public OfflineAccount withActive(boolean active) {
        return new OfflineAccount(username, avatarPath, active);
    }

    public OfflineAccount withAvatar(String avatarPath) {
        return new OfflineAccount(username, avatarPath, active);
    }

    @Override
    public String toString() {
        return "OfflineAccount{username='" + username + "', uuid=" + uuid + ", active=" + active + "}";
    }
}
