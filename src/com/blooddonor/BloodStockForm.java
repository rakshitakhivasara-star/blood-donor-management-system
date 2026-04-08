package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.ResultSet;

public class BloodStockForm extends JPanel {

    private JPanel gridPanel;

    public BloodStockForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Header Card
        UIUtils.CardPanel headerCard = new UIUtils.CardPanel();
        headerCard.setPreferredSize(new Dimension(800, 100));
        headerCard.setLayout(null);

        JLabel title = new JLabel("Live Blood Stock Inventory");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBounds(30, 25, 400, 35);
        headerCard.add(title);

        JLabel subtitle = new JLabel("Real-time availability of immediately eligible donors by group.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBounds(30, 60, 500, 20);
        headerCard.add(subtitle);

        UIUtils.RoundedButton btnRefresh = new UIUtils.RoundedButton("Sync Stock", UIUtils.SECONDARY_COLOR, new Color(31, 97, 141));
        btnRefresh.setBounds(650, 30, 120, 40);
        btnRefresh.addActionListener(e -> loadStock());
        headerCard.add(btnRefresh);

        add(headerCard, BorderLayout.NORTH);

        // Grid Panel for Blood Groups
        gridPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        gridPanel.setOpaque(false);
        add(gridPanel, BorderLayout.CENTER);

        loadStock();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadStock();
            }
        });

        // Live Auto-Sync every 5 seconds
        Timer autoSyncTimer = new Timer(5000, e -> {
            if (isShowing()) {
                loadStock();
            }
        });
        autoSyncTimer.start();
    }

    private void loadStock() {
        gridPanel.removeAll();
        
        // Initialize 0 counts for all groups
        String[] groups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        int[] counts = new int[8];

        try (Connection con = DBConnection.getConnection()) {
            // Count donors who are eligible today or earlier
            String query = "SELECT blood_group, COUNT(*) as qty FROM donors WHERE next_eligible <= CURDATE() GROUP BY blood_group";
            ResultSet rs = con.createStatement().executeQuery(query);

            while (rs.next()) {
                String bg = rs.getString("blood_group");
                int qty = rs.getInt("qty");
                // find index
                for (int i=0; i<groups.length; i++) {
                    if (groups[i].equals(bg)) {
                        counts[i] = qty;
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Create elegant cards for each blood type
        for (int i=0; i<8; i++) {
            UIUtils.CardPanel stockCard = new UIUtils.CardPanel();
            stockCard.setLayout(null);

            // Circular Badge
            JPanel badge = new JPanel() {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UIUtils.PRIMARY_COLOR);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
            };
            badge.setOpaque(false);
            badge.setBounds(20, 20, 60, 60);
            
            JLabel lblGroup = new JLabel(groups[i], SwingConstants.CENTER);
            lblGroup.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblGroup.setForeground(Color.WHITE);
            badge.setLayout(new BorderLayout());
            badge.add(lblGroup, BorderLayout.CENTER);
            stockCard.add(badge);

            JLabel lblQty = new JLabel(counts[i] + " Units", SwingConstants.CENTER);
            lblQty.setFont(new Font("Segoe UI", Font.BOLD, 28));
            lblQty.setForeground(UIUtils.TEXT_DARK);
            lblQty.setBounds(90, 25, 100, 35);
            stockCard.add(lblQty);

            JLabel lblStatus = new JLabel(counts[i] > 5 ? "Stock Healthy" : "Low Stock", SwingConstants.CENTER);
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblStatus.setForeground(counts[i] > 5 ? new Color(39, 174, 96) : UIUtils.PRIMARY_COLOR);
            lblStatus.setBounds(90, 60, 100, 20);
            stockCard.add(lblStatus);

            gridPanel.add(stockCard);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }
}
