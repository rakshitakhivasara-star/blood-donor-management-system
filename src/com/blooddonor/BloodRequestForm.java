package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BloodRequestForm extends JPanel {

    JTextField txtPatient, txtCity, txtContact;
    JComboBox<String> cmbBlood, cmbUrgency;
    JButton btnSubmit;

    public BloodRequestForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setPreferredSize(new Dimension(700, 500));
        card.setLayout(null);

        JLabel title = new JLabel("Issue Blood Request");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        title.setBounds(40, 25, 400, 35);
        card.add(title);
        
        JLabel subtitle = new JLabel("Log a critical system request. Status defaults to Pending.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(40, 60, 450, 20);
        card.add(subtitle);

        // Row 1
        int y1 = 110;
        addLabel(card, "Patient Name", 40, y1);
        txtPatient = new UIUtils.RoundedTextField(15);
        txtPatient.setBounds(40, y1 + 25, 300, 40);
        card.add(txtPatient);

        addLabel(card, "Emergency Contact", 360, y1);
        txtContact = new UIUtils.RoundedTextField(15);
        txtContact.setBounds(360, y1 + 25, 300, 40);
        card.add(txtContact);

        // Row 2
        int y2 = 195;
        addLabel(card, "Required Blood Group", 40, y2);
        cmbBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        cmbBlood.setBounds(40, y2 + 25, 300, 40);
        cmbBlood.setBackground(Color.WHITE);
        card.add(cmbBlood);

        addLabel(card, "Urgency Level", 360, y2);
        cmbUrgency = new JComboBox<>(new String[]{"Normal", "High", "Critical"});
        cmbUrgency.setBounds(360, y2 + 25, 300, 40);
        cmbUrgency.setBackground(Color.WHITE);
        card.add(cmbUrgency);

        // Row 3 - Full Width
        int y3 = 280;
        addLabel(card, "City / Location", 40, y3);
        txtCity = new UIUtils.RoundedTextField(15);
        txtCity.setBounds(40, y3 + 25, 620, 40);
        card.add(txtCity);

        // Button - Full Width
        int y4 = 375;
        btnSubmit = new UIUtils.RoundedButton("Broadcast Urgent Request", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnSubmit.setBounds(40, y4, 620, 50);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSubmit.addActionListener(e -> handleSubmit());
        card.add(btnSubmit);

        wrapperPanel.add(card);
        add(wrapperPanel, BorderLayout.CENTER);
    }

    private void addLabel(JPanel panel, String labelStr, int x, int y) {
        JLabel lbl = UIUtils.createLabel(labelStr);
        lbl.setBounds(x, y, 200, 20);
        panel.add(lbl);
    }

    private void handleSubmit() {
        if (txtPatient.getText().trim().isEmpty() || txtCity.getText().trim().isEmpty() || txtContact.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            String query = "INSERT INTO blood_requests(patient_name, blood_group, city, contact, urgency, request_date, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, txtPatient.getText().trim());
            ps.setString(2, cmbBlood.getSelectedItem().toString());
            ps.setString(3, txtCity.getText().trim());
            ps.setString(4, txtContact.getText().trim());
            ps.setString(5, cmbUrgency.getSelectedItem().toString());
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            ps.setString(6, today);

            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Urgent Broadcast Sent Successfully!", "Broadcast", JOptionPane.INFORMATION_MESSAGE);
            txtPatient.setText(""); txtCity.setText(""); txtContact.setText("");

        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
