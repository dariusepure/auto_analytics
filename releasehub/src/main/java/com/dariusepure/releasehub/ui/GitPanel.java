package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class GitPanel extends JPanel {
    private final JTextArea gitOutputArea;
    private final Consumer<String> logCallback;
    private final BiConsumer<Boolean, String> progressCallback;
    private File projectRoot;

    public GitPanel(Consumer<String> logCallback, BiConsumer<Boolean, String> progressCallback) {
        this.logCallback = logCallback;
        this.progressCallback = progressCallback;
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        gitOutputArea = ThemeManager.createStyledTextArea();

        // Git Toolbar with FlowLayout
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(ThemeManager.CARD_BG);
        toolbar.setBorder(ThemeManager.createCustomTitledBorder("Git Operations"));

        JButton statusBtn = ThemeManager.createColorfulButton("📊 Git Status", ThemeManager.ACCENT_CYAN);
        statusBtn.addActionListener(e -> runGitCommand(new String[]{"git", "status"}, "Git Status"));
        toolbar.add(statusBtn);

        JButton diffBtn = ThemeManager.createColorfulButton("📝 View Diff (Gradle)", ThemeManager.ACCENT_BLUE);
        diffBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff", "app/build.gradle.kts"}, "Gradle Diffs"));
        toolbar.add(diffBtn);

        JButton diffAllBtn = ThemeManager.createColorfulButton("🔍 View All Diffs", ThemeManager.ACCENT_PURPLE);
        diffAllBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff"}, "All Uncommitted Diffs"));
        toolbar.add(diffAllBtn);

        JButton logBtn = ThemeManager.createColorfulButton("📜 Git Log (Last 10)", ThemeManager.ACCENT_AMBER);
        logBtn.addActionListener(e -> runGitCommand(new String[]{"git", "log", "-n", "10", "--pretty=format:%h | %ad | %s", "--date=short"}, "Recent Commits"));
        toolbar.add(logBtn);

        JButton clearGitBtn = ThemeManager.createColorfulButton("🧹 Clear Console", ThemeManager.CARD_BG);
        clearGitBtn.addActionListener(e -> gitOutputArea.setText(""));
        toolbar.add(clearGitBtn);

        add(toolbar, BorderLayout.NORTH);

        // Git Output Text Area
        JScrollPane scrollPane = ThemeManager.createStyledScrollPane(gitOutputArea, "Git Output & Diffs");
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
    }

    private void runGitCommand(String[] command, String title) {
        if (projectRoot == null) return;
        if (progressCallback != null) {
            progressCallback.accept(true, title);
        }
        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> gitOutputArea.append("=== " + title + " ===\n"));
                ProcessRunner.runCommandSync(command, projectRoot, line -> {
                    SwingUtilities.invokeLater(() -> gitOutputArea.append(line + "\n"));
                    if (logCallback != null) {
                        logCallback.accept("[" + title + "] " + line);
                    }
                });
                SwingUtilities.invokeLater(() -> gitOutputArea.append("\n"));
            } finally {
                if (progressCallback != null) {
                    progressCallback.accept(false, title);
                }
            }
        }).start();
    }
}
