package com.mcrux.version;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcrux.core.net.NetClient;

import java.util.ArrayList;
import java.util.List;

/** Downloads and caches the Mojang version manifest (version_manifest_v2.json). */
public final class VersionManifestService {
    public static final String MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json";

    private final NetClient net;
    private final ObjectMapper mapper = new ObjectMapper();
    private JsonNode cached;

    public VersionManifestService(NetClient net) {
        this.net = net;
    }

    public JsonNode fetchManifest() throws Exception {
        if (cached != null) return cached;
        byte[] data = net.get(MANIFEST_URL);
        cached = mapper.readTree(data);
        return cached;
    }

    /** @return the entry for a version id (e.g. "1.20.4"), or null. */
    public VersionEntry findEntry(String versionId) throws Exception {
        JsonNode manifest = fetchManifest();
        JsonNode versions = manifest.path("versions");
        if (!versions.isArray()) return null;
        for (JsonNode v : versions) {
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
        JsonNode manifest = fetchManifest();
        return manifest.path("latest").path("release").asText(null);
    }

    public List<VersionEntry> listVersions() throws Exception {
        JsonNode manifest = fetchManifest();
        List<VersionEntry> out = new ArrayList<>();
        JsonNode versions = manifest.path("versions");
        if (!versions.isArray()) return out;
        for (JsonNode v : versions) {
            out.add(new VersionEntry(
                    v.path("id").asText(),
                    v.path("type").asText(),
                    v.path("url").asText(null),
                    v.path("releaseTime").asText(null)));
        }
        return out;
    }
}
