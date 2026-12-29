package com.mcrux.i18n;

import com.mcrux.core.AppPaths;
import com.mcrux.core.Settings;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple i18n translator with RU/EN/ZH support.
 * Manual JSON parsing — no external dependencies.
 */
public class Translator {
    private static final String[] SUPPORTED_LOCALES = {"ru", "en", "zh"};

    private final AppPaths paths;
    private final Settings settings;
    private final Map<String, Map<String, String>> bundles = new ConcurrentHashMap<>();
    private String currentLocale = "ru";

    public Translator(AppPaths paths, Settings settings) {
        this.paths = paths;
        this.settings = settings;
        Object lang = settings.get("language", "ru");
        this.currentLocale = lang != null ? lang.toString() : "ru";
    }

    public void loadBundle(String locale) throws IOException {
        Path file = Paths.get("src/i18n/" + locale + ".json");
        if (!Files.exists(file)) {
            // Try bundled resources
            file = Paths.get("i18n/src/main/resources/" + locale + ".json");
        }
        if (Files.exists(file)) {
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                Map<String, String> bundle = simpleJsonFlat(reader);
                if (bundle != null) {
                    bundles.put(locale, bundle);
                }
            }
        }
    }

    public void setLocale(String locale) {
        this.currentLocale = locale;
        settings.set("language", locale);
    }

    public String getLocale() {
        return currentLocale;
    }

    public String t(String key) {
        Map<String, String> bundle = bundles.get(currentLocale);
        if (bundle != null) {
            String value = bundle.get(key);
            if (value != null) return value;
        }
        // Fallback to English
        Map<String, String> enBundle = bundles.get("en");
        if (enBundle != null) {
            String value = enBundle.get(key);
            if (value != null) return value;
        }
        return key;
    }

    public String t(String key, Object... params) {
        String value = t(key);
        for (int i = 0; i < params.length; i++) {
            value = value.replace("{" + i + "}", params[i].toString());
        }
        return value;
    }

    public boolean isSupported(String locale) {
        for (String l : SUPPORTED_LOCALES) {
            if (l.equals(locale)) return true;
        }
        return false;
    }

    // --- Minimal flat JSON object parser ({ "key": "value", ... }) ---

    @SuppressWarnings("unchecked")
    private static Map<String, String> simpleJsonFlat(BufferedReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String json = sb.toString().trim();
        if (!json.startsWith("{") || !json.endsWith("}")) return null;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return new LinkedHashMap<>();

        Map<String, String> map = new LinkedHashMap<>();
        int i = 0;
        while (i < json.length()) {
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) break;

            // key
            if (json.charAt(i) != '"') break;
            int keyStart = i + 1;
            int keyEnd = json.indexOf('"', keyStart);
            if (keyEnd < 0) break;
            String key = json.substring(keyStart, keyEnd);
            i = keyEnd + 1;

            // colon
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length() || json.charAt(i) != ':') break;
            i++;

            // value (string)
            Object value;
            int newPos;
            if (json.charAt(i) == '"') {
                int strStart = i + 1;
                StringBuilder vsb = new StringBuilder();
                int j = strStart;
                while (j < json.length()) {
                    char ch = json.charAt(j);
                    if (ch == '\\' && j + 1 < json.length()) {
                        char esc = json.charAt(j + 1);
                        switch (esc) {
                            case '"': vsb.append('"'); break;
                            case '\\': vsb.append('\\'); break;
                            case '/': vsb.append('/'); break;
                            case 'b': vsb.append('\b'); break;
                            case 'f': vsb.append('\f'); break;
                            case 'n': vsb.append('\n'); break;
                            case 'r': vsb.append('\r'); break;
                            case 't': vsb.append('\t'); break;
                            case 'u':
                                if (j + 5 < json.length()) {
                                    try {
                                        vsb.append((char) Integer.parseInt(json.substring(j + 2, j + 6), 16));
                                    } catch (NumberFormatException e) {
                                        vsb.append(esc);
                                    }
                                    j += 5;
                                } else {
                                    vsb.append(esc);
                                }
                                break;
                            default: vsb.append(esc);
                        }
                        j += 2;
                    } else if (ch == '"') {
                        j++;
                        break;
                    } else {
                        vsb.append(ch);
                        j++;
                    }
                }
                value = vsb.toString();
                newPos = j;
            } else {
                // skip non-string values
                int end = i;
                while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && !Character.isWhitespace(json.charAt(end))) end++;
                value = json.substring(i, end);
                newPos = end;
            }
            map.put(key, value.toString());
            i = newPos;

            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i < json.length() && json.charAt(i) == ',') i++;
        }
        return map;
    }
}
