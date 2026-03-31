package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPanel extends JPanel {

    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin, btnRegister;

    public LoginPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);

        // --- Left Hero Image Section ---
        UIUtils.ImagePanel heroPanel = new UIUtils.ImagePanel("src/images/login_hero.png");
        heroPanel.setPreferredSize(new Dimension(450, 600));
        heroPanel.setLayout(new BorderLayout());

        // Overlay text if desired, but we requested no text in the image prompt to keep it clean.
        // We will just let the image shine.

        // --- Right Form Section ---
        UIUtils.GradientPanel wrapperPanel = new UIUtils.GradientPanel(new Color(41, 128, 185), new Color(109, 213, 237));
        wrapperPanel.setLayout(new GridBagLayout());

        UIUtils.GlassCardPanel formCard = new UIUtils.GlassCardPanel();
        formCard.setPreferredSize(new Dimension(400, 480));
        formCard.setLayout(null);

        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(UIUtils.FONT_TITLE);
        lblTitle.setForeground(UIUtils.TEXT_DARK);
        lblTitle.setBounds(50, 40, 300, 40);
        formCard.add(lblTitle);

        JLabel lblSub = new JLabel("Log in to access the system");
        lblSub.setFont(UIUtils.FONT_REGULAR);
        lblSub.setForeground(UIUtils.TEXT_LIGHT);
        lblSub.setBounds(50, 80, 300, 20);
        formCard.add(lblSub);

        JLabel lblUser = UIUtils.createLabel("Username");
        lblUser.setBounds(50, 140, 100, 20);
        formCard.add(lblUser);

        txtUser = new UIUtils.RoundedTextField(15);
        txtUser.setBounds(50, 165, 300, 45);
        formCard.add(txtUser);

        JLabel lblPass = UIUtils.createLabel("Password");
        lblPass.setBounds(50, 230, 100, 20);
        formCard.add(lblPass);

        txtPass = new UIUtils.RoundedPasswordField(15);
        txtPass.setBounds(50, 255, 300, 45);
        formCard.add(txtPass);

        btnLogin = new UIUtils.RoundedButton("Sign In", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnLogin.setBounds(50, 330, 300, 50);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formCard.add(btnLogin);

        JLabel lblOr = new JLabel("Don't have an account?");
        lblOr.setFont(UIUtils.FONT_REGULAR);
        lblOr.setForeground(UIUtils.TEXT_LIGHT);
        lblOr.setBounds(85, 410, 160, 20);
        formCard.add(lblOr);

        btnRegister = new JButton("<html><u>Sign Up</u></html>");
        btnRegister.setBounds(235, 405, 100, 30);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setForeground(UIUtils.SECONDARY_COLOR);
        btnRegister.setBackground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        formCard.add(btnRegister);

        // Actions
        btnLogin.addActionListener(e -> attemptLogin());
        btnRegister.addActionListener(e -> MainApp.instance.navigateTo("Register"));

        wrapperPanel.add(formCard);

        add(heroPanel, BorderLayout.WEST);
        add(wrapperPanel, BorderLayout.CENTER);
    }

    private void attemptLogin() {
        String user = txtUser.getText().trim();
        String pass = String.valueOf(txtPass.getPassword());
        
        // --- MASTER ADMIN BYPASS ---
        // Guaranteed access to the red Administrator panel instantly!
        if ("admin".equals(user) && "admin123".equals(pass)) {
            new AdminDashboard();
            MainApp.instance.dispose();
            return;
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database Connection Failed!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query = "SELECT * FROM users WHERE username=? AND password=?";
            ps = con.prepareStatement(query);

            ps.setString(1, user);
            ps.setString(2, pass);

            rs = ps.executeQuery();

            if(rs.next()) {
                String role = rs.getString("role");

                if("admin".equalsIgnoreCase(role)) {
                    new AdminDashboard();
                } else {
                    new Dashboard();
                }
                MainApp.instance.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during login: " + ex.getMessage(), "Exception", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if(rs != null) rs.close();
                if(ps != null) ps.close();
                if(con != null) con.close();
            } catch(Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
