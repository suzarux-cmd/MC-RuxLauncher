package com.mcrux.versionmanager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minecraft version manifest (from https://launchermeta.mojang.com/mc/game/version_manifest_v2.json).
 * Manual JSON parsing — no external dependencies.
 */
public class VersionManifest {
    private static final String MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json";

    private final List<Version> versions;
    private final String latestRelease;
    private final String latestSnapshot;

    public VersionManifest(List<Version> versions, String latestRelease, String latestSnapshot) {
        this.versions = versions;
        this.latestRelease = latestRelease;
        this.latestSnapshot = latestSnapshot;
    }

    public List<Version> versions() { return versions; }
    public String latestRelease() { return latestRelease; }
    public String latestSnapshot() { return latestSnapshot; }

    public static VersionManifest fetch() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(MANIFEST_URL))
                .GET()
                .timeout(java.time.Duration.ofSeconds(30))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + response.statusCode() + " fetching version manifest");
        }
        return parse(response.body());
    }

    public static VersionManifest parse(String json) throws Exception {
        // Minimal JSON parser for version_manifest_v2.json
        List<Version> versionList = new ArrayList<>();
        String latestRelease = null;
        String latestSnapshot = null;

        // Find "latest" object
        int latestIdx = json.indexOf("\"latest\"");
        if (latestIdx >= 0) {
            int objStart = json.indexOf('{', latestIdx);
            int objEnd = findMatching(json, objStart, '{', '}');
            String latestObj = json.substring(objStart, objEnd + 1);
            latestRelease = extractString(latestObj, "\"release\"");
            latestSnapshot = extractString(latestObj, "\"snapshot\"");
        }

        // Find "versions" array
        int versionsIdx = json.indexOf("\"versions\"");
        if (versionsIdx >= 0) {
            int arrStart = json.indexOf('[', versionsIdx);
            int arrEnd = findMatching(json, arrStart, '[', ']');
            String arrContent = json.substring(arrStart + 1, arrEnd);

            // Split into version objects
            int pos = 0;
            while (pos < arrContent.length()) {
                while (pos < arrContent.length() && Character.isWhitespace(arrContent.charAt(pos))) pos++;
                if (pos >= arrContent.length()) break;
                if (arrContent.charAt(pos) != '{') break;

                int objEnd = findMatching(arrContent, pos, '{', '}');
                String versionJson = arrContent.substring(pos, objEnd + 1);

                String id = extractString(versionJson, "\"id\"");
                String type = extractString(versionJson, "\"type\"");
                String url = extractString(versionJson, "\"url\"");
                String time = extractString(versionJson, "\"time\"");
                String releaseTime = extractString(versionJson, "\"releaseTime\"");

                versionList.add(new Version(id, type, url, time, releaseTime));
                pos = objEnd + 1;

                while (pos < arrContent.length() && (Character.isWhitespace(arrContent.charAt(pos)) || arrContent.charAt(pos) == ',')) pos++;
            }
        }

        return new VersionManifest(versionList, latestRelease, latestSnapshot);
    }

    public static VersionManifest loadFromCache(Path cacheFile) throws Exception {
        String json = Files.readString(cacheFile);
        return parse(json);
    }

    public void saveToCache(Path cacheFile) throws Exception {
        Files.createDirectories(cacheFile.getParent());
        Files.writeString(cacheFile, toJson());
    }

    public Version findVersion(String versionId) {
        for (Version v : versions) {
            if (v.id.equals(versionId)) return v;
        }
        return null;
    }

    private static String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return null;
        int colonIdx = json.indexOf(':', idx + key.length());
        if (colonIdx < 0) return null;
        int quoteIdx = json.indexOf('"', colonIdx + 1);
        if (quoteIdx < 0) return null;
        int endIdx = json.indexOf('"', quoteIdx + 1);
        if (endIdx < 0) return null;
        return json.substring(quoteIdx + 1, endIdx);
    }

    private static int findMatching(String json, int start, char open, char close) {
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (ch == open) depth++;
            else if (ch == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"latest\": {\"release\": \"").append(escapeJson(latestRelease)).append("\", \"snapshot\": \"").append(escapeJson(latestSnapshot)).append("\"},\n");
        sb.append("  \"versions\": [\n");
        for (int i = 0; i < versions.size(); i++) {
            Version v = versions.get(i);
            if (i > 0) sb.append(",\n");
            sb.append("    {\"id\": \"").append(escapeJson(v.id)).append("\", \"type\": \"").append(escapeJson(v.type))
              .append("\", \"url\": \"").append(escapeJson(v.url)).append("\", \"time\": \"").append(escapeJson(v.time))
              .append("\", \"releaseTime\": \"").append(escapeJson(v.releaseTime)).append("\"}");
        }
        sb.append("\n  ]\n}");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static class Version {
        public final String id;
        public final String type;
        public final String url;
        public final String time;
        public final String releaseTime;

        public Version(String id, String type, String url, String time, String releaseTime) {
            this.id = id;
            this.type = type;
            this.url = url;
            this.time = time;
            this.releaseTime = releaseTime;
        }
    }
}
