package com.mcrux.versionmanager;

import com.mcrux.core.AppPaths;
import com.mcrux.core.HttpClient;
import com.mcrux.core.LauncherException;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Manages Minecraft versions: listing, downloading client.jar, libraries, assets.
 */
public class VersionManager {
    private final AppPaths paths;
    private final com.mcrux.core.HttpClient httpClient;
    private VersionManifest manifest;

    public VersionManager(AppPaths paths, com.mcrux.core.HttpClient httpClient) {
        this.paths = paths;
        this.httpClient = httpClient;
    }

    public void loadManifest() throws Exception {
        Path cacheFile = paths.cacheDir().resolve("version_manifest.json");
        if (Files.exists(cacheFile)) {
            manifest = VersionManifest.loadFromCache(cacheFile);
        } else {
            manifest = VersionManifest.fetch();
            manifest.saveToCache(cacheFile);
        }
    }

    public List<VersionManifest.Version> listVersions() {
        if (manifest == null) {
            throw new IllegalStateException("Manifest not loaded");
        }
        return manifest.versions();
    }

    public VersionManifest.Version getVersion(String versionId) {
        if (manifest == null) {
            throw new IllegalStateException("Manifest not loaded");
        }
        return manifest.findVersion(versionId);
    }

    public void downloadVersion(String versionId) throws Exception {
        VersionManifest.Version version = getVersion(versionId);
        if (version == null) {
            throw new LauncherException("Version not found: " + versionId);
        }

        // Fetch version JSON via SecureHttpClient (allowlist + SSRF protection)
        byte[] body = httpClient.get(version.url);
        String responseBody = new String(body, java.nio.charset.StandardCharsets.UTF_8);
        if (responseBody == null || responseBody.isEmpty()) {
            throw new RuntimeException("Empty response fetching version JSON for " + version.url);
        }

        Path versionDir = paths.versionsDir().resolve(versionId);
        Files.createDirectories(versionDir);
        Files.writeString(versionDir.resolve(versionId + ".json"), responseBody);
    }
}
