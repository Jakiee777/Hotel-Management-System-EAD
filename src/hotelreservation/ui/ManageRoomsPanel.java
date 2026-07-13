package hotelreservation.ui;

import hotelreservation.dao.RoomDAO;
import hotelreservation.dao.impl.RoomDAOImpl;
import hotelreservation.model.Room;
import hotelreservation.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ManageRoomsPanel extends JPanel {

    private final RoomDAO roomDAO = new RoomDAOImpl();

    private JTextField roomNumberField;
    private JComboBox<String> roomTypeCombo;
    private JTextField priceField;
    private JComboBox<String> statusCombo;

    private JTable roomTable;
    private DefaultTableModel tableModel;

    public ManageRoomsPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadRooms();
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("Manage Rooms");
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

        roomNumberField = new JTextField();
        UITheme.styleTextField(roomNumberField);

        roomTypeCombo = new JComboBox<>(new String[]{"Single", "Double", "Suite", "Deluxe", "Family"});
        roomTypeCombo.setFont(UITheme.FONT_LABEL);

        priceField = new JTextField();
        UITheme.styleTextField(priceField);

        statusCombo = new JComboBox<>(new String[]{"Available", "Booked", "Maintenance"});
        statusCombo.setFont(UITheme.FONT_LABEL);

        form.add(UITheme.createFormLabel("Room Number"));
        form.add(Box.createVerticalStrut(4));
        form.add(roomNumberField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Room Type"));
        form.add(Box.createVerticalStrut(4));
        form.add(roomTypeCombo);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Price Per Night ($)"));
        form.add(Box.createVerticalStrut(4));
        form.add(priceField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Status"));
        form.add(Box.createVerticalStrut(4));
        form.add(statusCombo);
        form.add(Box.createVerticalStrut(20));

        JButton addButton = UITheme.createButton("Add Room", UITheme.PRIMARY);
        JButton updateButton = UITheme.createButton("Update Room", UITheme.ACCENT);
        JButton deleteButton = UITheme.createButton("Delete Room", UITheme.DANGER);
        JButton clearButton = UITheme.createButton("Clear Form", UITheme.TEXT_MUTED);

        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        addButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        updateButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        deleteButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        clearButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());
        clearButton.addActionListener(e -> clearForm());

        form.add(addButton);
        form.add(Box.createVerticalStrut(8));
        form.add(updateButton);
        form.add(Box.createVerticalStrut(8));
        form.add(deleteButton);
        form.add(Box.createVerticalStrut(8));
        form.add(clearButton);

        roomNumberField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        priceField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        roomTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        statusCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        return form;
    }

    private JComponent buildTablePanel() {
        String[] columns = {"Room Number", "Room Type", "Price/Night", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(tableModel);
        roomTable.setFont(UITheme.FONT_LABEL);
        roomTable.setRowHeight(28);
        roomTable.getTableHeader().setFont(UITheme.FONT_LABEL_BOLD);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        return scrollPane;
    }

    private void populateFormFromSelection() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        roomNumberField.setText(tableModel.getValueAt(row, 0).toString());
        roomTypeCombo.setSelectedItem(tableModel.getValueAt(row, 1).toString());
        String priceText = tableModel.getValueAt(row, 2).toString().replace("$", "");
        priceField.setText(priceText);
        statusCombo.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        roomNumberField.setEnabled(false);
    }

    private void loadRooms() {
        tableModel.setRowCount(0);
        try {
            List<Room> rooms = roomDAO.getAllRooms();
            for (Room room : rooms) {
                tableModel.addRow(new Object[]{
                        room.getRoomNumber(),
                        room.getRoomType(),
                        "$" + room.getPricePerNight(),
                        room.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load rooms:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRoom() {
        try {
            Room room = buildRoomFromForm();
            roomDAO.addRoom(room);
            JOptionPane.showMessageDialog(this, "Room " + room.getRoomNumber() + " added successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadRooms();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to add room:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRoom() {
        if (ValidationUtils.isEmpty(roomNumberField.getText())) {
            JOptionPane.showMessageDialog(this, "Select a room from the table first.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Room room = buildRoomFromForm();
            roomDAO.updateRoom(room);
            JOptionPane.showMessageDialog(this, "Room " + room.getRoomNumber() + " updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadRooms();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to update room:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a room from the table first.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String roomNumber = tableModel.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete room " + roomNumber + "? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            roomDAO.deleteRoom(roomNumber);
            JOptionPane.showMessageDialog(this, "Room " + roomNumber + " deleted.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadRooms();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to delete room:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Room buildRoomFromForm() {
        String roomNumber = roomNumberField.getText().trim();
        String roomType = (String) roomTypeCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();
        String priceText = priceField.getText().trim();

        if (ValidationUtils.isEmpty(roomNumber)) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }
        BigDecimal price;
        try {
            price = ValidationUtils.parsePrice(priceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a valid non-negative number.");
        }
        return new Room(roomNumber, roomType, price, status);
    }

    private void clearForm() {
        roomNumberField.setText("");
        roomNumberField.setEnabled(true);
        priceField.setText("");
        roomTypeCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        roomTable.clearSelection();
    }
}
