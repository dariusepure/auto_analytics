package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class GitPanel extends JPanel {
    private final JTextArea gitOutputArea;
    private final Consumer<String> logCallback;
    private File projectRoot;

    public GitPanel(Consumer<String> logCallback) {
        this.logCallback = logCallback;
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        gitOutputArea = ThemeManager.createStyledTextArea();

        // Git Toolbar with FlowLayout
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(ThemeManager.CARD_BG);
        toolbar.setBorder(ThemeManager.createCustomTitledBorder("Git Operations"));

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
        new Thread(() -> {
            SwingUtilities.invokeLater(() -> gitOutputArea.append("=== " + title + " ===\n"));
            ProcessRunner.runCommandSync(command, projectRoot, line -> {
                SwingUtilities.invokeLater(() -> gitOutputArea.append(line + "\n"));
                if (logCallback != null) {
                    logCallback.accept("[" + title + "] " + line);
                }
            });
            SwingUtilities.invokeLater(() -> gitOutputArea.append("\n"));
        }).start();
    }
}
