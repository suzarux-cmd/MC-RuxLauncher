package com.mcrux.core.paths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves and creates the launcher data directories.
 * All paths are under the app data root (default: ~/.mcruxlauncher).
 */
public final class LauncherPaths {
    private final Path appData;

    public LauncherPaths(Path appData) {
        this.appData = appData.toAbsolutePath().normalize();
    }

    public static LauncherPaths defaultPaths() {
        String home = System.getProperty("user.home", ".");
        return new LauncherPaths(Paths.get(home, ".mcruxlauncher"));
    }

    public Path appData() { return appData; }

    public Path configDir() { return appData.resolve("config"); }
    public Path settingsFile() { return configDir().resolve("settings.json"); }
    public Path accountsFile() { return configDir().resolve("accounts.json"); }

    public Path versionsDir() { return appData.resolve("versions"); }
    public Path librariesDir() { return appData.resolve("libraries"); }
    public Path assetsDir() { return appData.resolve("assets"); }
    public Path instancesDir() { return appData.resolve("instances"); }
    public Path downloadsDir() { return appData.resolve("downloads"); }
    public Path cacheDir() { return appData.resolve("cache"); }
    public Path pluginsDir() { return appData.resolve("plugins"); }
    public Path logsDir() { return appData.resolve("logs"); }

    /** Creates all standard directories if missing. */
    public void ensureDirs() throws IOException {
        for (Path p : new Path[]{
                configDir(), versionsDir(), librariesDir(), assetsDir(),
                instancesDir(), downloadsDir(), cacheDir(), pluginsDir(), logsDir()
        }) {
            Files.createDirectories(p);
        }
    }
}
