package com.mcrux.version;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Auto-detects a java executable: $JAVA_HOME/bin/java, then $PATH/java. */
public final class JavaRuntime {
    public static Path find() throws Exception {
        String home = System.getenv("JAVA_HOME");
        if (home != null) {
            Path p = Paths.get(home, "bin", "java");
            if (Files.isRegularFile(p) && Files.isExecutable(p)) return p;
        }
        String pathEnv = System.getenv("PATH");
        if (pathEnv != null) {
            for (String dir : pathEnv.split(java.io.File.pathSeparator)) {
                Path p = Paths.get(dir, "java");
                if (Files.isRegularFile(p) && Files.isExecutable(p)) return p;
            }
        }
        throw new IllegalStateException("java executable not found (set JAVA_HOME or add java to PATH)");
    }
}
