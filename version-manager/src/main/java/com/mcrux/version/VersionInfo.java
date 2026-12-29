package com.mcrux.version;

import java.util.ArrayList;
import java.util.List;

/** Parsed view of a Mojang version JSON (version manifest entry's url target). */
public final class VersionInfo {
    private final JsonValue root;

    public VersionInfo(JsonValue root) {
        this.root = root;
    }

    public JsonValue versionJson() { return root; }

    public String id() { return root.path("id").asText(); }
    public String type() { return root.path("type").asText("release"); }
    public String mainClass() { return root.path("mainClass").asText(); }
    public JsonValue arguments() { return root.path("arguments"); }
    public JsonValue downloads() { return root.path("downloads"); }
    public int javaVersionMajor() { return root.path("javaVersion").path("majorVersion").asInt(17); }

    public List<JsonValue> libraryNodes() {
        List<JsonValue> out = new ArrayList<>();
        JsonValue libs = root.path("libraries");
        if (libs.isArray()) {
            for (JsonValue n : (List<JsonValue>) libs.value()) {
                out.add(n);
            }
        }
        return out;
    }

    public String assetIndexId() {
        return root.path("assetIndex").path("id").asText(null);
    }
}
