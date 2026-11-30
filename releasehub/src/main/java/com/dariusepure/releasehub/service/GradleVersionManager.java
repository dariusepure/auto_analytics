package com.dariusepure.releasehub.service;

import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GradleVersionManager {

    public static class VersionInfo {
        public String versionCode = "";
        public String versionName = "";
        public String fileName = "";
        public boolean success = false;
        public String message = "";
    }

    public static File getBuildGradleFile(File projectRoot) {
        if (projectRoot == null) return null;
        File f1 = new File(projectRoot, "app/build.gradle.kts");
        if (f1.exists()) return f1;
        File f2 = new File(projectRoot, "app/build.gradle");
        if (f2.exists()) return f2;
        return null;
    }

    public static VersionInfo loadVersion(File projectRoot) {
        VersionInfo info = new VersionInfo();
        File gradleFile = getBuildGradleFile(projectRoot);
        if (gradleFile == null || !gradleFile.exists()) {
            info.message = "❌ Error: build.gradle(.kts) not found in app/ folder!";
            return info;
        }

        try {
            String content = new String(Files.readAllBytes(gradleFile.toPath()));
            info.fileName = gradleFile.getName();

            Matcher codeMatcher = Pattern.compile("versionCode\\s*=\\s*(\\d+)").matcher(content);
            if (codeMatcher.find()) {
                info.versionCode = codeMatcher.group(1);
            }

            Matcher nameMatcher = Pattern.compile("versionName\\s*=\\s*\"([^\"]+)\"").matcher(content);
            if (nameMatcher.find()) {
                info.versionName = nameMatcher.group(1);
            }

            info.success = true;
            info.message = "🔄 Successfully loaded version from " + gradleFile.getName();
        } catch (Exception e) {
            info.message = "❌ Failed to load version: " + e.getMessage();
        }
        return info;
    }

    public static String saveVersion(File projectRoot, String newCode, String newName) {
        File gradleFile = getBuildGradleFile(projectRoot);
        if (gradleFile == null || !gradleFile.exists()) {
            return "❌ Error: build.gradle file not found.";
        }

        if (newCode == null || newCode.trim().isEmpty() || newName == null || newName.trim().isEmpty()) {
            return "❌ Error: Version code and name cannot be empty.";
        }

        try {
            String content = new String(Files.readAllBytes(gradleFile.toPath()));

            String updatedContent = content.replaceAll("versionCode\\s*=\\s*\\d+", "versionCode = " + newCode.trim());
            updatedContent = updatedContent.replaceAll("versionName\\s*=\\s*\"[^\"]+\"", "versionName = \"" + newName.trim() + "\"");

            Files.write(gradleFile.toPath(), updatedContent.getBytes());
            return "💾 Successfully updated " + gradleFile.getName() + " -> Code: " + newCode.trim() + ", Name: " + newName.trim();
        } catch (Exception e) {
            return "❌ Failed to save version: " + e.getMessage();
        }
    }
}
