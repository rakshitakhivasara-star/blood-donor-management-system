package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddDonorForm extends JPanel {

    JTextField txtName, txtAge, txtCity, txtContact, txtDate;
    JComboBox<String> cmbGender, cmbBlood, cmbStatus;
    JButton btnSubmit, btnClear;
    JCheckBox chkFirstTime;

    public AddDonorForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Create main card wrapper for centering
        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setPreferredSize(new Dimension(700, 520));
        card.setLayout(null);

        JLabel title = new JLabel("Add New Donor");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(40, 30, 300, 35);
        card.add(title);
        
        JLabel subtitle = new JLabel("Register a willing blood donor into the system");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(40, 65, 400, 20);
        card.add(subtitle);

        // Grid positions
        int leftCol = 40;
        int rightCol = 360;
        int startY = 120;
        int gap = 70;

        // Left Column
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

        JLabel lblStatus = UIUtils.createLabel("Availability Status");
        lblStatus.setBounds(rightCol, startY + gap*2, 200, 20);
        card.add(lblStatus);
        cmbStatus = new JComboBox<>(new String[]{"Available", "Not Available"});
        cmbStatus.setBounds(rightCol, startY + gap*2 + 25, 280, 40);
        cmbStatus.setBackground(Color.WHITE);
        card.add(cmbStatus);

        addLabelAndField(card, "Last Donation (YYYY-MM-DD)", rightCol, startY + gap*3, txtDate = new UIUtils.RoundedTextField(15));

        chkFirstTime = new JCheckBox("First-Time Donor (Never Donated)");
        chkFirstTime.setBounds(rightCol, startY + gap*3 + 70, 300, 20);
        chkFirstTime.setOpaque(false);
        chkFirstTime.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkFirstTime.setForeground(UIUtils.PRIMARY_COLOR);
        chkFirstTime.addActionListener(e -> {
            boolean isFirst = chkFirstTime.isSelected();
            if(isFirst) txtDate.setText("");
            txtDate.setEnabled(!isFirst);
        });
        card.add(chkFirstTime);

        // Buttons
        btnSubmit = new UIUtils.RoundedButton("Submit", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnSubmit.setBounds(leftCol, startY + gap*4 + 20, 150, 45);
        btnSubmit.addActionListener(this::handleSubmit);
        card.add(btnSubmit);

        btnClear = new UIUtils.RoundedButton("Clear", UIUtils.TEXT_LIGHT, Color.GRAY);
        btnClear.setBounds(leftCol + 170, startY + gap*4 + 20, 150, 45);
        btnClear.addActionListener(e -> clearFields());
        card.add(btnClear);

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

    private void handleSubmit(ActionEvent e) {
        boolean firstTime = chkFirstTime.isSelected();
        
        // Validation
        if (txtName.getText().trim().isEmpty() ||
            txtAge.getText().trim().isEmpty() ||
            txtCity.getText().trim().isEmpty() ||
            txtContact.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all core fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!firstTime && txtDate.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide the last donation date!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(txtAge.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid Age! Must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (age < 18) {
            JOptionPane.showMessageDialog(this, "Donor must be 18 years or older.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String contact = txtContact.getText().trim();
        if (!contact.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Contact must be exactly 10 digits!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String dateStr = txtDate.getText().trim();
        if(!firstTime && !dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format! Use YYYY-MM-DD", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            String query;
            if (firstTime) {
                query = "INSERT INTO donors(name, age, gender, blood_group, city, contact, status, last_donation, next_eligible) VALUES (?, ?, ?, ?, ?, ?, ?, NULL, CURDATE())";
            } else {
                query = "INSERT INTO donors(name, age, gender, blood_group, city, contact, status, last_donation, next_eligible) VALUES (?, ?, ?, ?, ?, ?, ?, ?, DATE_ADD(?, INTERVAL 90 DAY))";
            }
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, txtName.getText().trim());
            ps.setInt(2, age);
            ps.setString(3, cmbGender.getSelectedItem().toString());
            ps.setString(4, cmbBlood.getSelectedItem().toString());
            ps.setString(5, txtCity.getText().trim());
            ps.setString(6, contact);
            ps.setString(7, cmbStatus.getSelectedItem().toString());
            
            if (!firstTime) {
                ps.setString(8, dateStr);
                ps.setString(9, dateStr);
            }

            ps.executeUpdate();
            ps.close();

            JOptionPane.showMessageDialog(this, "Donor Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtAge.setText("");
        txtCity.setText("");
        txtContact.setText("");
        txtDate.setText("");
        cmbGender.setSelectedIndex(0);
        cmbBlood.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }
}