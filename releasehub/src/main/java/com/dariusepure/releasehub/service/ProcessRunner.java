package com.dariusepure.releasehub.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.function.Consumer;

public class ProcessRunner {

    public static void runCommandAsync(String[] command, File dir, Consumer<String> logCallback) {
        new Thread(() -> runCommandSync(command, dir, logCallback)).start();
    }

    public static void runCommandSync(String[] command, File dir, Consumer<String> logCallback) {
        try {
            logCallback.accept("⚙️ Running: " + String.join(" ", command));
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(dir);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logCallback.accept(line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logCallback.accept("✅ Command finished successfully!");
            } else {
                logCallback.accept("⚠️ Command finished with exit code: " + exitCode);
            }
        } catch (Exception e) {
            logCallback.accept("❌ Command error: " + e.getMessage());
        }
    }

    public static void runGradleTask(File projectRoot, String taskName, String artifactDisplayName, Consumer<String> logCallback) {
        if (projectRoot == null) return;
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String gradlew = isWindows ? "gradlew.bat" : "./gradlew";

        logCallback.accept("🚀 Starting Gradle build (" + taskName + ") for " + artifactDisplayName + "...");
        runCommandAsync(new String[]{projectRoot.getAbsolutePath() + "/" + gradlew, taskName}, projectRoot, logCallback);
    }
}
