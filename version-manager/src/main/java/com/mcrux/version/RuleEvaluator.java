package com.mcrux.version;

import java.util.List;
import java.util.Map;

/** Evaluates Mojang version argument rules (os.name/os.arch/os.version/features). */
public final class RuleEvaluator {
    private RuleEvaluator() {}

    public static boolean allowed(JsonValue rules, Map<String, Boolean> features) {
        if (rules == null || !rules.isArray()) return true;
        boolean result = false;
        for (JsonValue rule : (List<JsonValue>) rules.value()) {
            if (matches(rule, features)) {
                result = "allow".equals(rule.path("action").asText());
            }
        }
        return result;
    }

    private static boolean matches(JsonValue rule, Map<String, Boolean> features) {
        JsonValue os = rule.path("os");
        if (os != null && os.isObject()) {
            String name = os.path("name").asText("");
            if (!name.isEmpty() && !osName().equals(name)) return false;
            String arch = os.path("arch").asText("");
            if (!arch.isEmpty() && !osArch().equals(arch)) return false;
            String version = os.path("version").asText("");
            if (!version.isEmpty() && !System.getProperty("os.version", "").matches(version)) return false;
        }
        JsonValue feats = rule.path("features");
        if (feats != null && feats.isObject()) {
            for (Map.Entry<String, JsonValue> e : (Iterable<Map.Entry<String, JsonValue>>) () -> feats.fields()) {
                boolean expected = e.getValue().asBoolean();
                boolean actual = features.getOrDefault(e.getKey(), false);
                if (expected != actual) return false;
            }
        }
        return true;
    }

    public static String osName() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        if (os.contains("win")) return "windows";
        if (os.contains("mac") || os.contains("darwin")) return "osx";
        return "linux";
    }

    public static String osArch() {
        String arch = System.getProperty("os.arch", "").toLowerCase(java.util.Locale.ROOT);
        if (arch.contains("arm") || arch.contains("aarch")) return arch.contains("64") ? "arm64" : "arm32";
        if (arch.contains("64")) return "x86_64";
        return "x86";
    }
}
