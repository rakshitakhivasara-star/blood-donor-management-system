package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DeleteDonorForm extends JPanel {

    JTextField txtId;
    JButton btnDelete;

    public DeleteDonorForm() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(null);

        JLabel title = new JLabel("Erase Donor Record");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR); // Red accent for delete
        title.setBounds(50, 40, 300, 35);
        card.add(title);
        
        JLabel subtitle = new JLabel("Warning: This action permanently removes the donor from the database.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(50, 80, 500, 20);
        card.add(subtitle);

        JLabel lblId = UIUtils.createLabel("Enter Donor ID to Delete");
        lblId.setBounds(50, 150, 300, 20);
        card.add(lblId);

        txtId = new UIUtils.RoundedTextField(15);
        txtId.setBounds(50, 175, 400, 45);
        card.add(txtId);

        btnDelete = new UIUtils.RoundedButton("PERMANENTLY DELETE", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnDelete.setBounds(50, 250, 250, 50);
        btnDelete.addActionListener(e -> deleteDonor());
        card.add(btnDelete);

        add(card, BorderLayout.CENTER);
    }

    private void deleteDonor() {
        if(txtId.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Enter ID to Delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you absolutely sure you want to delete this donor?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.getConnection();
            String query = "DELETE FROM donors WHERE id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(txtId.getText().trim()));
            
            int rows = ps.executeUpdate();
            if(rows > 0) {
                JOptionPane.showMessageDialog(this, "Donor Record Deleted Successfully.");
                txtId.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "No record found with that ID.");
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
