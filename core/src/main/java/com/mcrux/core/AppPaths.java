package com.mcrux.core;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Canonical application paths. All paths are derived from the app data root.
 */
public final class AppPaths {
    private final Path appDataRoot;
    private final Path instancesDir;
    private final Path accountsFile;
    private final Path settingsFile;
    private final Path logsDir;
    private final Path cacheDir;
    private final Path modsCacheDir;
    private final Path pluginsDir;
    private final Path versionsDir;

    private AppPaths(Path appDataRoot) {
        this.appDataRoot = appDataRoot;
        this.instancesDir = appDataRoot.resolve("instances");
        this.accountsFile = appDataRoot.resolve("accounts.json");
        this.settingsFile = appDataRoot.resolve("settings.json");
        this.logsDir = appDataRoot.resolve("logs");
        this.cacheDir = appDataRoot.resolve("cache");
        this.modsCacheDir = cacheDir.resolve("mods");
        this.pluginsDir = appDataRoot.resolve("plugins");
        this.versionsDir = appDataRoot.resolve("versions");
    }

    public static AppPaths defaultPaths() {
        String os = System.getProperty("os.name").toLowerCase();
        Path root;
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            root = (appData != null) ? Paths.get(appData).resolve("MC-RuxLauncher") : Paths.get(System.getProperty("user.home")).resolve(".mcrux");
        } else if (os.contains("mac")) {
            root = Paths.get(System.getProperty("user.home")).resolve("Library/Application Support/MC-RuxLauncher");
        } else {
            String xdg = System.getenv("XDG_DATA_HOME");
            root = (xdg != null) ? Paths.get(xdg).resolve("mc-rux-launcher") : Paths.get(System.getProperty("user.home")).resolve(".local/share/mc-rux-launcher");
        }
        return new AppPaths(root);
    }

    public Path appDataRoot() { return appDataRoot; }
    public Path instancesDir() { return instancesDir; }
    public Path accountsFile() { return accountsFile; }
    public Path settingsFile() { return settingsFile; }
    public Path logsDir() { return logsDir; }
    public Path cacheDir() { return cacheDir; }
    public Path modsCacheDir() { return modsCacheDir; }
    public Path pluginsDir() { return pluginsDir; }
    public Path versionsDir() { return versionsDir; }
}
