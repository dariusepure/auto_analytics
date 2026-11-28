package com.dariusepure.releasehub;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.regex.*;

public class ReleaseManagerApp extends JFrame {
    private JTextField pathField;
    private JTextField versionCodeField;
    private JTextField versionNameField;
    private JTextArea consoleArea;
    private JTextArea gitOutputArea;
    private File projectRoot;

    public ReleaseManagerApp() {
        setTitle("DDW Studio - ReleaseHub (Enterprise Edition)");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Try FlatLaf, fallback to system look and feel
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
            System.out.println("✅ FlatLaf loaded successfully!");
        } catch (Exception e) {
            System.out.println("⚠️ FlatLaf failed to load, falling back to system L&F: " + e.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        initComponents();

        // Default project root detection (parent of releasehub module or root project)
        File defaultProj = new File(System.getProperty("user.dir"));
        if (new File(defaultProj, "releasehub").exists()) {
            setProjectRoot(defaultProj);
        } else if (defaultProj.getParentFile() != null && new File(defaultProj.getParentFile(), "app/build.gradle.kts").exists()) {
            setProjectRoot(defaultProj.getParentFile());
        } else {
            setProjectRoot(new File("D:/Android Studio/Auto Analytics"));
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel: Project Directory selection
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBorder(new EmptyBorder(10, 10, 5, 10));

        JLabel rootLabel = new JLabel("Project Root:");
        rootLabel.setFont(rootLabel.getFont().deriveFont(Font.BOLD));
        topPanel.add(rootLabel, BorderLayout.WEST);

        pathField = new JTextField();
        pathField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        topPanel.add(pathField, BorderLayout.CENTER);

        JButton browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> chooseProjectFolder());
        topPanel.add(browseButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Tabbed Pane for Main Features & Git Studio
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBorder(new EmptyBorder(5, 10, 10, 10));

        tabbedPane.addTab("🚀 Release & Build", createReleasePanel());
        tabbedPane.addTab("🌿 Git Studio & Diffs", createGitPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createReleasePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Version Card Panel
        JPanel versionCard = new JPanel(new GridBagLayout());
        versionCard.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), " Version Configuration ", 0, 0, new Font("SansSerif", Font.BOLD, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Version Code
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1;
        versionCard.add(new JLabel("Version Code:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.5;
        versionCodeField = new JTextField();
        versionCard.add(versionCodeField, gbc);

        gbc.gridx = 2; gbc.weightx = 0.4;
        JButton incCodeBtn = new JButton("+1 Code");
        incCodeBtn.addActionListener(e -> incrementVersionCode());
        versionCard.add(incCodeBtn, gbc);

        // Row 2: Version Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.1;
        versionCard.add(new JLabel("Version Name:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.5;
        versionNameField = new JTextField();
        versionCard.add(versionNameField, gbc);

        gbc.gridx = 2; gbc.weightx = 0.4;
        JButton incPatchBtn = new JButton("+1 Patch (v1.3.X)");
        incPatchBtn.addActionListener(e -> incrementPatchVersion());
        versionCard.add(incPatchBtn, gbc);

        panel.add(versionCard);
        panel.add(Box.createVerticalStrut(10));

        // Action Buttons Panel
        JPanel actionCard = new JPanel(new GridLayout(1, 5, 8, 8));
        actionCard.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), " Pipeline Actions ", 0, 0, new Font("SansSerif", Font.BOLD, 12)
        ));

        JButton loadBtn = new JButton("Reload");
        loadBtn.addActionListener(e -> loadVersionFromGradle());
        actionCard.add(loadBtn);

        JButton saveBtn = new JButton("Save Gradle");
        saveBtn.addActionListener(e -> saveVersionToGradle());
        actionCard.add(saveBtn);

        JButton commitBtn = new JButton("Git Commit & Tag");
        commitBtn.addActionListener(e -> gitCommitAndTag());
        actionCard.add(commitBtn);

        JButton buildBtn = new JButton("Build APK");
        buildBtn.addActionListener(e -> buildReleaseApk());
        actionCard.add(buildBtn);

        JButton openFolderBtn = new JButton("Open APK Folder");
        openFolderBtn.addActionListener(e -> openApkFolder());
        actionCard.add(openFolderBtn);

        panel.add(actionCard);
        panel.add(Box.createVerticalStrut(10));

        // Console Log Area
        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(consoleArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), " Execution Logs ", 0, 0, new Font("SansSerif", Font.BOLD, 12)
        ));

        panel.add(scrollPane);
        return panel;
    }

    private JPanel createGitPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Git Toolbar buttons
        JPanel toolbar = new JPanel(new GridLayout(1, 5, 8, 8));
        toolbar.setBorder(BorderFactory.createTitledBorder(" Git Operations "));

        JButton statusBtn = new JButton("Git Status");
        statusBtn.addActionListener(e -> runGitCommand(new String[]{"git", "status"}, "Git Status"));
        toolbar.add(statusBtn);

        JButton diffBtn = new JButton("View Diff (Gradle)");
        diffBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff", "app/build.gradle.kts"}, "Gradle Diffs"));
        toolbar.add(diffBtn);

        JButton diffAllBtn = new JButton("View All Diffs");
        diffAllBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff"}, "All Uncommitted Diffs"));
        toolbar.add(diffAllBtn);

        JButton logBtn = new JButton("Git Log (Last 10)");
        logBtn.addActionListener(e -> runGitCommand(new String[]{"git", "log", "-n", "10", "--pretty=format:%h | %ad | %s", "--date=short"}, "Recent Commits (with Date)"));
        toolbar.add(logBtn);

        JButton clearGitBtn = new JButton("Clear Console");
        clearGitBtn.addActionListener(e -> gitOutputArea.setText(""));
        toolbar.add(clearGitBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        // Git Output Text Area
        gitOutputArea = new JTextArea();
        gitOutputArea.setEditable(false);
        gitOutputArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(gitOutputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), " Git Output & Diffs ", 0, 0, new Font("SansSerif", Font.BOLD, 12)
        ));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void chooseProjectFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (projectRoot != null) {
            chooser.setCurrentDirectory(projectRoot);
        }
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            setProjectRoot(chooser.getSelectedFile());
        }
    }

    private void setProjectRoot(File dir) {
        projectRoot = dir;
        pathField.setText(dir.getAbsolutePath());
        log("📁 Project root set to: " + dir.getAbsolutePath());
        loadVersionFromGradle();
    }

    private File getBuildGradleFile() {
        if (projectRoot == null) return null;
        File f1 = new File(projectRoot, "app/build.gradle.kts");
        if (f1.exists()) return f1;
        File f2 = new File(projectRoot, "app/build.gradle");
        if (f2.exists()) return f2;
        return null;
    }

    private void loadVersionFromGradle() {
        File gradleFile = getBuildGradleFile();
        if (gradleFile == null || !gradleFile.exists()) {
            log("❌ Error: build.gradle(.kts) not found in app/ folder!");
            return;
        }

        try {
            String content = new String(Files.readAllBytes(gradleFile.toPath()));

            Matcher codeMatcher = Pattern.compile("versionCode\\s*=\\s*(\\d+)").matcher(content);
            if (codeMatcher.find()) {
                versionCodeField.setText(codeMatcher.group(1));
            }

            Matcher nameMatcher = Pattern.compile("versionName\\s*=\\s*\"([^\"]+)\"").matcher(content);
            if (nameMatcher.find()) {
                versionNameField.setText(nameMatcher.group(1));
            }

            log("🔄 Successfully loaded version from " + gradleFile.getName());
        } catch (Exception e) {
            log("❌ Failed to load version: " + e.getMessage());
        }
    }

    private void saveVersionToGradle() {
        File gradleFile = getBuildGradleFile();
        if (gradleFile == null || !gradleFile.exists()) {
            log("❌ Error: build.gradle file not found.");
            return;
        }

        String newCode = versionCodeField.getText().trim();
        String newName = versionNameField.getText().trim();

        if (newCode.isEmpty() || newName.isEmpty()) {
            log("❌ Error: Version code and name cannot be empty.");
            return;
        }

        try {
            String content = new String(Files.readAllBytes(gradleFile.toPath()));

            content = content.replaceAll("versionCode\\s*=\\s*\\d+", "versionCode = " + newCode);
            content = content.replaceAll("versionName\\s*=\\s*\"[^\"]+\"", "versionName = \"" + newName + "\"");

            Files.write(gradleFile.toPath(), content.getBytes());
            log("💾 Successfully updated " + gradleFile.getName() + " -> Code: " + newCode + ", Name: " + newName);
        } catch (Exception e) {
            log("❌ Failed to save version: " + e.getMessage());
        }
    }

    private void incrementVersionCode() {
        try {
            int code = Integer.parseInt(versionCodeField.getText().trim());
            versionCodeField.setText(String.valueOf(code + 1));
            log("⚡ Increment version code to " + (code + 1));
        } catch (NumberFormatException e) {
            log("❌ Invalid version code number.");
        }
    }

    private void incrementPatchVersion() {
        try {
            incrementVersionCode();
            String name = versionNameField.getText().trim();
            String[] parts = name.split("\\.");
            if (parts.length == 3) {
                int patch = Integer.parseInt(parts[2]);
                parts[2] = String.valueOf(patch + 1);
                String newName = parts[0] + "." + parts[1] + "." + parts[2];
                versionNameField.setText(newName);
                log("⚡ Increment patch version name to " + newName);
            }
        } catch (Exception e) {
            log("❌ Could not auto-increment patch version name.");
        }
    }

    private void gitCommitAndTag() {
        if (projectRoot == null) return;
        String versionName = versionNameField.getText().trim();
        String versionCode = versionCodeField.getText().trim();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Create git commit and tag for v" + versionName + " (code " + versionCode + ")?",
            "Confirm Git Commit", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        runCommandAsync(new String[]{"git", "add", "app/build.gradle.kts"}, projectRoot);
        runCommandAsync(new String[]{"git", "commit", "-m", "Release v" + versionName + " (code " + versionCode + ")"}, projectRoot);
        runCommandAsync(new String[]{"git", "tag", "v" + versionName}, projectRoot);
    }

    private void buildReleaseApk() {
        if (projectRoot == null) return;
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String gradlew = isWindows ? "gradlew.bat" : "./gradlew";

        log("🚀 Starting Gradle build (assembleRelease)...");
        new Thread(() -> {
            runCommand(new String[]{projectRoot.getAbsolutePath() + "/" + gradlew, "assembleRelease"}, projectRoot);
        }).start();
    }

    private void openApkFolder() {
        if (projectRoot == null) return;
        File apkDir = new File(projectRoot, "app/build/outputs/apk/release");
        if (!apkDir.exists()) {
            apkDir = new File(projectRoot, "app/build/outputs/apk/debug");
        }
        try {
            if (apkDir.exists()) {
                Desktop.getDesktop().open(apkDir);
                log("📂 Opened APK folder: " + apkDir.getAbsolutePath());
            } else {
                log("⚠️ APK folder does not exist yet. Run build first.");
            }
        } catch (Exception e) {
            log("❌ Could not open folder: " + e.getMessage());
        }
    }

    private void runGitCommand(String[] command, String title) {
        if (projectRoot == null) return;
        new Thread(() -> {
            try {
                gitOutputArea.append("=== " + title + " ===\n");
                ProcessBuilder pb = new ProcessBuilder(command);
                pb.directory(projectRoot);
                pb.redirectErrorStream(true);
                Process process = pb.start();

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        final String l = line;
                        SwingUtilities.invokeLater(() -> gitOutputArea.append(l + "\n"));
                    }
                }
                process.waitFor();
                SwingUtilities.invokeLater(() -> gitOutputArea.append("\n"));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> gitOutputArea.append("❌ Error: " + e.getMessage() + "\n"));
            }
        }).start();
    }

    private void runCommandAsync(String[] command, File dir) {
        new Thread(() -> runCommand(command, dir)).start();
    }

    private void runCommand(String[] command, File dir) {
        try {
            log("⚙️ Running: " + String.join(" ", command));
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(dir);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log(line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                log("✅ Command finished successfully!");
            } else {
                log("⚠️ Command finished with exit code: " + exitCode);
            }
        } catch (Exception e) {
            log("❌ Command error: " + e.getMessage());
        }
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            consoleArea.append(message + "\n");
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ReleaseManagerApp().setVisible(true);
        });
    }
}
