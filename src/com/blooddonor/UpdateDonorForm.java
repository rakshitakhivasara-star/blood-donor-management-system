package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UpdateDonorForm extends JPanel {

    JTextField txtId, txtName, txtAge, txtCity, txtContact, txtDate;
    JComboBox<String> cmbGender, cmbBlood, cmbStatus;
    JButton btnSearch, btnUpdate, btnClear;
    JCheckBox chkFirstTime;

    public UpdateDonorForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setPreferredSize(new Dimension(720, 550));
        card.setLayout(null);

        JLabel title = new JLabel("Update Donor Info");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(40, 20, 300, 35);
        card.add(title);

        JLabel lblSearch = UIUtils.createLabel("Enter Donor ID");
        lblSearch.setBounds(40, 70, 100, 20);
        card.add(lblSearch);
        txtId = new UIUtils.RoundedTextField(10);
        txtId.setBounds(40, 95, 120, 40);
        card.add(txtId);

        btnSearch = new UIUtils.RoundedButton("Find", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnSearch.setBounds(180, 95, 120, 40);
        btnSearch.addActionListener(e -> searchDonor());
        card.add(btnSearch);

        JSeparator sep = new JSeparator();
        sep.setBounds(40, 150, 700, 10);
        card.add(sep);

        int leftCol = 40;
        int rightCol = 380;
        int startY = 170;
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

        btnUpdate = new UIUtils.RoundedButton("Apply Updates", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnUpdate.setBounds(leftCol, startY + gap*4 + 20, 160, 45);
        btnUpdate.addActionListener(e -> updateDonor());
        card.add(btnUpdate);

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

    private void searchDonor() {
        if(txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Donor ID");
            return;
        }
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM donors WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(txtId.getText().trim()));
            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                txtName.setText(rs.getString("name"));
                txtAge.setText(String.valueOf(rs.getInt("age")));
                cmbGender.setSelectedItem(rs.getString("gender"));
                cmbBlood.setSelectedItem(rs.getString("blood_group"));
                txtCity.setText(rs.getString("city"));
                txtContact.setText(rs.getString("contact"));
                cmbStatus.setSelectedItem(rs.getString("status"));
                
                String lastDonationDate = rs.getString("last_donation");
                if (lastDonationDate == null || lastDonationDate.trim().isEmpty()) {
                    chkFirstTime.setSelected(true);
                    txtDate.setText("");
                    txtDate.setEnabled(false);
                } else {
                    chkFirstTime.setSelected(false);
                    txtDate.setText(lastDonationDate);
                    txtDate.setEnabled(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Donor not found!");
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID format or DB Error: " + ex.getMessage());
        }
    }

    private void updateDonor() {
        try {
            Connection con = DBConnection.getConnection();
            boolean firstTime = chkFirstTime.isSelected();
            String query;

            if (firstTime) {
                query = "UPDATE donors SET name=?, age=?, gender=?, blood_group=?, city=?, contact=?, status=?, last_donation=NULL, next_eligible=CURDATE() WHERE id=?";
            } else {
                query = "UPDATE donors SET name=?, age=?, gender=?, blood_group=?, city=?, contact=?, status=?, last_donation=?, next_eligible=DATE_ADD(?, INTERVAL 90 DAY) WHERE id=?";
            }
            
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, txtName.getText());
            ps.setInt(2, Integer.parseInt(txtAge.getText()));
            ps.setString(3, cmbGender.getSelectedItem().toString());
            ps.setString(4, cmbBlood.getSelectedItem().toString());
            ps.setString(5, txtCity.getText());
            ps.setString(6, txtContact.getText());
            ps.setString(7, cmbStatus.getSelectedItem().toString());
            
            if (firstTime) {
                ps.setInt(8, Integer.parseInt(txtId.getText()));
            } else {
                ps.setString(8, txtDate.getText());
                ps.setString(9, txtDate.getText());
                ps.setInt(10, Integer.parseInt(txtId.getText()));
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!");
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
