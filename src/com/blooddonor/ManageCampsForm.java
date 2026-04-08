package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ManageCampsForm extends JPanel {

    JTextField txtName, txtOrganizer, txtLocation, txtDate;
    JButton btnSubmit, btnRefresh;
    JTable table;
    DefaultTableModel tableModel;

    public ManageCampsForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top section: Add Camp Form
        UIUtils.CardPanel formCard = new UIUtils.CardPanel();
        formCard.setPreferredSize(new Dimension(800, 250));
        formCard.setLayout(null);

        JLabel title = new JLabel("Schedule Donation Camp");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(30, 20, 400, 35);
        formCard.add(title);

        int startY = 80;
        int gap = 70;
        int leftCol = 30;
        int rightCol = 380;

        addLabelAndField(formCard, "Camp Name", leftCol, startY, txtName = new UIUtils.RoundedTextField(15));
        addLabelAndField(formCard, "Organizer", leftCol, startY + gap, txtOrganizer = new UIUtils.RoundedTextField(15));
        
        addLabelAndField(formCard, "Location / Venue", rightCol, startY, txtLocation = new UIUtils.RoundedTextField(15));
        addLabelAndField(formCard, "Date (YYYY-MM-DD)", rightCol, startY + gap, txtDate = new UIUtils.RoundedTextField(15));

        btnSubmit = new UIUtils.RoundedButton("Add Camp", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnSubmit.setBounds(rightCol + 320, startY + gap + 20, 120, 45);
        btnSubmit.addActionListener(e -> handleSubmit());
        formCard.add(btnSubmit);

        add(formCard, BorderLayout.NORTH);

        // Bottom section: View Camps
        UIUtils.CardPanel tableCard = new UIUtils.CardPanel();
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel viewTitle = new JLabel("Upcoming Camps");
        viewTitle.setFont(UIUtils.FONT_SUBTITLE);
        tableCard.add(viewTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Camp Name", "Organizer", "Location", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(UIUtils.FONT_REGULAR);
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(sp, BorderLayout.CENTER);

        btnRefresh = new UIUtils.RoundedButton("Refresh", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnRefresh.setPreferredSize(new Dimension(100, 40));
        btnRefresh.addActionListener(e -> loadCamps());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.add(btnRefresh);
        tableCard.add(bottomPanel, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);

        loadCamps();
    }

    private void addLabelAndField(JPanel panel, String labelStr, int x, int y, JTextField field) {
        JLabel lbl = UIUtils.createLabel(labelStr);
        lbl.setBounds(x, y, 200, 20);
        panel.add(lbl);
        field.setBounds(x, y + 25, 300, 40);
        panel.add(field);
    }

    private void handleSubmit() {
        if (txtName.getText().trim().isEmpty() || txtDate.getText().trim().isEmpty() || txtLocation.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Camp Name, Date and Location are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String dateStr = txtDate.getText().trim();
        if(!dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format! Use YYYY-MM-DD");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String query = "INSERT INTO camps(camp_name, organizer, location, camp_date) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtOrganizer.getText().trim());
            ps.setString(3, txtLocation.getText().trim());
            ps.setString(4, dateStr);

            ps.executeUpdate();
            
            txtName.setText(""); txtOrganizer.setText(""); txtLocation.setText(""); txtDate.setText("");
            JOptionPane.showMessageDialog(this, "Donation Camp Scheduled Successfully!");
            loadCamps();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inserting camp: " + ex.getMessage());
        }
    }

    private void loadCamps() {
        tableModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Completed' WHERE camp_date < CURRENT_DATE");
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Active' WHERE camp_date = CURRENT_DATE");
            con.createStatement().executeUpdate("UPDATE camps SET status = 'Upcoming' WHERE camp_date > CURRENT_DATE");
            
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM camps ORDER BY camp_date ASC");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("camp_name"),
                        rs.getString("organizer"),
                        rs.getString("location"),
                        rs.getDate("camp_date"),
                        rs.getString("status")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
