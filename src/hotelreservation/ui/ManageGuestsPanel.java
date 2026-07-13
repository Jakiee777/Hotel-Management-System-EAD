package hotelreservation.ui;

import hotelreservation.dao.GuestDAO;
import hotelreservation.dao.impl.GuestDAOImpl;
import hotelreservation.model.Guest;
import hotelreservation.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ManageGuestsPanel extends JPanel {

    private final GuestDAO guestDAO = new GuestDAOImpl();

    private JTextField guestIdField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;

    private JTable guestTable;
    private DefaultTableModel tableModel;

    public ManageGuestsPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadGuests();
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("Manage Guests");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        return title;
    }

    private JComponent buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.CARD_BACKGROUND);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(20, 20, 20, 20)));
        form.setPreferredSize(new Dimension(280, 0));

        guestIdField = new JTextField();
        guestIdField.setEditable(false);
        UITheme.styleTextField(guestIdField);

        firstNameField = new JTextField();
        UITheme.styleTextField(firstNameField);

        lastNameField = new JTextField();
        UITheme.styleTextField(lastNameField);

        emailField = new JTextField();
        UITheme.styleTextField(emailField);

        phoneField = new JTextField();
        UITheme.styleTextField(phoneField);

        form.add(UITheme.createFormLabel("Guest ID (auto)"));
        form.add(Box.createVerticalStrut(4));
        form.add(guestIdField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("First Name"));
        form.add(Box.createVerticalStrut(4));
        form.add(firstNameField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Last Name"));
        form.add(Box.createVerticalStrut(4));
        form.add(lastNameField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Email"));
        form.add(Box.createVerticalStrut(4));
        form.add(emailField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Phone"));
        form.add(Box.createVerticalStrut(4));
        form.add(phoneField);
        form.add(Box.createVerticalStrut(20));

        JButton saveButton = UITheme.createButton("Add / Update Guest", UITheme.PRIMARY);
        JButton deleteButton = UITheme.createButton("Delete Guest", UITheme.DANGER);
        JButton clearButton = UITheme.createButton("Clear Form", UITheme.TEXT_MUTED);

        saveButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        saveButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        deleteButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        clearButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        saveButton.addActionListener(e -> saveGuest());
        deleteButton.addActionListener(e -> deleteGuest());
        clearButton.addActionListener(e -> clearForm());

        form.add(saveButton);
        form.add(Box.createVerticalStrut(8));
        form.add(deleteButton);
        form.add(Box.createVerticalStrut(8));
        form.add(clearButton);

        guestIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        firstNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        lastNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        phoneField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        return form;
    }

    private JComponent buildTablePanel() {
        String[] columns = {"Guest ID", "First Name", "Last Name", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        guestTable = new JTable(tableModel);
        guestTable.setFont(UITheme.FONT_LABEL);
        guestTable.setRowHeight(28);
        guestTable.getTableHeader().setFont(UITheme.FONT_LABEL_BOLD);
        guestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        guestTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(guestTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        return scrollPane;
    }

    private void populateFormFromSelection() {
        int row = guestTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        guestIdField.setText(tableModel.getValueAt(row, 0).toString());
        firstNameField.setText(tableModel.getValueAt(row, 1).toString());
        lastNameField.setText(tableModel.getValueAt(row, 2).toString());
        emailField.setText(tableModel.getValueAt(row, 3).toString());
        phoneField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void loadGuests() {
        tableModel.setRowCount(0);
        try {
            List<Guest> guests = guestDAO.getAllGuests();
            for (Guest guest : guests) {
                tableModel.addRow(new Object[]{
                        guest.getGuestId(),
                        guest.getFirstName(),
                        guest.getLastName(),
                        guest.getEmail(),
                        guest.getPhone()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load guests:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveGuest() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (ValidationUtils.isEmpty(firstName) || ValidationUtils.isEmpty(lastName)
                || ValidationUtils.isEmpty(email) || ValidationUtils.isEmpty(phone)) {
            JOptionPane.showMessageDialog(this, "All guest fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Enter a valid phone number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String idText = guestIdField.getText().trim();
            if (ValidationUtils.isEmpty(idText)) {
                Guest guest = new Guest(firstName, lastName, email, phone);
                guestDAO.addGuest(guest);
                JOptionPane.showMessageDialog(this, "Guest added successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Guest guest = new Guest(Integer.parseInt(idText), firstName, lastName, email, phone);
                guestDAO.updateGuest(guest);
                JOptionPane.showMessageDialog(this, "Guest updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            clearForm();
            loadGuests();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database operation failed:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteGuest() {
        int row = guestTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a guest from the table first.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int guestId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this guest? Any related reservations will also be removed.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            guestDAO.deleteGuest(guestId);
            JOptionPane.showMessageDialog(this, "Guest deleted.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadGuests();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to delete guest:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        guestIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        guestTable.clearSelection();
    }
}
