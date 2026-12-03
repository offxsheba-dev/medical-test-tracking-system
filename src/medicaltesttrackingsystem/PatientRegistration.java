package medicaltesttrackingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PatientRegistration extends JFrame implements ActionListener {

    JLabel l1, l2, l3, l4, l5, l6, l7;
    JTextField tf1, tf2, tf3, tf4;
    JComboBox<String> cb1;
    JButton btn1, btn2, btn3, btn4;
    private String currentUser;
    private String currentUserRole;

    private final Color NAVY = Color.decode("#173B57");
    private final Color TEAL = Color.decode("#159A9C");
    private final Color BACKGROUND = Color.decode("#F3F7FA");
    private final Color TEXT = Color.decode("#263746");

    public PatientRegistration() { this("Demo User", "Laboratory Staff"); }

    public PatientRegistration(String currentUser, String currentUserRole) {
        this.currentUser = currentUser;
        this.currentUserRole = currentUserRole;
        setTitle("Patient Registration");
        setSize(750, 700);
        setLayout(null);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);

        l1 = new JLabel("PATIENT REGISTRATION", SwingConstants.CENTER);
        l1.setBounds(100, 35, 550, 40);
        l1.setFont(new Font("Times New Roman", Font.BOLD, 28));
        l1.setForeground(NAVY);
        add(l1);
        l7 = new JLabel("ENTER PATIENT DETAILS");
        l7.setBounds(100, 105, 500, 30);
        l7.setFont(new Font("Times New Roman", Font.BOLD, 18));
        l7.setForeground(TEAL);
        add(l7);

        l2 = new JLabel("Patient ID:");
        l3 = new JLabel("Surname:");
        l4 = new JLabel("Other Name:");
        l5 = new JLabel("Phone Number:");
        l6 = new JLabel("Gender:");
        JLabel[] labels = {l2, l3, l4, l5, l6};
        int y = 165;
        for (JLabel label : labels) {
            label.setBounds(120, y, 160, 30);
            label.setFont(new Font("Times New Roman", Font.PLAIN, 17));
            label.setForeground(TEXT);
            add(label);
            y += 65;
        }

        tf1 = new JTextField(); tf2 = new JTextField();
        tf3 = new JTextField(); tf4 = new JTextField();
        JTextField[] fields = {tf1, tf2, tf3, tf4};
        y = 165;
        for (JTextField field : fields) {
            field.setBounds(290, y, 320, 35);
            field.setFont(new Font("Times New Roman", Font.PLAIN, 16));
            add(field);
            y += 65;
        }
        cb1 = new JComboBox<>(new String[]{"Select Gender", "Female", "Male", "Other"});
        cb1.setBounds(290, 425, 320, 35);
        cb1.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        add(cb1);

        btn1 = createButton("SAVE", NAVY); btn1.setBounds(100, 510, 120, 40); add(btn1);
        btn2 = createButton("REGISTER", TEAL); btn2.setBounds(240, 510, 140, 40); add(btn2);
        btn3 = createButton("CLEAR", NAVY); btn3.setBounds(400, 510, 100, 40); add(btn3);
        btn4 = createButton("BACK", TEXT); btn4.setBounds(520, 510, 100, 40); add(btn4);

        btn1.addActionListener(this); btn2.addActionListener(this);
        btn3.addActionListener(this); btn4.addActionListener(this);
    }

    private JButton createButton(String name, Color color) {
        JButton button = new JButton(name);
        button.setFont(new Font("Times New Roman", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        return button;
    }

    private void registerPatient() {
        String patientId = tf1.getText().trim();
        String surname = tf2.getText().trim();
        String otherName = tf3.getText().trim();
        String phone = tf4.getText().trim();
        String gender = (String) cb1.getSelectedItem();

        if (patientId.isEmpty() || surname.isEmpty() || otherName.isEmpty()
                || phone.isEmpty() || "Select Gender".equals(gender)) {
            JOptionPane.showMessageDialog(this, "Please complete all patient details.");
            return;
        }
        if (!phone.matches("\\d{10,13}")) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid phone number using 10 to 13 digits.");
            return;
        }

        String sql = "INSERT INTO patients (patient_id, surname, other_name, phone_number, gender) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patientId);
            ps.setString(2, surname);
            ps.setString(3, otherName);
            ps.setString(4, phone);
            ps.setString(5, gender);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient registered successfully.");
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
            String message = ex.getMessage();
            if (message != null && message.toLowerCase().contains("duplicate")) {
                message = "That Patient ID is already registered.";
            }
            JOptionPane.showMessageDialog(this, "Could not save patient.\n" + message,
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        tf1.setText(""); tf2.setText(""); tf3.setText(""); tf4.setText("");
        cb1.setSelectedIndex(0);
        tf1.requestFocus();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btn1 || e.getSource() == btn2) registerPatient();
        else if (e.getSource() == btn3) clearFields();
        else if (e.getSource() == btn4) {
            new MainDashboardFrame(currentUser, currentUserRole).setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientRegistration().setVisible(true));
    }
}
