package com.mcrux.version;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;

/** Evaluates Mojang version argument rules (os.name/os.arch/os.version/features). */
public final class RuleEvaluator {
    private RuleEvaluator() {}

    public static boolean allowed(JsonNode rules, Map<String, Boolean> features) {
        if (rules == null || !rules.isArray() || rules.isEmpty()) return true;
        boolean result = false;
        for (JsonNode rule : rules) {
            if (matches(rule, features)) {
                result = "allow".equals(rule.path("action").asText());
            }
        }
        return result;
    }

    private static boolean matches(JsonNode rule, Map<String, Boolean> features) {
        JsonNode os = rule.path("os");
        if (os.isObject()) {
            String name = os.path("name").asText("");
            if (!name.isEmpty() && !osName().equals(name)) return false;
            String arch = os.path("arch").asText("");
            if (!arch.isEmpty() && !osArch().equals(arch)) return false;
            String version = os.path("version").asText("");
            if (!version.isEmpty() && !System.getProperty("os.version", "").matches(version)) return false;
        }
        JsonNode feats = rule.path("features");
        if (feats.isObject()) {
            for (var it = feats.fields(); it.hasNext(); ) {
                var e = it.next();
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
