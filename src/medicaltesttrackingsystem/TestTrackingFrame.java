package medicaltesttrackingsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestTrackingFrame extends JFrame {

    private JTextField txtRefSearch;
    private JButton btnSearch, btnBackToDashboard;
    private JTable tblResults;
    private DefaultTableModel tableModel;

    private final Color NAVY = Color.decode("#173B57");
    private final Color TEAL = Color.decode("#159A9C");
    private final Color BACKGROUND = Color.decode("#F3F7FA");
    private final Color TEXT = Color.decode("#263746");

    public TestTrackingFrame() {
        setTitle("Patient Test Tracking");
        setSize(850, 600);
        setLayout(null);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);

        JLabel title = new JLabel("PATIENT TEST TRACKING", SwingConstants.CENTER);
        title.setBounds(100, 35, 650, 45);
        title.setFont(new Font("Times New Roman", Font.BOLD, 28));
        title.setForeground(NAVY); add(title);

        JLabel subtitle = new JLabel("ENTER YOUR TEST REFERENCE NUMBER TO CHECK PROGRESS", SwingConstants.CENTER);
        subtitle.setBounds(70, 95, 710, 30);
        subtitle.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        subtitle.setForeground(TEXT); add(subtitle);

        JLabel searchLabel = new JLabel("Reference Number:");
        searchLabel.setBounds(115, 165, 160, 35);
        searchLabel.setFont(new Font("Times New Roman", Font.BOLD, 17));
        searchLabel.setForeground(TEXT); add(searchLabel);

        txtRefSearch = new JTextField();
        txtRefSearch.setBounds(280, 165, 300, 35);
        txtRefSearch.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        add(txtRefSearch);

        btnSearch = new JButton("SEARCH");
        btnSearch.setBounds(600, 165, 120, 35);
        styleButton(btnSearch, TEAL); add(btnSearch);

        String[] columns = {"Reference No.", "Patient", "Test Type", "Test Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblResults = new JTable(tableModel);
        tblResults.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tblResults.setRowHeight(30);
        tblResults.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD, 14));
        tblResults.getTableHeader().setBackground(NAVY);
        tblResults.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(tblResults);
        scrollPane.setBounds(55, 250, 740, 100); add(scrollPane);

        JLabel statusInfo = new JLabel("Statuses: Submitted  |  Processing  |  Ready  |  Collected", SwingConstants.CENTER);
        statusInfo.setBounds(80, 390, 680, 30);
        statusInfo.setFont(new Font("Times New Roman", Font.ITALIC, 15));
        statusInfo.setForeground(TEXT); add(statusInfo);

        btnBackToDashboard = new JButton("BACK TO HOME");
        btnBackToDashboard.setBounds(340, 465, 170, 40);
        styleButton(btnBackToDashboard, NAVY); add(btnBackToDashboard);

        btnSearch.addActionListener(e -> searchTest());
        txtRefSearch.addActionListener(e -> searchTest());
        btnBackToDashboard.addActionListener(e -> {
            new MedicalLogin().setVisible(true);
            dispose();
        });
    }

    private void styleButton(JButton button, Color background) {
        button.setFont(new Font("Times New Roman", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setFocusPainted(false);
    }

    private void searchTest() {
        String reference = txtRefSearch.getText().trim();
        if (reference.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your test reference number.");
            return;
        }
        tableModel.setRowCount(0);
        String sql = "SELECT mt.reference_no, p.surname, p.other_name, mt.test_name, mt.test_date, mt.status "
                + "FROM medical_tests mt INNER JOIN patients p ON mt.patient_id = p.patient_id "
                + "WHERE mt.reference_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String patientName = rs.getString("surname") + " " + rs.getString("other_name");
                    tableModel.addRow(new Object[]{
                        rs.getString("reference_no"), patientName,
                        rs.getString("test_name"), rs.getDate("test_date"),
                        rs.getString("status")
                    });
                } else {
                    JOptionPane.showMessageDialog(this,
                            "No test record was found. Check your reference number.");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not retrieve the test record.\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TestTrackingFrame().setVisible(true));
    }
}
