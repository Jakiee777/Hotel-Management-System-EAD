package hotelreservation.ui;

import hotelreservation.db.DBConnectionManager;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.swing.JRViewer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ReportsPanel extends JPanel {

private static final String REPORT_RESOURCE_PATH = "/hotelreservation/reports/GuestBookingSummaryReport.jrxml";

    private JasperReport compiledReport;

    public ReportsPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Reports");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Generate the Guest Booking Summary Report from live database data");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JComponent buildBody() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                new EmptyBorder(24, 24, 24, 24)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(420, 260));

        JLabel reportName = new JLabel("Guest Booking Summary Report");
        reportName.setFont(UITheme.FONT_LABEL_BOLD);
        reportName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel reportDesc = new JLabel("<html>Every reservation joined with its guest and room details, "
                + "sorted by check-in date.</html>");
        reportDesc.setFont(UITheme.FONT_LABEL);
        reportDesc.setForeground(UITheme.TEXT_MUTED);
        reportDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        reportDesc.setMaximumSize(new Dimension(370, 60));

        JButton previewButton = UITheme.createButton("Preview Report", UITheme.PRIMARY);
        JButton exportButton = UITheme.createButton("Export to PDF", UITheme.ACCENT);

        previewButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exportButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exportButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        previewButton.addActionListener(e -> previewReport());
        exportButton.addActionListener(e -> exportReportToPdf());

        card.add(reportName);
        card.add(Box.createVerticalStrut(8));
        card.add(reportDesc);
        card.add(Box.createVerticalStrut(20));
        card.add(previewButton);
        card.add(Box.createVerticalStrut(10));
        card.add(exportButton);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private JasperReport getCompiledReport() throws JRException, IOException {
        if (compiledReport == null) {
            try (InputStream in = getClass().getResourceAsStream(REPORT_RESOURCE_PATH)) {
                if (in == null) {
                    throw new IOException("Report template not found on classpath: " + REPORT_RESOURCE_PATH);
                }
                compiledReport = JasperCompileManager.compileReport(in);
            }
        }
        return compiledReport;
    }

    private JasperPrint fillReport() throws JRException, IOException, SQLException {
        Connection connection = DBConnectionManager.getInstance().getConnection();
        Map<String, Object> parameters = new HashMap<>();
        return JasperFillManager.fillReport(getCompiledReport(), parameters, connection);
    }

    private void previewReport() {
        try {
            JasperPrint jasperPrint = fillReport();
            JRViewer viewer = new JRViewer(jasperPrint);

            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog dialog = new JDialog(owner, "Guest Booking Summary Report - Preview");
            dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setSize(1000, 750);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().add(viewer);
            dialog.setVisible(true);
        } catch (JRException | IOException | SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to generate the report:\n" + ex.getMessage(),
                    "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportReportToPdf() {
        try {
            JasperPrint jasperPrint = fillReport();

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("GuestBookingSummaryReport.pdf"));
            int choice = chooser.showSaveDialog(this);
            if (choice != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File destination = chooser.getSelectedFile();
            if (!destination.getName().toLowerCase().endsWith(".pdf")) {
                destination = new File(destination.getParentFile(), destination.getName() + ".pdf");
            }
            JasperExportManager.exportReportToPdfFile(jasperPrint, destination.getAbsolutePath());

            int openNow = JOptionPane.showConfirmDialog(this,
                    "Report exported to:\n" + destination.getAbsolutePath() + "\n\nOpen it now?",
                    "Export Complete", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(destination);
            }
        } catch (JRException | IOException | SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export the report:\n" + ex.getMessage(),
                    "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
