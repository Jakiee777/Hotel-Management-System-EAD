package hotelreservation.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class UITheme {

    public static final Color PRIMARY = new Color(30, 58, 95);
    public static final Color PRIMARY_LIGHT = new Color(52, 96, 150);
    public static final Color ACCENT = new Color(0, 150, 136);
    public static final Color BACKGROUND = new Color(244, 246, 249);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color TEXT_DARK = new Color(33, 37, 41);
    public static final Color TEXT_MUTED = new Color(108, 117, 125);
    public static final Color SUCCESS = new Color(40, 167, 69);
    public static final Color WARNING = new Color(255, 152, 0);
    public static final Color DANGER = new Color(220, 53, 69);
    public static final Color BORDER = new Color(222, 226, 230);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_LABEL_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_METRIC_VALUE = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {
    }

    public static JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    public static JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, accentColor),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(FONT_LABEL_BOLD);
        titleLabel.setForeground(TEXT_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(FONT_METRIC_VALUE);
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setName("valueLabel");

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_LABEL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL_BOLD);
        label.setForeground(TEXT_DARK);
        return label;
    }
}
