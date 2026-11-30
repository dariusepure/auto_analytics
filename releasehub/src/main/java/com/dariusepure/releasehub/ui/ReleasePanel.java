package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.GradleVersionManager;
import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class ReleasePanel extends JPanel {
    private JTextField versionCodeField;
    private JTextField versionNameField;
    private File projectRoot;
    private final Consumer<String> logCallback;

    public ReleasePanel(Consumer<String> logCallback) {
        this.logCallback = logCallback;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        // 1. Version & Git Configuration Card
        JPanel versionCard = new JPanel(new GridBagLayout());
        versionCard.setBackground(ThemeManager.CARD_BG);
        versionCard.setBorder(ThemeManager.createCustomTitledBorder("Version Configuration & Operations"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Version Code & Version Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel codeLabel = new JLabel("Version Code:");
        codeLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        versionCard.add(codeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        versionCodeField = ThemeManager.createStyledTextField();
        versionCodeField.setPreferredSize(new Dimension(80, 28));
        versionCard.add(versionCodeField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton decCodeBtn = new JButton("-");
        decCodeBtn.setFont(decCodeBtn.getFont().deriveFont(Font.BOLD, 14f));
        decCodeBtn.setToolTipText("Decrement Version Code (-1)");
        decCodeBtn.addActionListener(e -> decrementVersionCode());
        versionCard.add(decCodeBtn, gbc);

        gbc.gridx = 3; gbc.weightx = 0;
        JButton incCodeBtn = new JButton("+");
        incCodeBtn.setFont(incCodeBtn.getFont().deriveFont(Font.BOLD, 14f));
        incCodeBtn.setToolTipText("Increment Version Code (+1)");
        incCodeBtn.addActionListener(e -> incrementVersionCode());
        versionCard.add(incCodeBtn, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        JLabel nameLabel = new JLabel("   Version Name:");
        nameLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        versionCard.add(nameLabel, gbc);

        gbc.gridx = 5; gbc.weightx = 0.6;
        versionNameField = ThemeManager.createStyledTextField();
        versionNameField.setPreferredSize(new Dimension(100, 28));
        versionCard.add(versionNameField, gbc);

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

        add(versionCard);
        add(Box.createVerticalStrut(10));

        // 2. APK Builds Card (.apk)
        JPanel apkCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        apkCard.setBackground(ThemeManager.CARD_BG);
        apkCard.setBorder(ThemeManager.createCustomTitledBorder("APK Builds (.apk)"));

        JButton buildDebugApkBtn = new JButton("⚡ Build Debug APK");
        buildDebugApkBtn.addActionListener(e -> ProcessRunner.runGradleTask(projectRoot, "assembleDebug", "Debug APK", logCallback));
        apkCard.add(buildDebugApkBtn);

        JButton buildReleaseApkBtn = new JButton("🚀 Build Release APK");
        buildReleaseApkBtn.setFont(buildReleaseApkBtn.getFont().deriveFont(Font.BOLD));
        buildReleaseApkBtn.addActionListener(e -> ProcessRunner.runGradleTask(projectRoot, "assembleRelease", "Release APK", logCallback));
        apkCard.add(buildReleaseApkBtn);

        JButton openApkFolderBtn = new JButton("📂 Open APK Folder");
        openApkFolderBtn.addActionListener(e -> openFolder("app/build/outputs/apk/release", "app/build/outputs/apk", "APK"));
        apkCard.add(openApkFolderBtn);

        add(apkCard);
        add(Box.createVerticalStrut(10));

        // 3. AAB Builds Card (.aab)
        JPanel aabCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        aabCard.setBackground(ThemeManager.CARD_BG);
        aabCard.setBorder(ThemeManager.createCustomTitledBorder("Android App Bundle Builds (.aab)"));

        JButton buildDebugAabBtn = new JButton("⚡ Build Debug AAB");
        buildDebugAabBtn.addActionListener(e -> ProcessRunner.runGradleTask(projectRoot, "bundleDebug", "Debug AAB", logCallback));
        aabCard.add(buildDebugAabBtn);

        JButton buildReleaseAabBtn = new JButton("📦 Build Release AAB");
        buildReleaseAabBtn.setFont(buildReleaseAabBtn.getFont().deriveFont(Font.BOLD));
        buildReleaseAabBtn.addActionListener(e -> ProcessRunner.runGradleTask(projectRoot, "bundleRelease", "Release AAB", logCallback));
        aabCard.add(buildReleaseAabBtn);

        JButton openAabFolderBtn = new JButton("📂 Open AAB Folder");
        openAabFolderBtn.addActionListener(e -> openFolder("app/build/outputs/bundle/release", "app/build/outputs/bundle", "AAB"));
        aabCard.add(openAabFolderBtn);

        add(aabCard);
        add(Box.createVerticalStrut(10));

        // 4. Info Banner Card
        JPanel statusCard = new JPanel(new BorderLayout());
        statusCard.setBackground(ThemeManager.CARD_BG);
        statusCard.setBorder(ThemeManager.createCustomTitledBorder("Release Status & Logs Info"));

        JLabel infoLabel = new JLabel("<html><body style='padding: 8px; color: #DFE1E5; font-size: 11px;'>"
            + "💡 <b>Tip:</b> You can build <b>Debug</b> or <b>Release</b> variants for <b>APK</b> and <b>AAB</b> packages (Google Play Store).<br/>"
            + "Open the <b>📜 Execution Logs</b> tab to track live build output and process logs."
            + "</body></html>");
        statusCard.add(infoLabel, BorderLayout.CENTER);

        add(statusCard);
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
        loadVersionFromGradle();
    }

    public void loadVersionFromGradle() {
        GradleVersionManager.VersionInfo info = GradleVersionManager.loadVersion(projectRoot);
        if (info.success) {
            versionCodeField.setText(info.versionCode);
            versionNameField.setText(info.versionName);
        }
        log(info.message);
    }

    private void saveVersionToGradle() {
        String msg = GradleVersionManager.saveVersion(projectRoot, versionCodeField.getText(), versionNameField.getText());
        log(msg);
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

    private void decrementVersionCode() {
        try {
            int code = Integer.parseInt(versionCodeField.getText().trim());
            if (code > 1) {
                versionCodeField.setText(String.valueOf(code - 1));
                log("⚡ Decrement version code to " + (code - 1));
            }
        } catch (NumberFormatException e) {
            log("❌ Invalid version code number.");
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

        ProcessRunner.runCommandAsync(new String[]{"git", "add", "app/build.gradle.kts"}, projectRoot, logCallback);
        ProcessRunner.runCommandAsync(new String[]{"git", "commit", "-m", "Release v" + versionName + " (code " + versionCode + ")"}, projectRoot, logCallback);
        ProcessRunner.runCommandAsync(new String[]{"git", "tag", "v" + versionName}, projectRoot, logCallback);
    }

    private void openFolder(String preferredPath, String fallbackPath, String displayName) {
        if (projectRoot == null) return;
        File dir = new File(projectRoot, preferredPath);
        if (!dir.exists()) {
            dir = new File(projectRoot, fallbackPath);
        }
        try {
            if (dir.exists()) {
                Desktop.getDesktop().open(dir);
                log("📂 Opened " + displayName + " folder: " + dir.getAbsolutePath());
            } else {
                log("⚠️ " + displayName + " folder does not exist yet. Run build first.");
            }
        } catch (Exception e) {
            log("❌ Could not open folder: " + e.getMessage());
        }
    }

    private void log(String message) {
        if (logCallback != null) {
            logCallback.accept(message);
        }
    }
}
