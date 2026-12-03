package medicaltesttrackingsystem;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LabStaffSignupFrame extends JFrame implements ActionListener {

    private final Color PRIMARY_NAVY = Color.decode("#173B57");
    private final Color SECONDARY_TEAL = Color.decode("#159A9C");
    private final Color BG_LIGHT = Color.decode("#F3F7FA");
    private final Color FORM_WHITE = Color.WHITE;
    private final Color TEXT_DARK = Color.decode("#263746");
    private final Color BORDER_SOFT = Color.decode("#DCE8EF");

    private final Font TITLE_FONT = new Font("Times New Roman", Font.BOLD, 24);
    private final Font LABEL_FONT = new Font("Times New Roman", Font.BOLD, 15);
    private final Font INPUT_FONT = new Font("Times New Roman", Font.PLAIN, 15);
    private final Font BTN_FONT = new Font("Times New Roman", Font.BOLD, 14);

    private String currentUser;
    private String currentUserRole;
    private JPanel headerPanel, formCard;
    private JLabel lHeader, lTitle, lFullName, lUsername, lPassword, lRole;
    private JTextField tfFullName, tfUsername;
    private JPasswordField pfPassword;
    private JComboBox<String> cbRole;
    private JButton btnSave, btnClear, btnBack;

    public LabStaffSignupFrame(String currentUser, String currentUserRole) {
        this.currentUser = currentUser;
        this.currentUserRole = currentUserRole;

        setTitle("Medical Test Tracking System - Staff Registration");
        setSize(720, 680);
        setLayout(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG_LIGHT);

        headerPanel = new JPanel(null);
        headerPanel.setBackground(PRIMARY_NAVY);
        headerPanel.setBounds(0, 0, 720, 70);
        lHeader = new JLabel("Medical Test Tracking System | Staff Registration");
        lHeader.setFont(new Font("Times New Roman", Font.BOLD, 18));
        lHeader.setForeground(Color.WHITE);
        lHeader.setBounds(25, 18, 650, 34);
        headerPanel.add(lHeader);
        add(headerPanel);

        formCard = new JPanel(null);
        formCard.setBackground(FORM_WHITE);
        formCard.setBorder(new LineBorder(BORDER_SOFT, 2));
        formCard.setBounds(60, 100, 585, 470);
        add(formCard);

        lTitle = new JLabel("Register Laboratory Staff");
        lTitle.setFont(TITLE_FONT);
        lTitle.setForeground(PRIMARY_NAVY);
        lTitle.setBounds(35, 25, 400, 32);
        formCard.add(lTitle);

        lFullName = addLabel("Full Name:", 35, 85);
        lUsername = addLabel("Username:", 35, 140);
        lPassword = addLabel("Password:", 35, 195);
        lRole = addLabel("Staff Role:", 35, 250);

        tfFullName = new JTextField();
        tfUsername = new JTextField();
        pfPassword = new JPasswordField();
        styleInput(tfFullName, 195, 85);
        styleInput(tfUsername, 195, 140);
        styleInput(pfPassword, 195, 195);
        formCard.add(tfFullName);
        formCard.add(tfUsername);
        formCard.add(pfPassword);

        cbRole = new JComboBox<>(new String[]{"Laboratory Staff", "Administrator"});
        cbRole.setFont(INPUT_FONT);
        cbRole.setForeground(TEXT_DARK);
        cbRole.setBackground(FORM_WHITE);
        cbRole.setBorder(new LineBorder(BORDER_SOFT, 1));
        cbRole.setBounds(195, 250, 340, 32);
        formCard.add(cbRole);

        btnSave = createButton("Save Staff", SECONDARY_TEAL);
        btnSave.setBounds(195, 330, 115, 36);
        formCard.add(btnSave);
        btnClear = createButton("Clear", PRIMARY_NAVY);
        btnClear.setBounds(320, 330, 95, 36);
        formCard.add(btnClear);
        btnBack = createButton("Back", BG_LIGHT);
        btnBack.setForeground(TEXT_DARK);
        btnBack.setBorder(new LineBorder(BORDER_SOFT, 1));
        btnBack.setBounds(425, 330, 110, 36);
        formCard.add(btnBack);

        btnSave.addActionListener(this);
        btnClear.addActionListener(this);
        btnBack.addActionListener(this);
        setLocationRelativeTo(null);

        if (!"Administrator".equalsIgnoreCase(currentUserRole)) {
            JOptionPane.showMessageDialog(this,
                    "Only administrators can register staff.");
            SwingUtilities.invokeLater(this::goBack);
        }
    }

    private JLabel addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
        label.setBounds(x, y, 150, 28);
        formCard.add(label);
        return label;
    }

    private void styleInput(JTextField field, int x, int y) {
        field.setFont(INPUT_FONT);
        field.setForeground(TEXT_DARK);
        field.setBackground(FORM_WHITE);
        field.setBorder(new LineBorder(BORDER_SOFT, 1));
        field.setBounds(x, y, 340, 32);
    }

    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BTN_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void saveStaff() {
        String name = tfFullName.getText().trim();
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword());
        String role = (String) cbRole.getSelectedItem();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all the fields.");
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must contain at least 6 characters.");
            return;
        }

        String sql = "INSERT INTO staff (full_name, username, password, role) "
                + "VALUES (?, ?, SHA2(?, 256), ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff account saved successfully.");
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
            String message = ex.getMessage();
            if (message != null && message.toLowerCase().contains("duplicate")) {
                message = "That username is already registered. Choose another username.";
            }
            JOptionPane.showMessageDialog(this, "Could not save staff account.\n" + message,
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        tfFullName.setText("");
        tfUsername.setText("");
        pfPassword.setText("");
        cbRole.setSelectedIndex(0);
        tfFullName.requestFocus();
    }

    private void goBack() {
        new MainDashboardFrame(currentUser, currentUserRole).setVisible(true);
        dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) saveStaff();
        else if (e.getSource() == btnClear) clearFields();
        else if (e.getSource() == btnBack) goBack();
    }
}
