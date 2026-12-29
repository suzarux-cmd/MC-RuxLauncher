package src.security.paths;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

public final class SafePath {
    private SafePath() {}

    public static Path resolve(Path root, String raw) {
        if (raw == null || raw.trim().isEmpty()) throw new SecurityException("empty path");
        if (raw.indexOf('\0') >= 0) throw new SecurityException("null byte in path: " + raw);
        String s = raw.replace('\\', '/');
        if (s.matches("^[A-Za-z]:")) throw new SecurityException("drive letter not allowed: " + raw);
        if (s.startsWith("//")) throw new SecurityException("UNC path not allowed: " + raw);
        java.util.List<String> segs = new java.util.ArrayList<>();
        for (String part : s.split("/")) {
            if (part.isEmpty() || part.equals(".")) continue;
            if (part.equals("..")) throw new SecurityException("path traversal not allowed: " + raw);
            if (isReservedName(part)) throw new SecurityException("reserved name not allowed: " + part);
            segs.add(part);
        }
        Path resolved = root;
        for (String seg : segs) resolved = resolved.resolve(seg);
        try {
            Path rootReal = root.toRealPath();
            Path real = resolved.toRealPath();
            if (!real.startsWith(rootReal)) throw new SecurityException("resolved path escapes root: " + raw);
        } catch (IOException e) {
            Path rootReal;
            try {
                rootReal = root.toRealPath();
            } catch (IOException e2) {
                throw new UncheckedIOException(e2);
            }
            if (!resolved.normalize().startsWith(rootReal)) {
                throw new SecurityException("resolved path escapes root: " + raw);
            }
        }
        return resolved;
    }

    private static boolean isReservedName(String name) {
        String lower = name.toLowerCase();
        if (lower.equals("con") || lower.equals("prn") || lower.equals("aux") || lower.equals("nul")) return true;
        if (name.matches("com[1-9]")) return true;
        if (name.matches("lpt[1-9]")) return true;
        if (name.endsWith(".") || name.endsWith(" ")) return true;
        return false;
    }
}
