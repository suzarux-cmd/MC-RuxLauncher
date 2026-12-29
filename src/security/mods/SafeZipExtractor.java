package src.security.mods;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Safe zip extraction: rejects traversal, absolute paths, UNC, ADS, reserved names; enforces size/file limits. */
public final class SafeZipExtractor {
    private SafeZipExtractor() {}

    public static void extract(Path zipPath, Path targetDir, long maxTotalBytes, int maxFiles) throws IOException {
        long total = 0;
        int count = 0;
        try (ZipFile zip = new ZipFile(zipPath.toFile())) {
            java.util.Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                validateEntryName(entry.getName());
                if (!entry.isDirectory()) {
                    total += entry.getSize();
                    if (total > maxTotalBytes) throw new SecurityException("total size exceeds limit: " + entry.getName());
                    count++;
                    if (count > maxFiles) throw new SecurityException("too many files: " + entry.getName());
                }
            }
            entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) continue;
                validateEntryName(entry.getName());
                Path out = targetDir.resolve(entry.getName().replace('\\', '/'));
                Path parent = out.getParent();
                if (parent != null) Files.createDirectories(parent);
                try (InputStream in = zip.getInputStream(entry)) {
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void validateEntryName(String name) {
        if (name == null || name.isEmpty()) throw new SecurityException("empty entry name");
        String s = name.replace('\\', '/');
        if (s.matches("^[A-Za-z]:")) throw new SecurityException("drive letter in zip entry: " + name);
        if (s.startsWith("//")) throw new SecurityException("UNC in zip entry: " + name);
        for (String part : s.split("/")) {
            if (part.equals("..")) throw new SecurityException("path traversal in zip entry: " + name);
            if (part.isEmpty() || part.equals(".")) continue;
            String lower = part.toLowerCase();
            if (lower.equals("con") || lower.equals("prn") || lower.equals("aux") || lower.equals("nul")) {
                throw new SecurityException("reserved name in zip entry: " + name);
            }
            if (part.matches("com[1-9]") || part.matches("lpt[1-9]")) throw new SecurityException("reserved name in zip entry: " + name);
            if (part.endsWith(".") || part.endsWith(" ")) throw new SecurityException("invalid name in zip entry: " + name);
        }
    }
}
