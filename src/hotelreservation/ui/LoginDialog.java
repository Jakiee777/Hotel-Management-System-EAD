package hotelreservation.ui;

import hotelreservation.dao.StaffDAO;
import hotelreservation.dao.impl.StaffDAOImpl;
import hotelreservation.model.Staff;
import hotelreservation.util.PasswordUtils;
import hotelreservation.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

public class LoginDialog extends JDialog {

    private final StaffDAO staffDAO = new StaffDAOImpl();

    private JTextField usernameField;
    private JPasswordField passwordField;

    private boolean authenticated = false;
    private Staff loggedInStaff;

    public LoginDialog(Frame owner) {
        super(owner, "Hotel Reservation System - Login", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.CARD_BACKGROUND);
        content.setBorder(new EmptyBorder(32, 36, 32, 36));

        JLabel title = new JLabel("Hotel Reservation System");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Staff Sign-In");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new JTextField(20);
        UITheme.styleTextField(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField(20);
        passwordField.setFont(UITheme.FONT_LABEL);
        passwordField.setBorder(usernameField.getBorder());
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    attemptLogin();
                }
            }
        });

        JButton loginButton = UITheme.createButton("Sign In", UITheme.PRIMARY);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.addActionListener(e -> attemptLogin());

        JButton exitButton = UITheme.createButton("Exit", UITheme.TEXT_MUTED);
        exitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exitButton.addActionListener(e -> {
            authenticated = false;
            dispose();
        });

        JLabel hint = new JLabel("Default: admin / admin123");
        hint.setFont(UITheme.FONT_LABEL);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(24));

        content.add(UITheme.createFormLabel("Username"));
        content.add(Box.createVerticalStrut(4));
        content.add(usernameField);
        content.add(Box.createVerticalStrut(14));

        content.add(UITheme.createFormLabel("Password"));
        content.add(Box.createVerticalStrut(4));
        content.add(passwordField);
        content.add(Box.createVerticalStrut(22));

        content.add(loginButton);
        content.add(Box.createVerticalStrut(8));
        content.add(exitButton);
        content.add(Box.createVerticalStrut(16));
        content.add(hint);

        content.setPreferredSize(new Dimension(320, content.getPreferredSize().height));

        getContentPane().setBackground(UITheme.CARD_BACKGROUND);
        setContentPane(content);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (ValidationUtils.isEmpty(username) || ValidationUtils.isEmpty(password)) {
            JOptionPane.showMessageDialog(this, "Enter both a username and password.",
                    "Login Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Staff staff = staffDAO.findByUsername(username);
            if (staff == null || !PasswordUtils.matches(password, staff.getPasswordHash())) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                return;
            }
            authenticated = true;
            loggedInStaff = staff;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not reach the database:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public Staff getLoggedInStaff() {
        return loggedInStaff;
    }
}
