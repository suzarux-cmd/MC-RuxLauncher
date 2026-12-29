package com.mcrux.modpackbuilder;

import com.mcrux.core.AppPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Builds Minecraft modpacks (.mrpack format) from selected mods and configurations.
 */
public class ModpackBuilder {
    private final AppPaths paths;

    public ModpackBuilder(AppPaths paths) {
        this.paths = paths;
    }

    public Path createModpack(Path outputFile, String name, String version, String mcVersion, String loader) throws Exception {
        Path modpackDir = paths.cacheDir().resolve("modpacks").resolve(name);
        Files.createDirectories(modpackDir);

        // Write modrinth.index.json manifest
        Path manifest = modpackDir.resolve("modrinth.index.json");
        String manifestJson = "{\n"
                + "  \"formatVersion\": 1,\n"
                + "  \"game\": \"minecraft\",\n"
                + "  \"name\": \"" + escapeJson(name) + "\",\n"
                + "  \"versionId\": \"" + escapeJson(version) + "\",\n"
                + "  \"version\": \"" + escapeJson(version) + "\",\n"
                + "  \"files\": []\n"
                + "}\n";
        Files.writeString(manifest, manifestJson);

        // Create output parent directories
        Files.createDirectories(outputFile.getParent());

        // Zip the modpackDir contents to outputFile (.mrpack is a zip)
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(outputFile))) {
            Files.walk(modpackDir)
                    .filter(Files::isRegularFile)
                    .forEach(file -> {
                        Path entryPath = modpackDir.relativize(file);
                        try {
                            ZipEntry entry = new ZipEntry(entryPath.toString().replace('\\', '/'));
                            zos.putNextEntry(entry);
                            Files.copy(file, zos);
                            zos.closeEntry();
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to add " + file + " to modpack", e);
                        }
                    });
        }

        return outputFile;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}
