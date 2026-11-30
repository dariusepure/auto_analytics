package com.dariusepure.releasehub;

import com.dariusepure.releasehub.theme.ThemeManager;
import com.dariusepure.releasehub.ui.GitPanel;
import com.dariusepure.releasehub.ui.LogsPanel;
import com.dariusepure.releasehub.ui.ReleasePanel;
import com.dariusepure.releasehub.util.AppIconLoader;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class ReleaseManagerApp extends JFrame {
    private JTextField pathField;
    private JLabel headerIconLabel;
    private File projectRoot;

    private ReleasePanel releasePanel;
    private LogsPanel logsPanel;
    private GitPanel gitPanel;

    public ReleaseManagerApp() {
        String appVersion = "1.0.0";
        try {
            String ver = getClass().getPackage().getImplementationVersion();
            if (ver != null && !ver.isEmpty()) {
                appVersion = ver;
            }
        } catch (Exception ignored) {}

        setTitle("Auto Analytics - ReleaseHub v" + appVersion);
        setSize(980, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ThemeManager.setupFlatLaf();
        setupFrameBackground();
        initComponents();

        // Default project root detection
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

    private void setupFrameBackground() {
        getContentPane().setBackground(ThemeManager.DARK_BG);
        if (getRootPane() != null) {
            getRootPane().setBackground(ThemeManager.DARK_BG);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel: App Icon & Project Directory selection
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(ThemeManager.DARK_BG);
        topPanel.setBorder(new EmptyBorder(10, 10, 5, 10));

        JPanel westPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        westPanel.setOpaque(false);

        headerIconLabel = new JLabel();
        westPanel.add(headerIconLabel);

        JLabel rootLabel = new JLabel("Project Root:");
        rootLabel.setFont(rootLabel.getFont().deriveFont(Font.BOLD));
        rootLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        westPanel.add(rootLabel);

        topPanel.add(westPanel, BorderLayout.WEST);

        pathField = ThemeManager.createStyledTextField();
        pathField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        topPanel.add(pathField, BorderLayout.CENTER);

        JButton browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> chooseProjectFolder());
        topPanel.add(browseButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Panels
        logsPanel = new LogsPanel();
        releasePanel = new ReleasePanel(logsPanel::log);
        gitPanel = new GitPanel(logsPanel::log);

        // Tabbed Pane for Main Features, Logs & Git Studio
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(ThemeManager.DARK_BG);
        tabbedPane.setForeground(ThemeManager.TEXT_PRIMARY);
        tabbedPane.setBorder(new EmptyBorder(5, 10, 10, 10));

        tabbedPane.addTab("🚀 Release & Build", releasePanel);
        tabbedPane.addTab("📜 Execution Logs", logsPanel);
        tabbedPane.addTab("🌿 Git Studio & Diffs", gitPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void updateAppIcon() {
        Image appIcon = AppIconLoader.loadAppIcon(projectRoot);
        if (appIcon != null) {
            setIconImage(appIcon);
            if (headerIconLabel != null) {
                Image scaled = appIcon.getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                headerIconLabel.setIcon(new ImageIcon(scaled));
            }
        }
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
        this.projectRoot = dir;
        pathField.setText(dir.getAbsolutePath());
        if (logsPanel != null) {
            logsPanel.log("📁 Project root set to: " + dir.getAbsolutePath());
        }
        updateAppIcon();

        if (releasePanel != null) {
            releasePanel.setProjectRoot(dir);
        }
        if (gitPanel != null) {
            gitPanel.setProjectRoot(dir);
        }
    }

    public static void main(String[] args) {
        ThemeManager.setupFlatLaf();

        SwingUtilities.invokeLater(() -> {
            new ReleaseManagerApp().setVisible(true);
        });
    }
}
