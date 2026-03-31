package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChangePasswordForm extends JPanel {

    JTextField txtUser;
    JPasswordField txtOldPass, txtNewPass;
    JButton btnChange;

    public ChangePasswordForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(null);

        JLabel title = new JLabel("Account Security");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(50, 40, 300, 35);
        card.add(title);
        
        JLabel subtitle = new JLabel("Update your login password securely.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(50, 80, 500, 20);
        card.add(subtitle);

        int leftCol = 50;
        int gap = 80;
        int startY = 140;

        addLabelAndField(card, "Username", leftCol, startY, txtUser = new UIUtils.RoundedTextField(15));
        
        JLabel lblOld = UIUtils.createLabel("Current Password");
        lblOld.setBounds(leftCol, startY + gap, 200, 20);
        card.add(lblOld);
        txtOldPass = new UIUtils.RoundedPasswordField(15);
        txtOldPass.setBounds(leftCol, startY + gap + 25, 300, 40);
        card.add(txtOldPass);

        JLabel lblNew = UIUtils.createLabel("New Password");
        lblNew.setBounds(leftCol, startY + gap*2, 200, 20);
        card.add(lblNew);
        txtNewPass = new UIUtils.RoundedPasswordField(15);
        txtNewPass.setBounds(leftCol, startY + gap*2 + 25, 300, 40);
        card.add(txtNewPass);

        btnChange = new UIUtils.RoundedButton("Update Password", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnChange.setBounds(50, startY + gap*3 + 20, 200, 50);
        btnChange.addActionListener(e -> executeChange());
        card.add(btnChange);

        add(card, BorderLayout.CENTER);
    }

    private void addLabelAndField(JPanel panel, String labelStr, int x, int y, JTextField field) {
        JLabel lbl = UIUtils.createLabel(labelStr);
        lbl.setBounds(x, y, 200, 20);
        panel.add(lbl);
        field.setBounds(x, y + 25, 300, 40);
        panel.add(field);
    }

    private void executeChange() {
        try {
            Connection con = DBConnection.getConnection();
            String checkQuery = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement psCheck = con.prepareStatement(checkQuery);
            psCheck.setString(1, txtUser.getText());
            psCheck.setString(2, String.valueOf(txtOldPass.getPassword()));
            
            ResultSet rs = psCheck.executeQuery();
            if(rs.next()) {
                String updateQuery = "UPDATE users SET password=? WHERE username=?";
                PreparedStatement psUpd = con.prepareStatement(updateQuery);
                psUpd.setString(1, String.valueOf(txtNewPass.getPassword()));
                psUpd.setString(2, txtUser.getText());
                psUpd.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Password Changed Successfully!");
                txtUser.setText(""); txtOldPass.setText(""); txtNewPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect old password or username!");
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
