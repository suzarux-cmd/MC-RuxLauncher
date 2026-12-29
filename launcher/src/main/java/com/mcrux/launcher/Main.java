package com.mcrux.launcher;

import com.mcrux.core.AppPaths;
import com.mcrux.core.HttpClient;
import com.mcrux.core.Settings;
import com.mcrux.core.TaskManager;
import com.mcrux.accountmanager.AccountManager;
import com.mcrux.accountmanager.OfflineAccount;
import com.mcrux.i18n.Translator;
import com.mcrux.versionmanager.VersionManager;

import java.nio.file.Path;
import java.time.Duration;

/**
 * MC-RuxLauncher v0.1-Legacy — Main entry point.
 * Java core that communicates with Tauri UI via IPC (JSON-RPC over stdin/stdout).
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("MC-RuxLauncher v0.1-Legacy starting...");

        AppPaths paths = AppPaths.defaultPaths();
        Settings settings = new Settings(paths.settingsFile());
        TaskManager taskManager = new TaskManager(4);
        HttpClient httpClient = new HttpClient(
                Duration.ofSeconds(10),
                Duration.ofSeconds(30)
        );

        try {
            // Initialize directories
            java.nio.file.Files.createDirectories(paths.appDataRoot());
            java.nio.file.Files.createDirectories(paths.instancesDir());
            java.nio.file.Files.createDirectories(paths.logsDir());
            java.nio.file.Files.createDirectories(paths.cacheDir());
            java.nio.file.Files.createDirectories(paths.versionsDir());
            java.nio.file.Files.createDirectories(paths.pluginsDir());

            // Load settings
            settings.load();

            // Initialize translator
            Translator translator = new Translator(paths, settings);
            translator.loadBundle("ru");
            translator.loadBundle("en");
            translator.loadBundle("zh");

            // Initialize account manager
            AccountManager accountManager = new AccountManager(paths, settings);
            accountManager.load();

            // Initialize version manager
            VersionManager versionManager = new VersionManager(paths, httpClient);
            versionManager.loadManifest();

            System.out.println("MC-RuxLauncher initialized.");
            System.out.println("App data: " + paths.appDataRoot());
            System.out.println("Language: " + translator.getLocale());
            System.out.println("Accounts: " + accountManager.getAccounts().size());
            System.out.println("Versions: " + versionManager.listVersions().size());

            // IPC loop (placeholder for Tauri communication)
            ipcLoop(translator, accountManager, versionManager, settings, taskManager);

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void ipcLoop(Translator translator, AccountManager accountManager,
                                VersionManager versionManager, Settings settings,
                                TaskManager taskManager) {
        // Placeholder: JSON-RPC over stdin/stdout for Tauri UI
        System.out.println("IPC loop ready. Waiting for Tauri UI commands...");
        // In production, read JSON-RPC requests from stdin and write responses to stdout.
    }
}
