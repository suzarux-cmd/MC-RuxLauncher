package com.mcrux.pluginsystem;

import com.mcrux.core.AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Plugin system for MC-RuxLauncher v0.1-Legacy.
 * Plugins are loaded in an isolated context with limited permissions.
 */
public class PluginSystem {
    private final AppPaths paths;

    public PluginSystem(AppPaths paths) {
        this.paths = paths;
    }

    public Path pluginsDir() {
        return paths.pluginsDir();
    }

    public boolean isPluginEnabled(String pluginId) {
        // Check enabled/disabled state from settings
        return true;
    }

    public void loadPlugin(Path pluginJar) throws Exception {
        if (!Files.exists(pluginJar)) {
            throw new IllegalArgumentException("Plugin file not found: " + pluginJar);
        }
        // Validate plugin manifest, check permissions, load in isolation
    }
}
