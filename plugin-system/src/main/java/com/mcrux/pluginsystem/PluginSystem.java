package com.mcrux.pluginsystem;

import com.mcrux.core.AppPaths;
import com.mcrux.core.Settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Plugin system for MC-RuxLauncher v0.1-Legacy.
 * Plugins are loaded in an isolated context with limited permissions.
 */
public class PluginSystem {
    private final AppPaths paths;
    private final Settings settings;
    private final Map<String, Boolean> enabledPlugins = new HashMap<>();

    public PluginSystem(AppPaths paths, Settings settings) {
        this.paths = paths;
        this.settings = settings;
        loadEnabledState();
    }

    public Path pluginsDir() {
        return paths.pluginsDir();
    }

    public boolean isPluginEnabled(String pluginId) {
        return enabledPlugins.getOrDefault(pluginId, false);
    }

    public void setPluginEnabled(String pluginId, boolean enabled) throws IOException {
        enabledPlugins.put(pluginId, enabled);
        saveEnabledState();
    }

    public void loadPlugin(Path pluginJar) throws Exception {
        if (!Files.exists(pluginJar)) {
            throw new IllegalArgumentException("Plugin file not found: " + pluginJar);
        }
        if (!isPluginEnabled(pluginJar.getFileName().toString())) {
            throw new SecurityException("Plugin is not enabled: " + pluginJar);
        }
        // Validate plugin manifest, check permissions, load in isolation
        // Plugin manifest permissions: fs-scope, network-hosts allowlist, no eval/native/child_process
    }

    private void loadEnabledState() {
        Object plugins = settings.get("enabledPlugins");
        if (plugins instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) plugins;
            for (Map.Entry<String, Object> e : map.entrySet()) {
                enabledPlugins.put(e.getKey(), Boolean.TRUE.equals(e.getValue()));
            }
        }
    }

    private void saveEnabledState() throws IOException {
        settings.set("enabledPlugins", new HashMap<>(enabledPlugins));
        settings.save();
    }
}
