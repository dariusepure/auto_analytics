package com.dariusepure.releasehub.theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class ThemeManager {
    public static final Color DARK_BG = new Color(30, 31, 34);        // #1E1F22
    public static final Color CARD_BG = new Color(43, 45, 48);        // #2B2D30
    public static final Color INPUT_BG = new Color(24, 25, 27);       // #18191B
    public static final Color LOG_BG = new Color(18, 19, 21);         // #121315
    public static final Color BORDER_COLOR = new Color(65, 69, 74);    // #41454A
    public static final Color TEXT_PRIMARY = new Color(223, 225, 229); // #DFE1E5
    public static final Color TEXT_MUTED = new Color(160, 165, 175);   // #A0A5AF

    // Vibrant Accent Colors for a Colorful UI
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);
    public static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    public static final Color ACCENT_AMBER = new Color(245, 158, 11);
    public static final Color ACCENT_CYAN = new Color(6, 182, 212);
    public static final Color ACCENT_PINK = new Color(236, 72, 153);

    public static void setupFlatLaf() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }
    }

    public static Border createCustomTitledBorder(String title) {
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

    public static JTextField createStyledTextField() {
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

    public static JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(LOG_BG);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(TEXT_PRIMARY);
        return area;
    }

    public static JScrollPane createStyledScrollPane(JComponent content, String title) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBackground(DARK_BG);
        scrollPane.getViewport().setBackground(LOG_BG);
        scrollPane.setBorder(createCustomTitledBorder(title));
        return scrollPane;
    }

    public static JButton createColorfulButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
