package com.mcrux.core.net;

import src.security.network.SecureHttpClient;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;

/**
 * Thin wrapper around the verified {@link SecureHttpClient} with
 * SHA-1/size verification of downloaded payloads.
 */
public final class NetClient {
    private final SecureHttpClient http;

    public NetClient() {
        this.http = new SecureHttpClient(Duration.ofSeconds(15), Duration.ofSeconds(30));
    }

    public byte[] get(String url) throws Exception {
        return http.get(url);
    }

    public String getString(String url) throws Exception {
        return new String(http.get(url), StandardCharsets.UTF_8);
    }

    /**
     * Downloads a file to {@code target}, verifying expected size and SHA-1 if provided.
     * Writes to a temp file first, then atomically replaces the target.
     */
    public void download(String url, Path target, long expectedSize, String expectedSha1) throws Exception {
        Path parent = target.getParent();
        if (parent != null) Files.createDirectories(parent);
        byte[] data = http.get(url);
        if (expectedSize >= 0 && data.length != expectedSize) {
            throw new SecurityException("size mismatch for " + url + ": expected " + expectedSize + " got " + data.length);
        }
        if (expectedSha1 != null && !expectedSha1.isBlank()) {
            String actual = sha1Hex(data);
            if (!actual.equalsIgnoreCase(expectedSha1)) {
                throw new SecurityException("sha1 mismatch for " + url + ": expected " + expectedSha1 + " got " + actual);
            }
        }
        Path tmp = target.resolveSibling(target.getFileName() + ".part");
        Files.write(tmp, data);
        Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    public static String sha1Hex(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
