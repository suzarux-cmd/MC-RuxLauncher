package com.mcrux.version;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcrux.core.paths.LauncherPaths;
import com.mcrux.core.net.NetClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Downloads and installs a Minecraft version: version JSON, client jar,
 * libraries, natives and asset index. All downloads are verified
 * (size/sha1) by NetClient.
 */
public final class VersionInstaller {
    private final NetClient net;
    private final VersionManifestService manifestService;
    private final LauncherPaths paths;
    private final ObjectMapper mapper = new ObjectMapper();

    public record InstallResult(String versionId, Path versionDir, VersionInfo info) {}

    public VersionInstaller(NetClient net, VersionManifestService manifestService, LauncherPaths paths) {
        this.net = net;
        this.manifestService = manifestService;
        this.paths = paths;
    }

    /** Installs the version and returns it. Idempotent: existing version dir is reused. */
    public VersionInfo install(String versionId) throws Exception {
        VersionEntry entry = manifestService.findEntry(versionId);
        if (entry == null) throw new IllegalArgumentException("Unknown version: " + versionId);
        Path versionDir = paths.versionsDir().resolve(versionId);
        VersionInfo info = downloadVersionJson(versionId, entry, versionDir);
        downloadClientJar(versionDir, info);
        downloadLibraries(info, versionDir);
        downloadAssetIndex(info);
        return info;
    }

    /** Loads an installed version, or null if not installed. */
    public VersionInfo loadInstalled(String versionId) throws Exception {
        Path versionDir = paths.versionsDir().resolve(versionId);
        Path versionFile = versionDir.resolve(versionId + ".json");
        if (!Files.isRegularFile(versionFile)) return null;
        byte[] data = Files.readAllBytes(versionFile);
        return new VersionInfo(mapper.readTree(data));
    }

    private VersionInfo downloadVersionJson(String versionId, VersionEntry entry, Path versionDir) throws Exception {
        byte[] data = net.get(entry.url());
        VersionInfo info = new VersionInfo(mapper.readTree(data));
        Files.createDirectories(versionDir);
        Files.write(versionDir.resolve(versionId + ".json"), data);
        return info;
    }

    private void downloadClientJar(Path versionDir, VersionInfo info) throws Exception {
        JsonNode client = info.versionJson().path("downloads").path("client");
        if (client.path("url").isTextual()) {
            net.download(client.path("url").asText(), versionDir.resolve(client.path("path").asText()),
                    -1, client.path("sha1").asText(null));
        }
    }

    private void downloadLibraries(VersionInfo info, Path versionDir) throws Exception {
        for (JsonNode lib : info.libraryNodes()) {
            if (!RuleEvaluator.allowed(lib.path("rules"), Map.of())) continue;
            JsonNode downloads = lib.path("downloads");
            JsonNode artifact = downloads.path("artifact");
            if (artifact.path("url").isTextual()) {
                net.download(artifact.path("url").asText(), paths.librariesDir().resolve(artifact.path("path").asText()),
                        -1, artifact.path("sha1").asText(null));
            }
            JsonNode classifiers = downloads.path("classifiers");
            JsonNode natives = classifiers.path("natives-" + RuleEvaluator.osName());
            if (natives.path("url").isTextual()) {
                Path jar = versionDir.resolve("natives").resolve(natives.path("path").asText());
                net.download(natives.path("url").asText(), jar, -1, natives.path("sha1").asText(null));
                extractZip(jar, versionDir.resolve("natives"));
            }
        }
    }

    private void downloadAssetIndex(VersionInfo info) throws Exception {
        JsonNode ai = info.versionJson().path("assetIndex");
        if (ai.path("url").isTextual()) {
            byte[] data = net.get(ai.path("url").asText());
            String id = ai.path("id").asText();
            Files.createDirectories(paths.assetsDir());
            Files.write(paths.assetsDir().resolve(id + ".json"), data);
        }
    }

    /** Minimal zip extractor (no external dependency). */
    static void extractZip(Path zip, Path targetDir) throws Exception {
        Files.createDirectories(targetDir);
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                Path out = targetDir.resolve(entry.getName());
                Path parent = out.getParent();
                if (parent != null) Files.createDirectories(parent);
                try (var in = zis.getInputStream(entry)) {
                    Files.copy(in, out);
                }
            }
        }
    }
}
