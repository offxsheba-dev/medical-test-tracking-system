
package medicaltesttrackingsystem;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainDashboardFrame extends JFrame implements ActionListener {

    // Theme colours
    private final Color PRIMARY_NAVY = Color.decode("#173B57");
    private final Color SECONDARY_TEAL = Color.decode("#159A9C");
    private final Color BG_LIGHT = Color.decode("#F3F7FA");
    private final Color FORM_WHITE = Color.WHITE;
    private final Color TEXT_DARK = Color.decode("#263746");
    private final Color BORDER_SOFT = Color.decode("#DCE8EF");

    // Fonts
    private final Font FONT_TITLE =
            new Font("Times New Roman", Font.BOLD, 24);
    private final Font FONT_BODY =
            new Font("Times New Roman", Font.PLAIN, 15);
    private final Font FONT_BUTTON =
            new Font("Times New Roman", Font.BOLD, 16);

    private String currentUserName;
    private String currentUserRole;

    private JLabel lblTitle, lblUserStatus, lblWelcome;
    private JButton btnPatientReg, btnTestMgmt;
    private JButton btnStaffReg, btnLogout;

    public MainDashboardFrame(String fullName, String role) {

        currentUserName = fullName;
        currentUserRole = role;

        setTitle("Medical Test Tracking System - Main Dashboard");
        setSize(700, 550);
        setLayout(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(BG_LIGHT);

        // Dashboard title
        lblTitle = new JLabel("MedTrack Dashboard");
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(PRIMARY_NAVY);
        lblTitle.setBounds(200, 35, 350, 35);
        add(lblTitle);

        // Welcome message
        lblWelcome = new JLabel(
                "Welcome, " + currentUserName
        );
        lblWelcome.setFont(
                new Font("Times New Roman", Font.BOLD, 17)
        );
        lblWelcome.setForeground(TEXT_DARK);
        lblWelcome.setBounds(230, 100, 300, 30);
        add(lblWelcome);

        // User information
        lblUserStatus = new JLabel(
                "Logged in as: " + currentUserName
                + " | Role: " + currentUserRole
        );
        lblUserStatus.setFont(FONT_BODY);
        lblUserStatus.setForeground(TEXT_DARK);
        lblUserStatus.setBounds(155, 140, 450, 25);
        add(lblUserStatus);

        // Patient registration
        btnPatientReg = new JButton("Patient Registration");
        styleButton(btnPatientReg, PRIMARY_NAVY);
        btnPatientReg.setBounds(190, 205, 320, 45);
        add(btnPatientReg);

        // Medical test management
        btnTestMgmt = new JButton("Medical Test Management");
        styleButton(btnTestMgmt, PRIMARY_NAVY);
        btnTestMgmt.setBounds(190, 270, 320, 45);
        add(btnTestMgmt);

        // Staff registration
        btnStaffReg = new JButton("Staff Registration");
        styleButton(btnStaffReg, PRIMARY_NAVY);
        btnStaffReg.setBounds(190, 335, 320, 45);
        add(btnStaffReg);

        // Logout
        btnLogout = new JButton("Logout");
        styleButton(btnLogout, SECONDARY_TEAL);
        btnLogout.setBounds(265, 420, 170, 40);
        add(btnLogout);

        // Button listeners
        btnPatientReg.addActionListener(this);
        btnTestMgmt.addActionListener(this);
        btnStaffReg.addActionListener(this);
        btnLogout.addActionListener(this);

        // Administrator permissions
        applyRolePermissions();

        setLocationRelativeTo(null);
    }

    // Button styling
    private void styleButton(JButton button, Color bgColor) {

        button.setFont(FONT_BUTTON);
        button.setBackground(bgColor);
        button.setForeground(FORM_WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_SOFT, 1),
                        BorderFactory.createEmptyBorder(8, 16, 8, 16)
                )
        );
    }

    // Restrict staff registration to administrators
    private void applyRolePermissions() {

        boolean isAdmin =
                "Administrator".equalsIgnoreCase(currentUserRole);

        btnStaffReg.setEnabled(isAdmin);

        if (!isAdmin) {
            btnStaffReg.setBackground(BORDER_SOFT);
            btnStaffReg.setForeground(TEXT_DARK);
            btnStaffReg.setToolTipText(
                    "Only Administrators can register staff."
            );
        } else {
            btnStaffReg.setBackground(PRIMARY_NAVY);
            btnStaffReg.setForeground(FORM_WHITE);
            btnStaffReg.setToolTipText(
                    "Open Staff Registration"
            );
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    if (e.getSource() == btnPatientReg) {
        new PatientRegistration(currentUserName, currentUserRole).setVisible(true);
        this.dispose();
    }

    else if (e.getSource() == btnTestMgmt) {
        new LabTestDeskFrame(currentUserName, currentUserRole).setVisible(true);
        this.dispose();
    }

    else if (e.getSource() == btnStaffReg) {

        if ("Administrator".equalsIgnoreCase(currentUserRole)) {
            new LabStaffSignupFrame(currentUserName, currentUserRole).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Only administrators can register staff.");
        }
    }

    else if (e.getSource() == btnLogout) {
        new MedicalLogin().setVisible(true);
        this.dispose();
    }
}

    // Standalone testing
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MainDashboardFrame dashboard =
                    new MainDashboardFrame(
                            "Demo User",
                            "Administrator"
                    );

            dashboard.setVisible(true);
        });
    }
}
