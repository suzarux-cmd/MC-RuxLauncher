package src.security.mods;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Streaming hashing and verification of downloaded files. */
public final class ModIntegrity {
    private ModIntegrity() {}

    public static byte[] hashFile(Path file) throws IOException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        return md.digest();
    }

    public static String hashToHex(byte[] hash) {
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public static void verify(Path file, String expectedHex) throws IOException {
        String actual = hashToHex(hashFile(file));
        if (!actual.equalsIgnoreCase(expectedHex)) {
            throw new SecurityException("hash mismatch for " + file + ": expected " + expectedHex + " got " + actual);
        }
    }
}
