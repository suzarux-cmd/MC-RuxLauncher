package com.mcrux.version;

import com.mcrux.core.paths.LauncherPaths;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the java -cp ... MainClass <game-args> command for an installed version
 * following Mojang's argument rules and placeholder substitution.
 */
public final class GameLauncher {
    static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)\\}|\\$([A-Za-z_][A-Za-z0-9_]*)");

    public static final class LaunchOptions {
        public final String versionId;
        public final Path gameDir;
        public final String playerName;
        public final String uuid;
        public final int memoryMb;
        public final String javaPath; // null → auto-detect via JavaRuntime.find()

        public LaunchOptions(String versionId, Path gameDir, String playerName, String uuid,
                int memoryMb, String javaPath) {
            this.versionId = versionId;
            this.gameDir = gameDir;
            this.playerName = playerName;
            this.uuid = uuid;
            this.memoryMb = memoryMb;
            this.javaPath = javaPath;
        }
    }

    private final LauncherPaths paths;
    private final VersionInstaller installer;

    public GameLauncher(LauncherPaths paths, VersionInstaller installer) {
        this.paths = paths;
        this.installer = installer;
    }

    public Process launch(LaunchOptions opts) throws Exception {
        Path versionDir = paths.versionsDir().resolve(opts.versionId);
        VersionInfo info = installer.loadInstalled(opts.versionId);
        if (info == null) throw new IllegalStateException("Version not installed: " + opts.versionId);

        List<String> jvmArgs = buildJvmArgs(info, opts, versionDir);
        List<String> gameArgs = buildGameArgs(info, opts, versionDir);
        List<String> cp = buildClasspath(info, versionDir);

        Path javaExe = opts.javaPath != null ? Path.of(opts.javaPath) : JavaRuntime.find();
        List<String> command = new ArrayList<>();
        command.add(javaExe.toString());
        command.addAll(jvmArgs);
        command.add("-cp");
        command.add(String.join(File.pathSeparator, cp));
        command.add(info.mainClass());
        command.addAll(gameArgs);

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(opts.gameDir.toFile());
        pb.redirectErrorStream(true);
        return pb.start();
    }

    public List<String> buildJvmArgs(VersionInfo info, LaunchOptions opts, Path versionDir) {
        List<String> out = new ArrayList<>();
        JsonValue jvm = info.arguments().path("jvm");
        if (jvm != null && jvm.isArray()) {
            Map<String, String> ph = placeholders(info, versionDir, opts);
            for (JsonValue a : (List<JsonValue>) jvm.value()) {
                if (!RuleEvaluator.allowed(a.path("rules"), Map.of())) continue;
                String value = a.isTextual() ? a.asText() : a.path("value").asText();
                out.add(substitute(value, ph));
            }
        }
        out.add("-Xmx" + opts.memoryMb + "M");
        return out;
    }

    public List<String> buildGameArgs(VersionInfo info, LaunchOptions opts, Path versionDir) {
        List<String> out = new ArrayList<>();
        JsonValue game = info.arguments().path("game");
        if (game != null && game.isArray()) {
            Map<String, String> ph = placeholders(info, versionDir, opts);
            for (JsonValue a : (List<JsonValue>) game.value()) {
                if (!RuleEvaluator.allowed(a.path("rules"), Map.of())) continue;
                String value = a.isTextual() ? a.asText() : a.path("value").asText();
                out.add(substitute(value, ph));
            }
        }
        return out;
    }

    public List<String> buildClasspath(VersionInfo info, Path versionDir) {
        List<String> entries = new ArrayList<>();
        JsonValue client = info.downloads().path("client");
        if (client != null && client.path("url").isTextual()) {
            entries.add(versionDir.resolve(client.path("path").asText()).toString());
        }
        for (JsonValue lib : info.libraryNodes()) {
            JsonValue artifact = lib.path("downloads").path("artifact");
            if (artifact.path("url").isTextual()) {
                entries.add(paths.librariesDir().resolve(artifact.path("path").asText()).toString());
            }
        }
        return entries;
    }

    private Map<String, String> placeholders(VersionInfo info, Path versionDir, LaunchOptions opts) {
        Map<String, String> p = new HashMap<>();
        p.put("launcher_name", "MCRUX Launcher");
        p.put("launcher_version", "0.1.0-Legacy");
        p.put("version_name", info.id());
        p.put("version_type", info.type());
        p.put("version", info.id());
        p.put("game_directory", opts.gameDir.toString());
        p.put("library_directory", paths.librariesDir().toString());
        p.put("natives_directory", versionDir.resolve("natives").toString());
        p.put("assets_root", paths.assetsDir().toString());
        p.put("assets_index_name", info.assetIndexId() == null ? "" : info.assetIndexId());
        p.put("classpath", String.join(File.pathSeparator, buildClasspath(info, versionDir)));
        p.put("classpath_separator", File.pathSeparator);
        p.put("game_assets", paths.assetsDir().toString());
        p.put("game_assets_legacy", "false");
        p.put("auth_player_name", opts.playerName == null ? "Player" : opts.playerName);
        p.put("auth_uuid", opts.uuid == null ? "00000000-0000-0000-0000-000000000000" : opts.uuid);
        p.put("auth_access_token", "0");
        p.put("user_type", "legacy");
        p.put("user_properties", "{}");
        return p;
    }

    static String substitute(String s, Map<String, String> p) {
        Matcher m = PLACEHOLDER.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String key = m.group(1) != null ? m.group(1) : m.group(2);
            String v = p.getOrDefault(key, m.group(0));
            m.appendReplacement(sb, Matcher.quoteReplacement(v));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
