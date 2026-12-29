package com.mcrux.resourcemanager;

import com.mcrux.core.AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Manages resource packs, data packs, and shader packs for Minecraft instances.
 */
public class ResourceManager {
    private final AppPaths paths;

    public ResourceManager(AppPaths paths) {
        this.paths = paths;
    }

    public Path resourcePacksDir(Path instanceDir) {
        return instanceDir.resolve("resourcepacks");
    }

    public Path dataPacksDir(Path instanceDir) {
        return instanceDir.resolve("datapacks");
    }

    public Path shaderPacksDir(Path instanceDir) {
        return instanceDir.resolve("shaderpacks");
    }

    public void ensureDirs(Path instanceDir) throws Exception {
        Files.createDirectories(resourcePacksDir(instanceDir));
        Files.createDirectories(dataPacksDir(instanceDir));
        Files.createDirectories(shaderPacksDir(instanceDir));
    }
}
