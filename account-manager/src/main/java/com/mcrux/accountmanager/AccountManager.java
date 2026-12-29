package com.mcrux.accountmanager;

import com.mcrux.core.AppPaths;
import com.mcrux.core.Settings;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Manages offline accounts persisted to accounts.json.
 * Simple JSON without external dependencies.
 */
public class AccountManager {
    private final AppPaths paths;
    private final Settings settings;
    private final List<OfflineAccount> accounts = new ArrayList<>();

    public AccountManager(AppPaths paths, Settings settings) {
        this.paths = paths;
        this.settings = settings;
    }

    public void load() throws IOException {
        Path file = paths.accountsFile();
        if (!Files.exists(file)) {
            accounts.clear();
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String json = sb.toString().trim();
            if (json.isEmpty()) {
                accounts.clear();
                return;
            }
            List<Map<String, Object>> loaded;
            try {
                loaded = simpleJsonArray(json);
            } catch (Exception e) {
                throw new IOException("Malformed accounts.json: " + e.getMessage(), e);
            }
            if (loaded != null) {
                accounts.clear();
                for (Map<String, Object> m : loaded) {
                    String username = (String) m.get("username");
                    String avatarPath = (String) m.get("avatarPath");
                    Boolean active = (Boolean) m.get("active");
                    accounts.add(new OfflineAccount(username, avatarPath, active != null ? active : false));
                }
            }
        }
    }

    public void save() throws IOException {
        Path file = paths.accountsFile();
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(accountsJson(accounts));
        }
    }

    public List<OfflineAccount> getAccounts() {
        return new ArrayList<>(accounts);
    }

    public OfflineAccount getActiveAccount() {
        return accounts.stream().filter(OfflineAccount::isActive).findFirst().orElse(null);
    }

    public void addAccount(OfflineAccount account) throws IOException {
        accounts.add(account);
        for (int i = 0; i < accounts.size(); i++) {
            OfflineAccount a = accounts.get(i);
            if (!a.username().equals(account.username()) && a.isActive()) {
                accounts.set(i, a.withActive(false));
            }
        }
        settings.set("activeAccount", account.usernameString());
        save();
    }

    public void removeAccount(String username) throws IOException {
        accounts.removeIf(a -> a.username().equals(username));
        save();
    }

    public void setActiveAccount(String username) throws IOException {
        for (int i = 0; i < accounts.size(); i++) {
            OfflineAccount a = accounts.get(i);
            accounts.set(i, a.withActive(a.username().equals(username)));
        }
        settings.set("activeAccount", username);
        save();
    }

    public OfflineAccount findAccount(String username) {
        return accounts.stream().filter(a -> a.username().equals(username)).findFirst().orElse(null);
    }

    // --- Minimal JSON (no external dependency) ---

    private static String accountsJson(List<OfflineAccount> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < list.size(); i++) {
            OfflineAccount a = list.get(i);
            if (i > 0) sb.append(",\n");
            sb.append("  {\n");
            sb.append("    \"username\": \"").append(escapeJson(a.username())).append("\",\n");
            sb.append("    \"uuid\": \"").append(escapeJson(a.uuidString())).append("\",\n");
            sb.append("    \"avatarPath\": ").append(a.avatarPath() == null ? "null" : "\"" + escapeJson(a.avatarPath()) + "\"").append(",\n");
            sb.append("    \"active\": ").append(a.isActive()).append("\n");
            sb.append("  }");
        }
        sb.append("\n]");
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> simpleJsonArray(String json) {
        List<Map<String, Object>> list = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[") || !json.endsWith("]")) return list;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return list;

        int i = 0;
        while (i < json.length()) {
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) break;
            if (json.charAt(i) != '{') break;

            int depth = 0;
            int start = i;
            while (i < json.length()) {
                char ch = json.charAt(i);
                if (ch == '{') depth++;
                else if (ch == '}') {
                    depth--;
                    if (depth == 0) { i++; break; }
                }
                i++;
            }
            String objJson = json.substring(start, i);
            Map<String, Object> map = simpleJsonObject(objJson);
            if (map != null) list.add(map);

            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i < json.length() && json.charAt(i) == ',') i++;
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> simpleJsonObject(String json) {
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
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

            // parse value
            Object value;
            int newPos;
            if (json.charAt(i) == '"') {
                int strStart = i + 1;
                StringBuilder sb = new StringBuilder();
                int j = strStart;
                while (j < json.length()) {
                    char ch = json.charAt(j);
                    if (ch == '\\' && j + 1 < json.length()) {
                        sb.append(json.charAt(j + 1));
                        j += 2;
                    } else if (ch == '"') {
                        j++;
                        break;
                    } else {
                        sb.append(ch);
                        j++;
                    }
                }
                value = sb.toString();
                newPos = j;
            } else if (json.charAt(i) == 't') {
                value = true;
                newPos = i + 4;
            } else if (json.charAt(i) == 'f') {
                value = false;
                newPos = i + 5;
            } else if (json.charAt(i) == 'n') {
                value = null;
                newPos = i + 4;
            } else {
                int end = i;
                while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}'
                        && !Character.isWhitespace(json.charAt(end))) end++;
                String numStr = json.substring(i, end);
                try {
                    if (numStr.contains(".")) value = Double.parseDouble(numStr);
                    else value = Long.parseLong(numStr);
                } catch (NumberFormatException e) {
                    value = numStr;
                }
                newPos = end;
            }
            map.put(key, value);
            i = newPos;

            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i < json.length() && json.charAt(i) == ',') i++;
        }
        return map;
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
}
