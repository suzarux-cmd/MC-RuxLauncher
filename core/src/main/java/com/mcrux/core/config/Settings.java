package com.mcrux.core.config;

/** User settings persisted as JSON (settings.json). */
public class Settings {
    public String language = "ru";
    public String theme = "deepslate";
    public String accent = "#6CC94A";
    public String javaPath = "";
    public int memoryMb = 2048;
    public String gameDir = "";
    public int downloadsConcurrency = 4;

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getAccent() { return accent; }
    public void setAccent(String accent) { this.accent = accent; }
    public String getJavaPath() { return javaPath; }
    public void setJavaPath(String javaPath) { this.javaPath = javaPath; }
    public int getMemoryMb() { return memoryMb; }
    public void setMemoryMb(int memoryMb) { this.memoryMb = memoryMb; }
    public String getGameDir() { return gameDir; }
    public void setGameDir(String gameDir) { this.gameDir = gameDir; }
    public int getDownloadsConcurrency() { return downloadsConcurrency; }
    public void setDownloadsConcurrency(int downloadsConcurrency) { this.downloadsConcurrency = downloadsConcurrency; }

    /** Serialize to JSON string. */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"language\":").append(quote(language)).append(",");
        sb.append("\"theme\":").append(quote(theme)).append(",");
        sb.append("\"accent\":").append(quote(accent)).append(",");
        sb.append("\"javaPath\":").append(quote(javaPath)).append(",");
        sb.append("\"memoryMb\":").append(memoryMb).append(",");
        sb.append("\"gameDir\":").append(quote(gameDir)).append(",");
        sb.append("\"downloadsConcurrency\":").append(downloadsConcurrency);
        sb.append("}");
        return sb.toString();
    }

    /** Parse from JSON string. */
    public static Settings fromJson(String json) {
        Settings s = new Settings();
        if (json == null || json.isEmpty()) return s;
        try {
            java.util.regex.Matcher m;
            m = java.util.regex.Pattern.compile("\"language\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            if (m.find()) s.language = m.group(1);
            m = java.util.regex.Pattern.compile("\"theme\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            if (m.find()) s.theme = m.group(1);
            m = java.util.regex.Pattern.compile("\"accent\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            if (m.find()) s.accent = m.group(1);
            m = java.util.regex.Pattern.compile("\"javaPath\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            if (m.find()) s.javaPath = m.group(1);
            m = java.util.regex.Pattern.compile("\"memoryMb\"\\s*:\\s*(-?\\d+)").matcher(json);
            if (m.find()) s.memoryMb = Integer.parseInt(m.group(1));
            m = java.util.regex.Pattern.compile("\"gameDir\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
            if (m.find()) s.gameDir = m.group(1);
            m = java.util.regex.Pattern.compile("\"downloadsConcurrency\"\\s*:\\s*(-?\\d+)").matcher(json);
            if (m.find()) s.downloadsConcurrency = Integer.parseInt(m.group(1));
        } catch (Exception ignored) {}
        return s;
    }

    private static String quote(String v) {
        return "\"" + (v == null ? "" : v.replace("\\", "\\\\").replace("\"", "\\\"")) + "\"";
    }
}
