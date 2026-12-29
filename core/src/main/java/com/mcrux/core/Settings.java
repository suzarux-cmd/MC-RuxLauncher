package com.mcrux.core;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Application settings persisted to settings.json.
 * Simple JSON without external dependencies.
 * Thread-safe: all access synchronized on this instance.
 */
public class Settings {
    private final Path settingsFile;
    private final Map<String, Object> values = new HashMap<>();
    private boolean dirty = false;

    public Settings(Path settingsFile) {
        this.settingsFile = settingsFile;
        // Defaults
        set("language", "ru");
        set("theme", "deepslate");
        set("accent", "#6CC94A");
        set("javaPath", System.getProperty("java.home"));
        set("memoryMb", 4096L);
        set("gameDir", null);
        set("checkUpdates", false);
        set("parallelDownloads", 4);
        set("animationsEnabled", true);
    }

    public synchronized Object get(String key) {
        return values.get(key);
    }

    @SuppressWarnings("unchecked")
    public synchronized <T> T get(String key, T defaultValue) {
        Object v = values.get(key);
        return v != null ? (T) v : defaultValue;
    }

    public synchronized void set(String key, Object value) {
        values.put(key, value);
        dirty = true;
    }

    public synchronized boolean isDirty() {
        return dirty;
    }

    public synchronized void load() throws IOException {
        if (!Files.exists(settingsFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(settingsFile)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            Map<String, Object> loaded = simpleJsonParse(sb.toString());
            if (loaded != null) {
                values.clear();
                values.putAll(loaded);
            }
        }
        dirty = false;
    }

    public synchronized void save() throws IOException {
        if (!dirty) {
            return;
        }
        Path parent = settingsFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(settingsFile)) {
            writer.write(simpleJsonStringify(values));
        }
        dirty = false;
    }

    public synchronized Map<String, Object> snapshot() {
        return new HashMap<>(values);
    }

    // --- Minimal JSON (no external dependency) ---

    private static Map<String, Object> simpleJsonParse(String json) {
        Map<String, Object> map = new HashMap<>();
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) return map;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return map;

        int i = 0;
        while (i < json.length()) {
            // skip whitespace
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) break;

            // expect quoted key
            if (json.charAt(i) != '"') { i++; continue; }
            int keyStart = i + 1;
            int keyEnd = json.indexOf('"', keyStart);
            if (keyEnd < 0) break;
            String key = json.substring(keyStart, keyEnd);
            i = keyEnd + 1;

            // skip whitespace and colon
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length() || json.charAt(i) != ':') break;
            i++;

            // parse value
            Object value = parseJsonValue(json, i);
            if (value == null) break;
            // value is a pair: [parsedValue, newIndex]
            @SuppressWarnings("unchecked")
            java.util.AbstractMap.SimpleEntry<Object, Integer> entry =
                    (java.util.AbstractMap.SimpleEntry<Object, Integer>) value;
            map.put(key, entry.getKey());
            i = entry.getValue();

            // skip whitespace and comma
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i < json.length() && json.charAt(i) == ',') i++;
        }
        return map;
    }

    private static java.util.AbstractMap.SimpleEntry<Object, Integer> parseJsonValue(String json, int pos) {
        while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) pos++;
        if (pos >= json.length()) return null;

        char c = json.charAt(pos);
        if (c == '"') {
            int start = pos + 1;
            StringBuilder sb = new StringBuilder();
            int i = start;
            while (i < json.length()) {
                char ch = json.charAt(i);
                if (ch == '\\' && i + 1 < json.length()) {
                    sb.append(json.charAt(i + 1));
                    i += 2;
                } else if (ch == '"') {
                    i++;
                    break;
                } else {
                    sb.append(ch);
                    i++;
                }
            }
            return new java.util.AbstractMap.SimpleEntry<>(sb.toString(), i);
        } else if (c == '{' || c == '[') {
            // skip nested objects/arrays simply
            int depth = 0;
            int i = pos;
            while (i < json.length()) {
                char ch = json.charAt(i);
                if (ch == '{' || ch == '[') depth++;
                else if (ch == '}' || ch == ']') {
                    depth--;
                    if (depth == 0) { i++; break; }
                }
                i++;
            }
            return new java.util.AbstractMap.SimpleEntry<>(json.substring(pos, i), i);
        } else if (c == 't' || c == 'f') {
            int end = pos;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && json.charAt(end) != ']'
                    && !Character.isWhitespace(json.charAt(end))) end++;
            String boolStr = json.substring(pos, end);
            boolean b = Boolean.parseBoolean(boolStr);
            return new java.util.AbstractMap.SimpleEntry<>(b, end);
        } else if (c == 'n') {
            int end = pos + 4; // "null"
            return new java.util.AbstractMap.SimpleEntry<>(null, end);
        } else {
            // number
            int end = pos;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && json.charAt(end) != ']'
                    && !Character.isWhitespace(json.charAt(end))) end++;
            String numStr = json.substring(pos, end);
            try {
                if (numStr.contains(".")) {
                    return new java.util.AbstractMap.SimpleEntry<>(Double.parseDouble(numStr), end);
                } else {
                    return new java.util.AbstractMap.SimpleEntry<>(Long.parseLong(numStr), end);
                }
            } catch (NumberFormatException e) {
                return new java.util.AbstractMap.SimpleEntry<>(numStr, end);
            }
        }
    }

    private static String simpleJsonStringify(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(",\n");
            first = false;
            sb.append("  \"").append(escapeJson(e.getKey())).append("\": ");
            sb.append(valueToJson(e.getValue()));
        }
        sb.append("\n}");
        return sb.toString();
    }

    private static String valueToJson(Object v) {
        if (v == null) return "null";
        if (v instanceof String) return "\"" + escapeJson((String) v) + "\"";
        if (v instanceof Boolean) return v.toString();
        if (v instanceof Number) return v.toString();
        if (v instanceof Map) {
            return simpleJsonStringify((Map<String, Object>) v);
        }
        return "\"" + escapeJson(v.toString()) + "\"";
    }

    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
