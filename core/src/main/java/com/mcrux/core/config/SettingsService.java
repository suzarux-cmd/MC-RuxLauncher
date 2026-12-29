package com.mcrux.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Loads and atomically saves {@link Settings} as JSON. */
public final class SettingsService {
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper();
    private Settings settings;

    public SettingsService(Path file) {
        this.file = file;
        this.settings = new Settings();
    }

    public synchronized Settings get() {
        if (!loaded) load();
        return settings;
    }

    private boolean loaded = false;

    private void load() {
        loaded = true;
        if (!Files.exists(file)) return;
        try {
            settings = mapper.readValue(file.toFile(), Settings.class);
        } catch (IOException e) {
            // Corrupted settings: keep defaults, do not crash the launcher.
            settings = new Settings();
        }
    }

    public synchronized void save() throws IOException {
        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), settings);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    public synchronized void set(Settings newSettings) throws IOException {
        this.settings = newSettings;
        this.loaded = true;
        save();
    }
}
