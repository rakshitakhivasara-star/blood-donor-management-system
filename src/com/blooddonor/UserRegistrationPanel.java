package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class UserRegistrationPanel extends JPanel {

    JTextField txtUser;
    JPasswordField txtPass, txtConfirm;
    JButton btnRegister, btnLogin;

    public UserRegistrationPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);

        // --- Left Hero Section ---
        UIUtils.ImagePanel heroPanel = new UIUtils.ImagePanel("src/images/register_hero.png");
        heroPanel.setPreferredSize(new Dimension(450, 600));
        heroPanel.setLayout(new BorderLayout());

        // --- Right Form Section ---
        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        UIUtils.CardPanel formCard = new UIUtils.CardPanel();
        formCard.setPreferredSize(new Dimension(400, 520));
        formCard.setLayout(null);

        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(UIUtils.FONT_TITLE);
        lblTitle.setForeground(UIUtils.TEXT_DARK);
        lblTitle.setBounds(50, 30, 300, 40);
        formCard.add(lblTitle);

        JLabel lblSub = new JLabel("Join the community to save lives");
        lblSub.setFont(UIUtils.FONT_REGULAR);
        lblSub.setForeground(UIUtils.TEXT_LIGHT);
        lblSub.setBounds(50, 70, 300, 20);
        formCard.add(lblSub);

        // Fields
        JLabel lblUser = UIUtils.createLabel("Choose Username");
        lblUser.setBounds(50, 115, 150, 20);
        formCard.add(lblUser);

        txtUser = new UIUtils.RoundedTextField(15);
        txtUser.setBounds(50, 140, 300, 45);
        formCard.add(txtUser);

        JLabel lblPass = UIUtils.createLabel("Password");
        lblPass.setBounds(50, 200, 100, 20);
        formCard.add(lblPass);

        txtPass = new UIUtils.RoundedPasswordField(15);
        txtPass.setBounds(50, 225, 300, 45);
        formCard.add(txtPass);

        JLabel lblConfirm = UIUtils.createLabel("Confirm Password");
        lblConfirm.setBounds(50, 285, 150, 20);
        formCard.add(lblConfirm);

        txtConfirm = new UIUtils.RoundedPasswordField(15);
        txtConfirm.setBounds(50, 310, 300, 45);
        formCard.add(txtConfirm);

        btnRegister = new UIUtils.RoundedButton("Sign Up", new Color(39, 174, 96), new Color(30, 132, 73));
        btnRegister.setBounds(50, 385, 300, 50);
        formCard.add(btnRegister);

        JLabel lblOr = new JLabel("Already have an account?");
        lblOr.setFont(UIUtils.FONT_REGULAR);
        lblOr.setForeground(UIUtils.TEXT_LIGHT);
        lblOr.setBounds(70, 460, 180, 20);
        formCard.add(lblOr);

        btnLogin = new JButton("<html><u>Sign In</u></html>");
        btnLogin.setBounds(230, 455, 100, 30);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(new Color(39, 174, 96));
        btnLogin.setBackground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        formCard.add(btnLogin);

        // Actions
        btnRegister.addActionListener(e -> attemptRegistration());
        btnLogin.addActionListener(e -> MainApp.instance.navigateTo("Login"));

        wrapperPanel.add(formCard);

        add(heroPanel, BorderLayout.WEST);
        add(wrapperPanel, BorderLayout.CENTER);
    }

    private void attemptRegistration() {
        String user = txtUser.getText().trim();
        String pass = String.valueOf(txtPass.getPassword());
        String confirm = String.valueOf(txtConfirm.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            String query = "INSERT INTO users (username, password, role) VALUES (?, ?, 'user')";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, user);
            ps.setString(2, pass);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
                txtUser.setText("");
                txtPass.setText("");
                txtConfirm.setText("");
                MainApp.instance.navigateTo("Login");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error during registration! Username might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
