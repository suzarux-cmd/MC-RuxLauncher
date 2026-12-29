package com.mcrux.core.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** User settings persisted as JSON (settings.json). */
@JsonIgnoreProperties(ignoreUnknown = true)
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
}
