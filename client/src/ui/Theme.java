package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Theme {

    public static final Color BG_DARK      = new Color(0x1A1D27);
    public static final Color BG_CARD      = new Color(0x242838);
    public static final Color BG_INPUT     = new Color(0x2E3348);
    public static final Color ACCENT       = new Color(0xF5A623);
    public static final Color SUCCESS      = new Color(0x27AE60);
    public static final Color DANGER       = new Color(0xE74C3C);
    public static final Color TEXT_PRIMARY = new Color(0xECEFF4);
    public static final Color TEXT_MUTED   = new Color(0x8892A4);
    public static final Color BORDER       = new Color(0x3A4058);
    public static final Color ACCEPTED_BG  = new Color(0x1A2D1F);
    public static final Color CANCELLED_BG = new Color(0x2D1A1A);

    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_MONO    = new Font("Monospaced", Font.PLAIN, 12);
    public static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_LABEL   = new Font("SansSerif", Font.BOLD,  11);

    public static void apply() {
        UIManager.put("Panel.background",BG_DARK);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT);
        UIManager.put("TextField.border", inputBorder());
        UIManager.put("TextArea.background", BG_INPUT);
        UIManager.put("TextArea.foreground",TEXT_PRIMARY);
        UIManager.put("Table.background",BG_CARD);
        UIManager.put("Table.foreground",TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", BG_DARK);
        UIManager.put("TableHeader.background", BG_DARK);
        UIManager.put("TableHeader.foreground", ACCENT);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", BG_INPUT);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
    }


    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)  // inner padding
        );
    }

    public static Border cardBorder(String title) {
        TitledBorder tb = new TitledBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                title, TitledBorder.LEFT, TitledBorder.TOP,
                FONT_LABEL, ACCENT
        );
        return BorderFactory.createCompoundBorder(
                tb,
                BorderFactory.createEmptyBorder(6, 8, 8, 8)
        );
    }


    public static JButton accentButton(String text) {
        return makeButton(text, ACCENT, BG_DARK);
    }

    public static JButton successButton(String text) {
        return makeButton(text, SUCCESS, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return makeButton(text, DANGER, Color.WHITE);
    }

    public static JButton ghostButton(String text) {
        return makeButton(text, BG_INPUT, TEXT_MUTED);
    }

    private static JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_LABEL);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }


    /** Text field with placeholder hint text */
    public static JTextField styledField(String placeholder) {
        // Anonymous subclass — overrides paintComponent to draw placeholder
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Only draw placeholder when empty and not focused
                if (getText().isEmpty() && !isFocusOwner()) {
                    g.setColor(TEXT_MUTED);
                    g.setFont(FONT_SMALL);
                    Insets ins = getInsets();
                    g.drawString(placeholder, ins.left, getHeight() / 2 + 4);
                }
            }
        };
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setFont(FONT_BODY);
        field.setBorder(inputBorder());
        return field;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static JPanel headerPanel(String role, String name) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),  // bottom line only
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        JLabel logo = new JLabel("🚕 MiniUber");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setForeground(ACCENT);

        JLabel badge = new JLabel("  " + role.toUpperCase() + "  ");
        badge.setFont(FONT_LABEL);
        badge.setForeground(BG_DARK);
        badge.setBackground(ACCENT);
        badge.setOpaque(true);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(FONT_BODY);
        nameLabel.setForeground(TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(BG_DARK);
        right.add(badge);
        right.add(nameLabel);

        panel.add(logo,  BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }
}