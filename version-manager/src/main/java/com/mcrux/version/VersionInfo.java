package com.mcrux.version;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Parsed view of a Mojang version JSON (version manifest entry's url target). */
public final class VersionInfo {
    private final JsonNode root;

    public VersionInfo(JsonNode root) {
        this.root = root;
    }

    public JsonNode versionJson() { return root; }

    public String id() { return root.path("id").asText(); }
    public String type() { return root.path("type").asText("release"); }
    public String mainClass() { return root.path("mainClass").asText(); }
    public JsonNode arguments() { return root.path("arguments"); }
    public JsonNode downloads() { return root.path("downloads"); }
    public int javaVersionMajor() { return root.path("javaVersion").path("majorVersion").asInt(17); }

    public List<JsonNode> libraryNodes() {
        List<JsonNode> out = new ArrayList<>();
        JsonNode libs = root.path("libraries");
        if (libs.isArray()) {
            for (JsonNode n : libs) {
                if (n.isObject()) out.add(n);
            }
        }
        return out;
    }

    public String assetIndexId() {
        return root.path("assetIndex").path("id").asText(null);
    }
}
