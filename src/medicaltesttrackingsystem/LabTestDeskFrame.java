package medicaltesttrackingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.UUID;

public class LabTestDeskFrame extends JFrame implements ActionListener {

    private JTextField tfPatientId, tfTestName, tfDate, tfRefNo, tfSearch;
    private JComboBox<String> cbStatus;
    private JTextArea taTests;
    private JButton btnRegister, btnUpdateStatus, btnSearch, btnBack;
    private String currentUser;
    private String currentUserRole;

    private final Color NAVY = Color.decode("#173B57");
    private final Color TEAL = Color.decode("#159A9C");
    private final Color BACKGROUND = Color.decode("#F3F7FA");
    private final Color TEXT = Color.decode("#263746");

    public LabTestDeskFrame(String currentUser) { this(currentUser, "Laboratory Staff"); }

    public LabTestDeskFrame(String currentUser, String currentUserRole) {
        this.currentUser = currentUser;
        this.currentUserRole = currentUserRole;
        setTitle("Medical Test Management");
        setSize(760, 740);
        setLayout(null);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);

        JLabel title = new JLabel("MEDICAL TEST MANAGEMENT", SwingConstants.CENTER);
        title.setBounds(80, 20, 600, 40);
        title.setFont(new Font("Times New Roman", Font.BOLD, 27));
        title.setForeground(NAVY);
        add(title);
        JLabel subtitle = new JLabel("REGISTER AND MANAGE LABORATORY TESTS");
        subtitle.setBounds(65, 80, 600, 30);
        subtitle.setFont(new Font("Times New Roman", Font.BOLD, 17));
        subtitle.setForeground(TEAL);
        add(subtitle);

        addLabel("Patient ID:", 65, 135);
        addLabel("Test Name:", 65, 185);
        addLabel("Test Date (yyyy-MM-dd):", 65, 235);
        addLabel("Reference Number:", 65, 285);
        addLabel("Test Status:", 65, 335);
        tfPatientId = addField(290, 135);
        tfTestName = addField(290, 185);
        tfDate = addField(290, 235);
        tfRefNo = addField(290, 285);
        tfRefNo.setEditable(false);

        cbStatus = new JComboBox<>(new String[]{"Submitted", "Processing", "Ready", "Collected"});
        cbStatus.setBounds(290, 335, 320, 32);
        cbStatus.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        add(cbStatus);

        btnRegister = createButton("REGISTER TEST", NAVY);
        btnRegister.setBounds(65, 390, 160, 40); add(btnRegister);
        btnUpdateStatus = createButton("UPDATE STATUS", TEAL);
        btnUpdateStatus.setBounds(245, 390, 160, 40); add(btnUpdateStatus);
        btnBack = createButton("BACK", TEXT);
        btnBack.setBounds(425, 390, 100, 40); add(btnBack);

        JLabel searchLabel = new JLabel("Search by Reference Number:");
        searchLabel.setBounds(65, 455, 250, 30);
        searchLabel.setFont(new Font("Times New Roman", Font.BOLD, 16));
        searchLabel.setForeground(TEXT); add(searchLabel);
        tfSearch = addField(290, 455);
        btnSearch = createButton("SEARCH", TEAL);
        btnSearch.setBounds(625, 455, 95, 32); add(btnSearch);

        JLabel recordsLabel = new JLabel("REGISTERED TESTS");
        recordsLabel.setBounds(65, 505, 300, 25);
        recordsLabel.setFont(new Font("Times New Roman", Font.BOLD, 17));
        recordsLabel.setForeground(NAVY); add(recordsLabel);
        taTests = new JTextArea();
        taTests.setFont(new Font("Monospaced", Font.PLAIN, 13));
        taTests.setEditable(false);
        taTests.setLineWrap(true);
        taTests.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(taTests);
        scrollPane.setBounds(65, 535, 655, 145); add(scrollPane);

        btnRegister.addActionListener(this);
        btnUpdateStatus.addActionListener(this);
        btnSearch.addActionListener(this);
        btnBack.addActionListener(this);
        refreshTestList();
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 220, 30);
        label.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        label.setForeground(TEXT); add(label);
    }

    private JTextField addField(int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 320, 32);
        field.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        add(field); return field;
    }

    private JButton createButton(String name, Color color) {
        JButton button = new JButton(name);
        button.setFont(new Font("Times New Roman", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false); return button;
    }

    private boolean validDate(String date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        try { format.parse(date); return true; }
        catch (ParseException e) { return false; }
    }

    private void registerTest() {
        String patientId = tfPatientId.getText().trim();
        String testName = tfTestName.getText().trim();
        String testDate = tfDate.getText().trim();
        if (patientId.isEmpty() || testName.isEmpty() || testDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the Patient ID, Test Name and Test Date.");
            return;
        }
        if (!validDate(testDate)) {
            JOptionPane.showMessageDialog(this, "Enter the date in yyyy-MM-dd format.");
            return;
        }

        String reference = "MED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String status = (String) cbStatus.getSelectedItem();
        String sql = "INSERT INTO medical_tests (reference_no, patient_id, test_name, test_date, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            // Confirm the patient exists before attempting to insert the test.
            try (PreparedStatement patientCheck = con.prepareStatement(
                    "SELECT patient_id FROM patients WHERE patient_id = ?")) {
                patientCheck.setString(1, patientId);
                try (ResultSet rs = patientCheck.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this, "Patient ID not found. Register the patient first.");
                        return;
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, reference);
                ps.setString(2, patientId);
                ps.setString(3, testName);
                ps.setDate(4, Date.valueOf(testDate));
                ps.setString(5, status);
                ps.executeUpdate();
            }
            tfRefNo.setText(reference);
            JOptionPane.showMessageDialog(this, "Test registered successfully.\nReference Number: " + reference);
            tfPatientId.setText(""); tfTestName.setText(""); tfDate.setText("");
            cbStatus.setSelectedIndex(0);
            refreshTestList();
        } catch (SQLException ex) {
            showDatabaseError("Could not register the test", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid test date. Use yyyy-MM-dd.");
        }
    }

    private void updateTestStatus() {
        String reference = tfRefNo.getText().trim();
        if (reference.isEmpty()) reference = tfSearch.getText().trim();
        if (reference.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter or search for a Reference Number first.");
            return;
        }
        String[] statuses = {"Submitted", "Processing", "Ready", "Collected"};
        String selectedStatus = (String) JOptionPane.showInputDialog(this,
                "Select the new test status:", "Update Test Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        if (selectedStatus == null) return;

        String sql = "UPDATE medical_tests SET status = ? WHERE reference_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, selectedStatus);
            ps.setString(2, reference);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                JOptionPane.showMessageDialog(this, "Test record not found.");
            } else {
                cbStatus.setSelectedItem(selectedStatus);
                JOptionPane.showMessageDialog(this, "Test status updated successfully.");
                searchTest();
                refreshTestList();
            }
        } catch (SQLException ex) {
            showDatabaseError("Could not update test status", ex);
        }
    }

    private void searchTest() {
        String reference = tfSearch.getText().trim();
        if (reference.isEmpty()) reference = tfRefNo.getText().trim();
        if (reference.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Reference Number to search.");
            return;
        }
        String sql = "SELECT reference_no, patient_id, test_name, test_date, status "
                + "FROM medical_tests WHERE reference_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tfRefNo.setText(rs.getString("reference_no"));
                    tfPatientId.setText(rs.getString("patient_id"));
                    tfTestName.setText(rs.getString("test_name"));
                    tfDate.setText(rs.getDate("test_date").toString());
                    cbStatus.setSelectedItem(rs.getString("status"));
                    JOptionPane.showMessageDialog(this,
                            "Reference: " + rs.getString("reference_no")
                            + "\nPatient ID: " + rs.getString("patient_id")
                            + "\nTest: " + rs.getString("test_name")
                            + "\nDate: " + rs.getDate("test_date")
                            + "\nStatus: " + rs.getString("status"),
                            "Test Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No test found with that Reference Number.");
                }
            }
        } catch (SQLException ex) {
            showDatabaseError("Could not search for the test", ex);
        }
    }

    private void refreshTestList() {
        if (taTests == null) return;
        String sql = "SELECT reference_no, patient_id, test_name, test_date, status "
                + "FROM medical_tests ORDER BY test_id DESC";
        StringBuilder text = new StringBuilder();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                text.append("Reference: ").append(rs.getString("reference_no"))
                    .append(" | Patient ID: ").append(rs.getString("patient_id"))
                    .append(" | Test: ").append(rs.getString("test_name"))
                    .append(" | Date: ").append(rs.getDate("test_date"))
                    .append(" | Status: ").append(rs.getString("status")).append("\n");
            }
            taTests.setText(text.length() == 0 ? "No tests have been registered yet." : text.toString());
        } catch (SQLException ex) {
            taTests.setText("Could not load test records: " + ex.getMessage());
        }
    }

    private void showDatabaseError(String action, SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, action + ".\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegister) registerTest();
        else if (e.getSource() == btnUpdateStatus) updateTestStatus();
        else if (e.getSource() == btnSearch) searchTest();
        else if (e.getSource() == btnBack) {
            new MainDashboardFrame(currentUser, currentUserRole).setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LabTestDeskFrame("Demo User", "Laboratory Staff").setVisible(true));
    }
}
