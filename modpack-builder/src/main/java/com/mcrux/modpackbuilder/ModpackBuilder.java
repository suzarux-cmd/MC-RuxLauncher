package com.mcrux.modpackbuilder;

import com.mcrux.core.AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;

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
        // Write manifest, then zip to .mrpack
        Path manifest = modpackDir.resolve("modrinth.index.json");
        String manifestJson = "{\n"
                + "  \"formatVersion\": 1,\n"
                + "  \"game\": \"minecraft\",\n"
                + "  \"name\": \"" + name + "\",\n"
                + "  \"versionId\": \"" + version + "\",\n"
                + "  \"version\": \"" + version + "\",\n"
                + "  \"files\": []\n"
                + "}\n";
        Files.writeString(manifest, manifestJson);
        // For v0.1-Legacy, output placeholder .mrpack
        Files.createDirectories(outputFile.getParent());
        // In production, zip the modpackDir contents to outputFile
        return outputFile;
    }
}
