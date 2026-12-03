
package medicaltesttrackingsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MedicalLogin extends JFrame implements ActionListener {

    JLabel l1, l2;
    JButton btn1, btn2, btn3;

    public MedicalLogin() {
        setSize(700, 600);
        setLayout(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Medical Test Tracking System");
        getContentPane().setBackground(Color.decode("#F3F7FA"));

        l1 = new JLabel("MEDICAL TEST TRACKING SYSTEM");
        l1.setForeground(Color.decode("#173B57"));
        l1.setFont(new Font("Times New Roman", Font.BOLD, 26));

        l2 = new JLabel("PLEASE SELECT ACCESS TYPE");
        l2.setForeground(Color.decode("#263746"));
        l2.setFont(new Font("Times New Roman", Font.BOLD, 16));

        btn1 = new JButton("STAFF LOGIN");
        btn2 = new JButton("PATIENT TRACKING");
        btn3 = new JButton("EXIT");

        btn1.setFont(new Font("Times New Roman", Font.BOLD, 17));
        btn2.setFont(new Font("Times New Roman", Font.BOLD, 17));
        btn3.setFont(new Font("Times New Roman", Font.BOLD, 15));

        btn1.setBackground(Color.decode("#159A9C"));
        btn1.setForeground(Color.WHITE);

        btn2.setBackground(Color.decode("#173B57"));
        btn2.setForeground(Color.WHITE);

        btn3.setBackground(Color.decode("#DCE8EF"));
        btn3.setForeground(Color.decode("#263746"));

        btn1.setFocusPainted(false);
        btn2.setFocusPainted(false);
        btn3.setFocusPainted(false);

        l1.setBounds(100, 100, 520, 40);
        l2.setBounds(220, 190, 300, 30);
        btn1.setBounds(200, 260, 300, 45);
        btn2.setBounds(200, 330, 300, 45);
        btn3.setBounds(275, 420, 150, 35);

        add(l1);
        add(l2);
        add(btn1);
        add(btn2);
        add(btn3);

        btn1.addActionListener(this);
        btn2.addActionListener(this);
        btn3.addActionListener(this);

        setLocationRelativeTo(null);
    }

    private void staffLogin() {

        JTextField usernameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField(18);

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Staff Login",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter both username and password."
            );
            return;
        }

        String sql = "SELECT full_name, role FROM staff "
                + "WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String fullName = rs.getString("full_name");
                    String role = rs.getString("role");

                    JOptionPane.showMessageDialog(
                            this,
                            "Login successful. Welcome, " + fullName + "!"
                    );

                    new MainDashboardFrame(fullName, role).setVisible(true);

                    dispose();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid username or password.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not access the database.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btn1) {

            staffLogin();

        } else if (e.getSource() == btn2) {

            new TestTrackingFrame().setVisible(true);
            dispose();

        } else if (e.getSource() == btn3) {

            System.exit(0);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MedicalLogin().setVisible(true);
        });
    }
}
