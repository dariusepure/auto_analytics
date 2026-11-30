package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LogsPanel extends JPanel {
    private final JTextArea consoleArea;

    public LogsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        consoleArea = ThemeManager.createStyledTextArea();

        // Toolbar for Log Actions
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(ThemeManager.CARD_BG);
        toolbar.setBorder(ThemeManager.createCustomTitledBorder("Log Controls"));

        JButton clearBtn = new JButton("🧹 Clear Logs");
        clearBtn.addActionListener(e -> consoleArea.setText(""));
        toolbar.add(clearBtn);

        JButton copyBtn = new JButton("📋 Copy Logs");
        copyBtn.addActionListener(e -> {
            consoleArea.selectAll();
            consoleArea.copy();
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            JOptionPane.showMessageDialog(this, "Logs copied to clipboard!", "Information", JOptionPane.INFORMATION_MESSAGE);
        });
        toolbar.add(copyBtn);

        add(toolbar, BorderLayout.NORTH);

        // Console Area
        JScrollPane scrollPane = ThemeManager.createStyledScrollPane(consoleArea, "System & Pipeline Execution Logs");
        add(scrollPane, BorderLayout.CENTER);
    }

    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            if (consoleArea != null) {
                consoleArea.append(message + "\n");
                consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            }
        });
    }

    public void clear() {
        SwingUtilities.invokeLater(() -> {
            if (consoleArea != null) {
                consoleArea.setText("");
            }
        });
    }
}
