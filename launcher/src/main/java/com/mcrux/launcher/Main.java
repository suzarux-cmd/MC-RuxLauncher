package com.mcrux.launcher;

import com.mcrux.core.AppPaths;
import com.mcrux.core.HttpClient;
import com.mcrux.core.Settings;
import com.mcrux.core.TaskManager;
import com.mcrux.accountmanager.AccountManager;
import com.mcrux.accountmanager.OfflineAccount;
import com.mcrux.i18n.Translator;
import com.mcrux.versionmanager.VersionManager;
import com.mcrux.versionmanager.VersionManifest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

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

            // IPC loop: JSON-RPC over stdin/stdout for Tauri UI
            ipcLoop(translator, accountManager, versionManager, settings, taskManager);

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void ipcLoop(Translator translator, AccountManager accountManager,
                                VersionManager versionManager, Settings settings,
                                TaskManager taskManager) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter writer = new PrintWriter(System.out, true);

        System.out.println("IPC loop ready. Waiting for Tauri UI commands...");
        System.out.flush();

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isEmpty()) continue;

            try {
                Object response = handleRequest(line, translator, accountManager,
                        versionManager, settings);
                writer.println(response);
                writer.flush();
            } catch (Exception e) {
                writer.println(jsonError(null, -32603, "Internal error: " + e.getMessage(), null));
                writer.flush();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Object handleRequest(String raw, Translator translator,
                                        AccountManager accountManager,
                                        VersionManager versionManager,
                                        Settings settings) throws Exception {
        // Minimal JSON-RPC request parsing
        Map<String, Object> req = simpleJsonParse(raw);
        String method = (String) req.get("method");
        Map<String, Object> params = (Map<String, Object>) req.get("params");
        if (params == null) params = Map.of();

        Object id = req.get("id");

        switch (method) {
            case "get_app_info":
                return jsonResult(id, Map.of(
                        "name", "MC-RuxLauncher",
                        "version", "0.1-Legacy",
                        "description", "Modern lightweight Minecraft launcher with offline accounts, modpack building, and Modrinth/CurseForge integration."
                ));

            case "get_settings":
                return jsonResult(id, settings.snapshot());

            case "set_setting": {
                String key = (String) params.get("key");
                Object value = params.get("value");
                settings.set(key, value);
                settings.save();
                return jsonResult(id, Map.of("ok", true));
            }

            case "get_accounts":
                return jsonResult(id, Map.of(
                        "accounts", accountManager.getAccounts().stream()
                                .map(a -> Map.of(
                                        "username", a.username(),
                                        "uuid", a.uuidString(),
                                        "active", a.isActive(),
                                        "avatarPath", a.avatarPath()
                                ))
                                .toList(),
                        "active", accountManager.getActiveAccount() != null
                                ? accountManager.getActiveAccount().username() : null
                ));

            case "list_versions": {
                List<VersionManifest.Version> versions = versionManager.listVersions();
                return jsonResult(id, Map.of(
                        "versions", versions.stream()
                                .map(v -> Map.of(
                                        "id", v.id,
                                        "type", v.type,
                                        "url", v.url
                                ))
                                .toList()
                ));
            }

            case "get_locale":
                return jsonResult(id, Map.of("locale", translator.getLocale()));

            case "set_locale": {
                String locale = (String) params.get("locale");
                translator.setLocale(locale);
                return jsonResult(id, Map.of("ok", true));
            }

            case "ping":
                return jsonResult(id, Map.of("pong", true));

            default:
                return jsonError(id, -32601, "Method not found: " + method, null);
        }
    }

    // ---------- Minimal JSON-RPC response builders ----------

    private static Object jsonResult(Object id, Map<String, Object> result) {
        return "{\"jsonrpc\":\"2.0\",\"id\":" + toJson(id) + ",\"result\":" + toJson(result) + "}";
    }

    private static Object jsonError(Object id, int code, String message, Object data) {
        String dataJson = data == null ? "null" : toJson(data);
        return "{\"jsonrpc\":\"2.0\",\"id\":" + toJson(id) + ",\"error\":{\"code\":" + code + ",\"message\":" + toJson(message) + ",\"data\":" + dataJson + "}}";
    }

    @SuppressWarnings("unchecked")
    private static String toJson(Object v) {
        if (v == null) return "null";
        if (v instanceof String) return "\"" + escapeJson((String) v) + "\"";
        if (v instanceof Boolean) return v.toString();
        if (v instanceof Number) return v.toString();
        if (v instanceof Map) {
            return mapToJson((Map<String, Object>) v);
        }
        if (v instanceof List) {
            return listToJson((List<?>) v);
        }
        return "\"" + escapeJson(v.toString()) + "\"";
    }

    private static String mapToJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(escapeJson(e.getKey())).append("\":").append(toJson(e.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    private static String listToJson(List<?> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) sb.append(",");
            first = false;
            sb.append(toJson(item));
        }
        sb.append("]");
        return sb.toString();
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
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> simpleJsonParse(String json) {
        Map<String, Object> map = new java.util.LinkedHashMap<>();
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) return map;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return map;

        int i = 0;
        while (i < json.length()) {
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) break;
            if (json.charAt(i) != '"') { i++; continue; }
            int keyStart = i + 1;
            int keyEnd = json.indexOf('"', keyStart);
            if (keyEnd < 0) break;
            String key = json.substring(keyStart, keyEnd);
            i = keyEnd + 1;

            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length() || json.charAt(i) != ':') break;
            i++;

            Object value = parseJsonValue(json, i);
            @SuppressWarnings("unchecked")
            java.util.AbstractMap.SimpleEntry<Object, Integer> entry =
                    (java.util.AbstractMap.SimpleEntry<Object, Integer>) value;
            map.put(key, entry.getKey());
            i = entry.getValue();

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
            return new java.util.AbstractMap.SimpleEntry<>(Boolean.parseBoolean(boolStr), end);
        } else if (c == 'n') {
            return new java.util.AbstractMap.SimpleEntry<>(null, pos + 4);
        } else {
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
}
