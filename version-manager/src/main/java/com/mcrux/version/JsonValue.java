package com.mcrux.version;

import java.util.*;
import java.util.regex.*;

/**
 * Minimal JsonNode replacement. Parses a JSON string into a tree of
 * JsonValue objects supporting path(), asText(), asBoolean(), isTextual(),
 * isArray(), isObject(), fields(). No external dependencies.
 */
public final class JsonValue {
    private final Object value; // String | Number | Boolean | null | List<JsonValue> | Map<String,JsonValue>

    private JsonValue(Object value) { this.value = value; }

    public static JsonValue parse(String json) {
        return parseValue(json, new int[]{0});
    }

    private static JsonValue parseValue(String json, int[] pos) {
        skipWs(json, pos);
        if (pos[0] >= json.length()) return null;
        char c = json.charAt(pos[0]);
        if (c == '{') return parseObject(json, pos);
        if (c == '[') return parseArray(json, pos);
        if (c == '"') return new JsonValue(parseString(json, pos));
        if (c == 't' || c == 'f') return new JsonValue(parseBoolean(json, pos));
        if (c == 'n') { pos[0] += 4; return new JsonValue(null); }
        return new JsonValue(parseNumber(json, pos));
    }

    private static JsonValue parseObject(String json, int[] pos) {
        Map<String, JsonValue> map = new LinkedHashMap<>();
        pos[0]++; // skip {
        skipWs(json, pos);
        if (pos[0] < json.length() && json.charAt(pos[0]) == '}') { pos[0]++; return new JsonValue(map); }
        while (true) {
            skipWs(json, pos);
            String key = parseString(json, pos);
            skipWs(json, pos);
            pos[0]++; // skip :
            JsonValue val = parseValue(json, pos);
            map.put(key, val);
            skipWs(json, pos);
            if (pos[0] >= json.length()) break;
            char c = json.charAt(pos[0]);
            if (c == '}') { pos[0]++; break; }
            if (c == ',') { pos[0]++; continue; }
            break;
        }
        return new JsonValue(map);
    }

    private static JsonValue parseArray(String json, int[] pos) {
        List<JsonValue> list = new ArrayList<>();
        pos[0]++; // skip [
        skipWs(json, pos);
        if (pos[0] < json.length() && json.charAt(pos[0]) == ']') { pos[0]++; return new JsonValue(list); }
        while (true) {
            JsonValue val = parseValue(json, pos);
            list.add(val);
            skipWs(json, pos);
            if (pos[0] >= json.length()) break;
            char c = json.charAt(pos[0]);
            if (c == ']') { pos[0]++; break; }
            if (c == ',') { pos[0]++; continue; }
            break;
        }
        return new JsonValue(list);
    }

    private static String parseString(String json, int[] pos) {
        pos[0]++; // skip opening "
        StringBuilder sb = new StringBuilder();
        while (pos[0] < json.length()) {
            char c = json.charAt(pos[0]++);
            if (c == '"') break;
            if (c == '\\') {
                char esc = json.charAt(pos[0]++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        String hex = json.substring(pos[0], pos[0] + 4);
                        pos[0] += 4;
                        sb.append((char) Integer.parseInt(hex, 16));
                        break;
                    default: sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean parseBoolean(String json, int[] pos) {
        if (json.startsWith("true", pos[0])) { pos[0] += 4; return true; }
        pos[0] += 5; // "false"
        return false;
    }

    private static Number parseNumber(String json, int[] pos) {
        int start = pos[0];
        while (pos[0] < json.length()) {
            char c = json.charAt(pos[0]);
            if (Character.isDigit(c) || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                pos[0]++;
            } else break;
        }
        String num = json.substring(start, pos[0]);
        if (num.contains(".") || num.toLowerCase().contains("e")) return Double.parseDouble(num);
        return Long.parseLong(num);
    }

    private static void skipWs(String json, int[] pos) {
        while (pos[0] < json.length() && Character.isWhitespace(json.charAt(pos[0]))) pos[0]++;
    }

    public JsonValue path(String field) {
        if (value instanceof Map) {
            return (JsonValue) ((Map<?,?>) value).get(field);
        }
        return null;
    }

    public String asText() {
        if (value == null) return null;
        return value.toString();
    }

    public String asText(String def) {
        String t = asText();
        return t == null ? def : t;
    }

    public int asInt(int def) {
        if (value instanceof Number) return ((Number) value).intValue();
        try { return Integer.parseInt(asText()); } catch (Exception e) { return def; }
    }

    public boolean asBoolean() {
        return value instanceof Boolean && (Boolean) value;
    }

    public boolean asBoolean(boolean def) {
        if (value == null) return def;
        if (value instanceof Boolean) return (Boolean) value;
        return def;
    }

    public boolean isTextual() { return value instanceof String; }
    public boolean isArray() { return value instanceof List; }
    public boolean isObject() { return value instanceof Map; }

    /** Returns the raw underlying value (String, Number, Boolean, null, List<JsonValue>, or Map<String,JsonValue>). */
    public Object value() { return value; }

    public Iterator<Map.Entry<String, JsonValue>> fields() {
        if (value instanceof Map) {
            return ((Map<String, JsonValue>) value).entrySet().iterator();
        }
        return Collections.emptyIterator();
    }

    @Override
    public String toString() {
        if (value == null) return "null";
        if (value instanceof String) return "\"" + escape((String) value) + "\"";
        if (value instanceof Map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, JsonValue> e : ((Map<String, JsonValue>) value).entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("\"").append(escape(e.getKey())).append("\":").append(e.getValue());
            }
            sb.append("}");
            return sb.toString();
        }
        if (value instanceof List) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (JsonValue v : (List<JsonValue>) value) {
                if (!first) sb.append(",");
                first = false;
                sb.append(v);
            }
            sb.append("]");
            return sb.toString();
        }
        return value.toString();
    }

    private static String escape(String s) {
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
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}
