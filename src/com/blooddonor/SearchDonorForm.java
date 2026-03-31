package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SearchDonorForm extends JPanel {

    JTextField txtName, txtBlood, txtCity;
    JButton btnSearch, btnClear;
    JTable table;
    DefaultTableModel model;
    JLabel lblCount;

    public SearchDonorForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Search Bar Panel (Card)
        UIUtils.CardPanel searchCard = new UIUtils.CardPanel();
        searchCard.setPreferredSize(new Dimension(800, 160));
        searchCard.setLayout(null);

        JLabel title = new JLabel("Advanced Donor Search");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(30, 20, 400, 30);
        searchCard.add(title);

        addLabelAndField(searchCard, "Name", 30, 70, txtName = new UIUtils.RoundedTextField(15));
        addLabelAndField(searchCard, "Blood Grp", 260, 70, txtBlood = new UIUtils.RoundedTextField(15));
        addLabelAndField(searchCard, "City", 490, 70, txtCity = new UIUtils.RoundedTextField(15));

        btnSearch = new UIUtils.RoundedButton("Search", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnSearch.setBounds(720, 95, 100, 40);
        btnSearch.addActionListener(e -> performSearch());
        searchCard.add(btnSearch);

        btnClear = new UIUtils.RoundedButton("Clear", UIUtils.TEXT_LIGHT, Color.GRAY);
        btnClear.setBounds(830, 95, 100, 40);
        btnClear.addActionListener(e -> {
            txtName.setText(""); txtBlood.setText(""); txtCity.setText("");
            model.setRowCount(0); lblCount.setText("Total Results: 0");
        });
        searchCard.add(btnClear);

        add(searchCard, BorderLayout.NORTH);

        // Bottom Results Panel
        UIUtils.CardPanel resultsCard = new UIUtils.CardPanel();
        resultsCard.setLayout(new BorderLayout(10, 10));
        resultsCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] cols = {"ID", "Name", "Age", "Gender", "Blood Group", "Contact", "City"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        UIUtils.styleTable(table, sp);
        
        resultsCard.add(sp, BorderLayout.CENTER);

        lblCount = new JLabel("Total Results: 0");
        lblCount.setFont(UIUtils.FONT_SUBTITLE);
        lblCount.setForeground(UIUtils.TEXT_LIGHT);
        resultsCard.add(lblCount, BorderLayout.SOUTH);

        add(resultsCard, BorderLayout.CENTER);
    }

    private void addLabelAndField(JPanel panel, String labelStr, int x, int y, JTextField field) {
        JLabel lbl = UIUtils.createLabel(labelStr);
        lbl.setBounds(x, y, 100, 20);
        panel.add(lbl);

        field.setBounds(x, y + 25, 210, 40);
        panel.add(field);
    }

    private void performSearch() {
        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT * FROM donors WHERE name LIKE ? AND blood_group LIKE ? AND city LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, "%" + txtName.getText().trim() + "%");
            ps.setString(2, "%" + txtBlood.getText().trim() + "%");
            ps.setString(3, "%" + txtCity.getText().trim() + "%");

            ResultSet rs = ps.executeQuery();
            model.setRowCount(0);
            int count = 0;

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("gender"),
                        rs.getString("blood_group"), rs.getString("contact"), rs.getString("city")
                });
                count++;
            }

            lblCount.setText("Total Results: " + count);

        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}