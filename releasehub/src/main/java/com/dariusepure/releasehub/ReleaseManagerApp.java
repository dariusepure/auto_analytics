package com.dariusepure.releasehub;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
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
    private JLabel headerIconLabel;
    private File projectRoot;

    // Modern Dark Theme Palette
    private static final Color DARK_BG = new Color(30, 31, 34);        // Main app background (#1E1F22)
    private static final Color CARD_BG = new Color(43, 45, 48);        // Card / section background (#2B2D30)
    private static final Color INPUT_BG = new Color(24, 25, 27);       // Input field background (#18191B)
    private static final Color LOG_BG = new Color(18, 19, 21);         // Console log background (#121315)
    private static final Color BORDER_COLOR = new Color(65, 69, 74);    // Clean dark border (#41454A)
    private static final Color TEXT_PRIMARY = new Color(223, 225, 229); // Primary text (#DFE1E5)
    private static final Color TEXT_MUTED = new Color(160, 165, 175);   // Muted/Header text (#A0A5AF)

    public ReleaseManagerApp() {
        setTitle("Auto Analytics - ReleaseHub");
        setSize(980, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setupTheme();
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

        updateAppIcon();
    }

    private void setupTheme() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // Apply dark background to content pane & root frame
        getContentPane().setBackground(DARK_BG);
        if (getRootPane() != null) {
            getRootPane().setBackground(DARK_BG);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel: App Icon & Project Directory selection
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(DARK_BG);
        topPanel.setBorder(new EmptyBorder(10, 10, 5, 10));

        JPanel westPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        westPanel.setOpaque(false);

        headerIconLabel = new JLabel();
        westPanel.add(headerIconLabel);

        JLabel rootLabel = new JLabel("Project Root:");
        rootLabel.setFont(rootLabel.getFont().deriveFont(Font.BOLD));
        rootLabel.setForeground(TEXT_PRIMARY);
        westPanel.add(rootLabel);

        topPanel.add(westPanel, BorderLayout.WEST);

        pathField = createStyledTextField();
        pathField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        topPanel.add(pathField, BorderLayout.CENTER);

        JButton browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> chooseProjectFolder());
        topPanel.add(browseButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Tabbed Pane for Main Features, Logs & Git Studio
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(DARK_BG);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setBorder(new EmptyBorder(5, 10, 10, 10));

        tabbedPane.addTab("🚀 Release & Build", createReleasePanel());
        tabbedPane.addTab("📜 Execution Logs", createLogsPanel());
        tabbedPane.addTab("🌿 Git Studio & Diffs", createGitPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createReleasePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // 1. Version & Git Configuration Card
        JPanel versionCard = new JPanel(new GridBagLayout());
        versionCard.setBackground(CARD_BG);
        versionCard.setBorder(createCustomTitledBorder("Version Configuration & Operations"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Version Code & Version Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel codeLabel = new JLabel("Version Code:");
        codeLabel.setForeground(TEXT_PRIMARY);
        versionCard.add(codeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        versionCodeField = createStyledTextField();
        versionCodeField.setPreferredSize(new Dimension(80, 28));
        versionCard.add(versionCodeField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton incCodeBtn = new JButton("+");
        incCodeBtn.setFont(incCodeBtn.getFont().deriveFont(Font.BOLD, 14f));
        incCodeBtn.setToolTipText("Increment Version Code (+1)");
        incCodeBtn.addActionListener(e -> incrementVersionCode());
        versionCard.add(incCodeBtn, gbc);

        gbc.gridx = 3; gbc.weightx = 0;
        JLabel nameLabel = new JLabel("   Version Name:");
        nameLabel.setForeground(TEXT_PRIMARY);
        versionCard.add(nameLabel, gbc);

        gbc.gridx = 4; gbc.weightx = 0.6;
        versionNameField = createStyledTextField();
        versionNameField.setPreferredSize(new Dimension(100, 28));
        versionCard.add(versionNameField, gbc);

        gbc.gridx = 5; gbc.weightx = 0;
        JButton incPatchBtn = new JButton("+1 Patch");
        incPatchBtn.addActionListener(e -> incrementPatchVersion());
        versionCard.add(incPatchBtn, gbc);

        // Row 1: Reload, Save, Git Tag
        gbc.gridy = 1; gbc.gridx = 0; gbc.gridwidth = 6;
        JPanel versionActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        versionActions.setOpaque(false);

        JButton loadBtn = new JButton("🔄 Reload Gradle");
        loadBtn.addActionListener(e -> loadVersionFromGradle());
        versionActions.add(loadBtn);

        JButton saveBtn = new JButton("💾 Save Gradle");
        saveBtn.addActionListener(e -> saveVersionToGradle());
        versionActions.add(saveBtn);

        JButton commitBtn = new JButton("🏷️ Git Commit & Tag");
        commitBtn.addActionListener(e -> gitCommitAndTag());
        versionActions.add(commitBtn);

        versionCard.add(versionActions, gbc);

        panel.add(versionCard);
        panel.add(Box.createVerticalStrut(10));

        // 2. APK Builds Card (.apk)
        JPanel apkCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        apkCard.setBackground(CARD_BG);
        apkCard.setBorder(createCustomTitledBorder("APK Builds (.apk)"));

        JButton buildDebugApkBtn = new JButton("⚡ Build Debug APK");
        buildDebugApkBtn.addActionListener(e -> buildGradleTask("assembleDebug", "Debug APK"));
        apkCard.add(buildDebugApkBtn);

        JButton buildReleaseApkBtn = new JButton("🚀 Build Release APK");
        buildReleaseApkBtn.setFont(buildReleaseApkBtn.getFont().deriveFont(Font.BOLD));
        buildReleaseApkBtn.addActionListener(e -> buildGradleTask("assembleRelease", "Release APK"));
        apkCard.add(buildReleaseApkBtn);

        JButton openApkFolderBtn = new JButton("📂 Open APK Folder");
        openApkFolderBtn.addActionListener(e -> openApkFolder());
        apkCard.add(openApkFolderBtn);

        panel.add(apkCard);
        panel.add(Box.createVerticalStrut(10));

        // 3. AAB Builds Card (.aab)
        JPanel aabCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        aabCard.setBackground(CARD_BG);
        aabCard.setBorder(createCustomTitledBorder("Android App Bundle Builds (.aab)"));

        JButton buildDebugAabBtn = new JButton("⚡ Build Debug AAB");
        buildDebugAabBtn.addActionListener(e -> buildGradleTask("bundleDebug", "Debug AAB"));
        aabCard.add(buildDebugAabBtn);

        JButton buildReleaseAabBtn = new JButton("📦 Build Release AAB");
        buildReleaseAabBtn.setFont(buildReleaseAabBtn.getFont().deriveFont(Font.BOLD));
        buildReleaseAabBtn.addActionListener(e -> buildGradleTask("bundleRelease", "Release AAB"));
        aabCard.add(buildReleaseAabBtn);

        JButton openAabFolderBtn = new JButton("📂 Open AAB Folder");
        openAabFolderBtn.addActionListener(e -> openAabFolder());
        aabCard.add(openAabFolderBtn);

        panel.add(aabCard);
        panel.add(Box.createVerticalStrut(10));

        // 4. Info Banner Card
        JPanel statusCard = new JPanel(new BorderLayout());
        statusCard.setBackground(CARD_BG);
        statusCard.setBorder(createCustomTitledBorder("Release Status & Logs Info"));

        JLabel infoLabel = new JLabel("<html><body style='padding: 8px; color: #DFE1E5; font-size: 11px;'>"
            + "💡 <b>Sfat:</b> Poți compila variante <b>Debug</b> sau <b>Release</b> pentru pachete <b>APK</b> și <b>AAB</b> (Google Play Store).<br/>"
            + "Pentru a urmări procesul de compilare în timp real, deschide pagina <b>📜 Execution Logs</b>."
            + "</body></html>");
        statusCard.add(infoLabel, BorderLayout.CENTER);

        panel.add(statusCard);
        return panel;
    }

    private JPanel createLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Toolbar for Log Actions
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(CARD_BG);
        toolbar.setBorder(createCustomTitledBorder("Log Controls"));

        JButton clearBtn = new JButton("🧹 Clear Logs");
        clearBtn.addActionListener(e -> consoleArea.setText(""));
        toolbar.add(clearBtn);

        JButton copyBtn = new JButton("📋 Copy Logs");
        copyBtn.addActionListener(e -> {
            consoleArea.selectAll();
            consoleArea.copy();
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            JOptionPane.showMessageDialog(this, "Logs copied to clipboard!", "Info", JOptionPane.INFORMATION_MESSAGE);
        });
        toolbar.add(copyBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        // Console Area
        consoleArea = createStyledTextArea();
        JScrollPane scrollPane = createStyledScrollPane(consoleArea, "System & Pipeline Execution Logs");

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGitPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Git Toolbar with FlowLayout for natural, compact button spacing
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(CARD_BG);
        toolbar.setBorder(createCustomTitledBorder("Git Operations"));

        JButton statusBtn = new JButton("📊 Git Status");
        statusBtn.addActionListener(e -> runGitCommand(new String[]{"git", "status"}, "Git Status"));
        toolbar.add(statusBtn);

        JButton diffBtn = new JButton("📝 View Diff (Gradle)");
        diffBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff", "app/build.gradle.kts"}, "Gradle Diffs"));
        toolbar.add(diffBtn);

        JButton diffAllBtn = new JButton("🔍 View All Diffs");
        diffAllBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff"}, "All Uncommitted Diffs"));
        toolbar.add(diffAllBtn);

        JButton logBtn = new JButton("📜 Git Log (Last 10)");
        logBtn.addActionListener(e -> runGitCommand(new String[]{"git", "log", "-n", "10", "--pretty=format:%h | %ad | %s", "--date=short"}, "Recent Commits"));
        toolbar.add(logBtn);

        JButton clearGitBtn = new JButton("🧹 Clear Console");
        clearGitBtn.addActionListener(e -> gitOutputArea.setText(""));
        toolbar.add(clearGitBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        // Git Output Text Area
        gitOutputArea = createStyledTextArea();
        JScrollPane scrollPane = createStyledScrollPane(gitOutputArea, "Git Output & Diffs");

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private Image loadAppIcon() {
        if (projectRoot != null) {
            File iconFile = new File(projectRoot, "app/src/main/ic_launcher-playstore.png");
            if (iconFile.exists()) {
                try {
                    return ImageIO.read(iconFile);
                } catch (Exception ignored) {}
            }
        }
        try {
            var url = getClass().getResource("/ic_launcher.png");
            if (url != null) {
                return ImageIO.read(url);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void updateAppIcon() {
        Image appIcon = loadAppIcon();
        if (appIcon != null) {
            setIconImage(appIcon);
            if (headerIconLabel != null) {
                Image scaled = appIcon.getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                headerIconLabel.setIcon(new ImageIcon(scaled));
            }
        }
    }

    private Border createCustomTitledBorder(String title) {
        Border outerLine = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
        Border innerPadding = new EmptyBorder(6, 8, 8, 8);
        Border compound = BorderFactory.createCompoundBorder(outerLine, innerPadding);
        return BorderFactory.createTitledBorder(
            compound,
            " " + title + " ",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12),
            TEXT_MUTED
        );
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            new EmptyBorder(4, 6, 4, 6)
        ));
        return field;
    }

    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(LOG_BG);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(TEXT_PRIMARY);
        return area;
    }

    private JScrollPane createStyledScrollPane(JComponent content, String title) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBackground(DARK_BG);
        scrollPane.getViewport().setBackground(LOG_BG);
        scrollPane.setBorder(createCustomTitledBorder(title));
        return scrollPane;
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
        updateAppIcon();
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

    private void buildGradleTask(String taskName, String artifactDisplayName) {
        if (projectRoot == null) return;
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String gradlew = isWindows ? "gradlew.bat" : "./gradlew";

        log("🚀 Starting Gradle build (" + taskName + ") for " + artifactDisplayName + "...");
        new Thread(() -> {
            runCommand(new String[]{projectRoot.getAbsolutePath() + "/" + gradlew, taskName}, projectRoot);
        }).start();
    }

    private void openApkFolder() {
        if (projectRoot == null) return;
        File apkDir = new File(projectRoot, "app/build/outputs/apk/release");
        if (!apkDir.exists()) {
            apkDir = new File(projectRoot, "app/build/outputs/apk/debug");
        }
        if (!apkDir.exists()) {
            apkDir = new File(projectRoot, "app/build/outputs/apk");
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

    private void openAabFolder() {
        if (projectRoot == null) return;
        File aabDir = new File(projectRoot, "app/build/outputs/bundle/release");
        if (!aabDir.exists()) {
            aabDir = new File(projectRoot, "app/build/outputs/bundle/debug");
        }
        if (!aabDir.exists()) {
            aabDir = new File(projectRoot, "app/build/outputs/bundle");
        }
        try {
            if (aabDir.exists()) {
                Desktop.getDesktop().open(aabDir);
                log("📂 Opened AAB folder: " + aabDir.getAbsolutePath());
            } else {
                log("⚠️ AAB folder does not exist yet. Run build first.");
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
                        final String logLine = line;
                        SwingUtilities.invokeLater(() -> gitOutputArea.append(logLine + "\n"));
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
            if (consoleArea != null) {
                consoleArea.append(message + "\n");
                consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            }
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new ReleaseManagerApp().setVisible(true);
        });
    }
}
