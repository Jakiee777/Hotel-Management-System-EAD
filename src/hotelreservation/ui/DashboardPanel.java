package hotelreservation.ui;

import hotelreservation.dao.GuestDAO;
import hotelreservation.dao.ReservationDAO;
import hotelreservation.dao.RoomDAO;
import hotelreservation.dao.impl.GuestDAOImpl;
import hotelreservation.dao.impl.ReservationDAOImpl;
import hotelreservation.dao.impl.RoomDAOImpl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class DashboardPanel extends JPanel {

    private final RoomDAO roomDAO = new RoomDAOImpl();
    private final GuestDAO guestDAO = new GuestDAOImpl();
    private final ReservationDAO reservationDAO = new ReservationDAOImpl();

    private JLabel totalRoomsValue;
    private JLabel availableRoomsValue;
    private JLabel activeBookingsValue;
    private JLabel totalGuestsValue;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildMetricsPanel(), BorderLayout.CENTER);
        refreshMetrics();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel subtitle = new JLabel("Live snapshot of hotel occupancy and bookings");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        JButton refreshButton = UITheme.createButton("Refresh", UITheme.PRIMARY);
        refreshButton.addActionListener(e -> refreshMetrics());

        header.add(textPanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        return header;
    }

    private JComponent buildMetricsPanel() {
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 18, 0));
        metricsPanel.setOpaque(false);

        JPanel totalRoomsCard = UITheme.createMetricCard("Total Rooms", "0", UITheme.PRIMARY);
        JPanel availableRoomsCard = UITheme.createMetricCard("Available Rooms", "0", UITheme.SUCCESS);
        JPanel activeBookingsCard = UITheme.createMetricCard("Active Bookings", "0", UITheme.ACCENT);
        JPanel totalGuestsCard = UITheme.createMetricCard("Registered Guests", "0", UITheme.WARNING);

        totalRoomsValue = findValueLabel(totalRoomsCard);
        availableRoomsValue = findValueLabel(availableRoomsCard);
        activeBookingsValue = findValueLabel(activeBookingsCard);
        totalGuestsValue = findValueLabel(totalGuestsCard);

        metricsPanel.add(totalRoomsCard);
        metricsPanel.add(availableRoomsCard);
        metricsPanel.add(activeBookingsCard);
        metricsPanel.add(totalGuestsCard);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(metricsPanel, BorderLayout.NORTH);
        return wrapper;
    }

    private JLabel findValueLabel(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JLabel && "valueLabel".equals(c.getName())) {
                return (JLabel) c;
            }
        }
        return null;
    }

    public void refreshMetrics() {
        try {
            int totalRooms = roomDAO.countTotalRooms();
            int availableRooms = roomDAO.countAvailableRooms();
            int activeBookings = reservationDAO.countActiveReservations();
            int totalGuests = guestDAO.getAllGuests().size();

            totalRoomsValue.setText(String.valueOf(totalRooms));
            availableRoomsValue.setText(String.valueOf(availableRooms));
            activeBookingsValue.setText(String.valueOf(activeBookings));
            totalGuestsValue.setText(String.valueOf(totalGuests));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load dashboard metrics:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
