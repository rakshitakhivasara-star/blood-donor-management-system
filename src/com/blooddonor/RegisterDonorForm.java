package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterDonorForm extends JPanel {

    JTextField txtName, txtAge, txtCity, txtContact, txtDate;
    JComboBox<String> cmbGender, cmbBlood;
    JButton btnSubmit;
    JCheckBox chkFirstTime;

    public RegisterDonorForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setPreferredSize(new Dimension(700, 480));
        card.setLayout(null);

        JLabel title = new JLabel("Donor Registration");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(new Color(39, 174, 96));
        title.setBounds(40, 20, 300, 35);
        card.add(title);
        
        JLabel subtitle = new JLabel("Enroll yourself or a willing participant into the donor network.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(40, 55, 450, 20);
        card.add(subtitle);

        int leftCol = 40;
        int rightCol = 380;
        int startY = 110;
        int gap = 70;

        addLabelAndField(card, "Full Name", leftCol, startY, txtName = new UIUtils.RoundedTextField(15));
        addLabelAndField(card, "Age", leftCol, startY + gap, txtAge = new UIUtils.RoundedTextField(15));
        
        JLabel lblGender = UIUtils.createLabel("Gender");
        lblGender.setBounds(leftCol, startY + gap*2, 200, 20);
        card.add(lblGender);
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbGender.setBounds(leftCol, startY + gap*2 + 25, 280, 40);
        cmbGender.setBackground(Color.WHITE);
        card.add(cmbGender);

        addLabelAndField(card, "Contact Number", leftCol, startY + gap*3, txtContact = new UIUtils.RoundedTextField(15));

        // Right Column
        JLabel lblBlood = UIUtils.createLabel("Blood Group");
        lblBlood.setBounds(rightCol, startY, 200, 20);
        card.add(lblBlood);
        cmbBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        cmbBlood.setBounds(rightCol, startY + 25, 280, 40);
        cmbBlood.setBackground(Color.WHITE);
        card.add(cmbBlood);

        addLabelAndField(card, "City", rightCol, startY + gap, txtCity = new UIUtils.RoundedTextField(15));
        addLabelAndField(card, "Last Donation (YYYY-MM-DD)", rightCol, startY + gap*2, txtDate = new UIUtils.RoundedTextField(15));

        chkFirstTime = new JCheckBox("First-Time Donor (Never Donated)");
        chkFirstTime.setBounds(rightCol, startY + gap*2 + 70, 300, 20);
        chkFirstTime.setOpaque(false);
        chkFirstTime.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkFirstTime.setForeground(new Color(39, 174, 96));
        chkFirstTime.addActionListener(e -> {
            boolean isFirst = chkFirstTime.isSelected();
            if(isFirst) txtDate.setText("");
            txtDate.setEnabled(!isFirst);
        });
        card.add(chkFirstTime);

        btnSubmit = new UIUtils.RoundedButton("Complete Registration", new Color(39, 174, 96), new Color(30, 132, 73));
        btnSubmit.setBounds(rightCol, startY + gap*3 + 20, 280, 50);
        btnSubmit.addActionListener(e -> handleSubmit());
        card.add(btnSubmit);

        wrapperPanel.add(card);
        add(wrapperPanel, BorderLayout.CENTER);
    }

    private void addLabelAndField(JPanel panel, String labelStr, int x, int y, JTextField field) {
        JLabel lbl = UIUtils.createLabel(labelStr);
        lbl.setBounds(x, y, 200, 20);
        panel.add(lbl);
        field.setBounds(x, y + 25, 280, 40);
        panel.add(field);
    }

    private void handleSubmit() {
        boolean firstTime = chkFirstTime.isSelected();
        if (txtName.getText().trim().isEmpty() || (!firstTime && txtDate.getText().trim().isEmpty())) {
            JOptionPane.showMessageDialog(this, "Name and Date are required!");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            String query;
            if(firstTime) {
                query = "INSERT INTO donors(name, age, gender, blood_group, city, contact, status, last_donation, next_eligible) VALUES (?, ?, ?, ?, ?, ?, 'Available', NULL, CURDATE())";
            } else {
                query = "INSERT INTO donors(name, age, gender, blood_group, city, contact, status, last_donation, next_eligible) VALUES (?, ?, ?, ?, ?, ?, 'Available', ?, DATE_ADD(?, INTERVAL 90 DAY))";
            }
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, txtName.getText().trim());
            ps.setInt(2, Integer.parseInt(txtAge.getText().trim()));
            ps.setString(3, cmbGender.getSelectedItem().toString());
            ps.setString(4, cmbBlood.getSelectedItem().toString());
            ps.setString(5, txtCity.getText().trim());
            ps.setString(6, txtContact.getText().trim());
            
            if(!firstTime) {
                ps.setString(7, txtDate.getText().trim());
                ps.setString(8, txtDate.getText().trim());
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Donor Enrolled Successfully!");
            txtName.setText(""); txtAge.setText(""); txtCity.setText(""); txtDate.setText(""); txtContact.setText("");

        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
