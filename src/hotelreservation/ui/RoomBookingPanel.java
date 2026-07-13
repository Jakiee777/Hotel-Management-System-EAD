package hotelreservation.ui;

import hotelreservation.dao.GuestDAO;
import hotelreservation.dao.ReservationDAO;
import hotelreservation.dao.RoomDAO;
import hotelreservation.dao.impl.GuestDAOImpl;
import hotelreservation.dao.impl.ReservationDAOImpl;
import hotelreservation.dao.impl.RoomDAOImpl;
import hotelreservation.exception.InvalidBookingException;
import hotelreservation.model.Guest;
import hotelreservation.model.Reservation;
import hotelreservation.model.Room;
import hotelreservation.util.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class RoomBookingPanel extends JPanel {

    private final GuestDAO guestDAO = new GuestDAOImpl();
    private final RoomDAO roomDAO = new RoomDAOImpl();
    private final ReservationDAO reservationDAO = new ReservationDAOImpl();

    private JComboBox<Guest> guestCombo;
    private JComboBox<Room> roomCombo;
    private JTextField checkInField;
    private JTextField checkOutField;
    private JLabel totalLabel;
    private JTable reservationTable;
    private DefaultTableModel tableModel;

    private final DashboardPanel dashboardPanel;

    public RoomBookingPanel(DashboardPanel dashboardPanel) {
        this.dashboardPanel = dashboardPanel;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        refreshDropdowns();
        loadReservations();
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("Room Booking");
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
        form.setPreferredSize(new Dimension(300, 0));

        guestCombo = new JComboBox<>();
        guestCombo.setFont(UITheme.FONT_LABEL);

        roomCombo = new JComboBox<>();
        roomCombo.setFont(UITheme.FONT_LABEL);

        checkInField = new JTextField();
        checkInField.setToolTipText("Format: yyyy-MM-dd");
        UITheme.styleTextField(checkInField);

        checkOutField = new JTextField();
        checkOutField.setToolTipText("Format: yyyy-MM-dd");
        UITheme.styleTextField(checkOutField);

        totalLabel = new JLabel("$0.00");
        totalLabel.setFont(UITheme.FONT_METRIC_VALUE);
        totalLabel.setForeground(UITheme.ACCENT);

        form.add(UITheme.createFormLabel("Select Guest"));
        form.add(Box.createVerticalStrut(4));
        form.add(guestCombo);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Select Available Room"));
        form.add(Box.createVerticalStrut(4));
        form.add(roomCombo);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Check-in Date (yyyy-MM-dd)"));
        form.add(Box.createVerticalStrut(4));
        form.add(checkInField);
        form.add(Box.createVerticalStrut(14));

        form.add(UITheme.createFormLabel("Check-out Date (yyyy-MM-dd)"));
        form.add(Box.createVerticalStrut(4));
        form.add(checkOutField);
        form.add(Box.createVerticalStrut(18));

        form.add(UITheme.createFormLabel("Estimated Total"));
        form.add(Box.createVerticalStrut(4));
        form.add(totalLabel);
        form.add(Box.createVerticalStrut(18));

        JButton calculateButton = UITheme.createButton("Calculate Total", UITheme.PRIMARY_LIGHT);
        JButton bookButton = UITheme.createButton("Book Now", UITheme.SUCCESS);
        JButton refreshButton = UITheme.createButton("Refresh Lists", UITheme.TEXT_MUTED);

        calculateButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        refreshButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        calculateButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        bookButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        refreshButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        calculateButton.addActionListener(e -> calculateTotal());
        bookButton.addActionListener(e -> submitBooking());
        refreshButton.addActionListener(e -> {
            refreshDropdowns();
            loadReservations();
        });

        form.add(calculateButton);
        form.add(Box.createVerticalStrut(8));
        form.add(bookButton);
        form.add(Box.createVerticalStrut(8));
        form.add(refreshButton);

        guestCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        roomCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        checkInField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        checkOutField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        return form;
    }

    private JComponent buildTablePanel() {
        String[] columns = {"Res. ID", "Guest", "Room", "Room Type", "Check-in", "Check-out", "Total", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationTable = new JTable(tableModel);
        reservationTable.setFont(UITheme.FONT_LABEL);
        reservationTable.setRowHeight(28);
        reservationTable.getTableHeader().setFont(UITheme.FONT_LABEL_BOLD);

        JScrollPane scrollPane = new JScrollPane(reservationTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        return scrollPane;
    }

    public void refreshDropdowns() {
        try {
            guestCombo.removeAllItems();
            List<Guest> guests = guestDAO.getAllGuests();
            for (Guest guest : guests) {
                guestCombo.addItem(guest);
            }

            roomCombo.removeAllItems();
            List<Room> rooms = roomDAO.getAvailableRooms();
            for (Room room : rooms) {
                roomCombo.addItem(room);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load guests/rooms:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReservations() {
        tableModel.setRowCount(0);
        try {
            List<Reservation> reservations = reservationDAO.getAllReservations();
            for (Reservation r : reservations) {
                tableModel.addRow(new Object[]{
                        r.getReservationId(),
                        r.getGuestName(),
                        r.getRoomNumber(),
                        r.getRoomType(),
                        r.getCheckInDate(),
                        r.getCheckOutDate(),
                        "$" + r.getTotalAmount(),
                        r.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load reservations:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal calculateTotal() {
        try {
            Room selectedRoom = (Room) roomCombo.getSelectedItem();
            if (selectedRoom == null) {
                throw new InvalidBookingException("No available room selected.");
            }
            ValidationUtils.validateBookingDates(checkInField.getText(), checkOutField.getText());
            LocalDate checkIn = ValidationUtils.parseDate(checkInField.getText());
            LocalDate checkOut = ValidationUtils.parseDate(checkOutField.getText());
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            BigDecimal total = selectedRoom.getPricePerNight().multiply(BigDecimal.valueOf(nights))
                    .setScale(2, RoundingMode.HALF_UP);
            totalLabel.setText("$" + total);
            return total;
        } catch (InvalidBookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Booking", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void submitBooking() {
        try {
            Guest selectedGuest = (Guest) guestCombo.getSelectedItem();
            Room selectedRoom = (Room) roomCombo.getSelectedItem();

            if (selectedGuest == null) {
                throw new InvalidBookingException("Please select a guest before booking.");
            }
            if (selectedRoom == null) {
                throw new InvalidBookingException("Please select an available room before booking.");
            }

            ValidationUtils.validateBookingDates(checkInField.getText(), checkOutField.getText());

            LocalDate checkIn = ValidationUtils.parseDate(checkInField.getText());
            LocalDate checkOut = ValidationUtils.parseDate(checkOutField.getText());
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            BigDecimal total = selectedRoom.getPricePerNight().multiply(BigDecimal.valueOf(nights))
                    .setScale(2, RoundingMode.HALF_UP);

            Reservation reservation = new Reservation();
            reservation.setGuestId(selectedGuest.getGuestId());
            reservation.setRoomNumber(selectedRoom.getRoomNumber());
            reservation.setCheckInDate(checkIn);
            reservation.setCheckOutDate(checkOut);
            reservation.setTotalAmount(total);
            reservation.setStatus("Active");

            reservationDAO.createBooking(reservation);

            JOptionPane.showMessageDialog(this,
                    "Booking confirmed for " + selectedGuest.getFullName() + "\n"
                            + "Room " + selectedRoom.getRoomNumber() + " | Total: $" + total,
                    "Booking Successful", JOptionPane.INFORMATION_MESSAGE);

            clearForm();
            refreshDropdowns();
            loadReservations();
            if (dashboardPanel != null) {
                dashboardPanel.refreshMetrics();
            }
        } catch (InvalidBookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Booking", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Booking transaction failed:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        checkInField.setText("");
        checkOutField.setText("");
        totalLabel.setText("$0.00");
    }
}
