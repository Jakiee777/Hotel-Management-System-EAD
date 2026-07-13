package hotelreservation.ui;

import hotelreservation.model.Staff;

import javax.swing.*;
import java.awt.*;

public class HotelReservationApp extends JFrame {

    public HotelReservationApp(Staff loggedInStaff) {
        setTitle("Hotel Reservation System - Signed in as " + loggedInStaff.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        DashboardPanel dashboardPanel = new DashboardPanel();
        ManageRoomsPanel manageRoomsPanel = new ManageRoomsPanel();
        ManageGuestsPanel manageGuestsPanel = new ManageGuestsPanel();
        RoomBookingPanel roomBookingPanel = new RoomBookingPanel(dashboardPanel);
        ReportsPanel reportsPanel = new ReportsPanel();

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(UITheme.FONT_LABEL_BOLD);
        tabbedPane.addTab("  Dashboard  ", dashboardPanel);
        tabbedPane.addTab("  Manage Rooms  ", manageRoomsPanel);
        tabbedPane.addTab("  Manage Guests  ", manageGuestsPanel);
        tabbedPane.addTab("  Room Booking  ", roomBookingPanel);
        tabbedPane.addTab("  Reports  ", reportsPanel);

        tabbedPane.addChangeListener(e -> {
            int selected = tabbedPane.getSelectedIndex();
            if (selected == 0) {
                dashboardPanel.refreshMetrics();
            } else if (selected == 3) {
                roomBookingPanel.refreshDropdowns();
            }
        });

        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Fall back silently to the default cross-platform Look and Feel.
        }
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);

            if (!loginDialog.isAuthenticated()) {
                System.exit(0);
                return;
            }

            HotelReservationApp app = new HotelReservationApp(loginDialog.getLoggedInStaff());
            app.setVisible(true);
        });
    }
}
