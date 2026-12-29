package com.mcrux.version;

import com.mcrux.core.net.NetClient;
import java.util.ArrayList;
import java.util.List;

/** Downloads and caches the Mojang version manifest (version_manifest_v2.json). */
public final class VersionManifestService {
    public static final String MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json";

    private final NetClient net;
    private JsonValue cached;

    public VersionManifestService(NetClient net) {
        this.net = net;
    }

    public JsonValue fetchManifest() throws Exception {
        if (cached != null) return cached;
        byte[] data = net.get(MANIFEST_URL);
        cached = JsonValue.parse(new String(data, java.nio.charset.StandardCharsets.UTF_8));
        return cached;
    }

    /** @return the entry for a version id (e.g. "1.20.4"), or null. */
    public VersionEntry findEntry(String versionId) throws Exception {
        JsonValue manifest = fetchManifest();
        JsonValue versions = manifest.path("versions");
        if (versions == null || !versions.isArray()) return null;
        for (JsonValue v : (List<JsonValue>) versions.value()) {
            if (versionId.equals(v.path("id").asText(null))) {
                return new VersionEntry(
                        v.path("id").asText(),
                        v.path("type").asText(),
                        v.path("url").asText(),
                        v.path("releaseTime").asText(null));
            }
        }
        return null;
    }

    public String latestRelease() throws Exception {
        JsonValue manifest = fetchManifest();
        return manifest.path("latest").path("release").asText(null);
    }

    public List<VersionEntry> listVersions() throws Exception {
        JsonValue manifest = fetchManifest();
        List<VersionEntry> out = new ArrayList<>();
        JsonValue versions = manifest.path("versions");
        if (versions == null || !versions.isArray()) return out;
        for (JsonValue v : (List<JsonValue>) versions.value()) {
            out.add(new VersionEntry(
                    v.path("id").asText(),
                    v.path("type").asText(),
                    v.path("url").asText(null),
                    v.path("releaseTime").asText(null)));
        }
        return out;
    }
}
