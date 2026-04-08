package com.blooddonor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class Dashboard extends JFrame {

    JLabel lblTotalDonors, lblRequests, lblEligible;
    JPanel contentPanel;
    CardLayout cardLayout;
    JTable recentTable;
    DefaultTableModel recentModel;
    UIUtils.BarChartPanel barChartPanel;

    public Dashboard() {
        setTitle("Blood Donor Management System - Premium Dashboard");
        setUndecorated(true);
        // Start fully maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Custom Top Bar ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 35)); // width 0 allows flexible expansion
        
        JLabel dragLabel = new JLabel("   Blood Donor Management System - Logged In");
        dragLabel.setFont(UIUtils.FONT_REGULAR);
        dragLabel.setForeground(UIUtils.TEXT_LIGHT);
        topBar.add(dragLabel, BorderLayout.WEST);

        JButton btnClose = new JButton("X");
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setBackground(Color.WHITE);
        btnClose.setForeground(UIUtils.TEXT_DARK);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btnClose.setBackground(UIUtils.PRIMARY_COLOR); btnClose.setForeground(Color.WHITE); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btnClose.setBackground(Color.WHITE); btnClose.setForeground(UIUtils.TEXT_DARK); }
        });
        btnClose.addActionListener(e -> System.exit(0));
        topBar.add(btnClose, BorderLayout.EAST);
        
        // --- Web Header Structure ---
        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.add(topBar, BorderLayout.NORTH);

        UIUtils.GradientPanel topNavbar = new UIUtils.GradientPanel(new Color(44, 62, 80), new Color(20, 28, 36));
        topNavbar.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 20));
        topNavbar.setPreferredSize(new Dimension(0, 75));
        JLabel brand = new JLabel("Blood Bank");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        topNavbar.add(brand);

        String[] btnNames = {
            "Home", "Emergency Alerts", "Donor Certificate", "Matrix", "Screener", "Search", "Request", "Register", "Camps", "Logout"
        };

        // --- Content Panel ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIUtils.BACKGROUND_COLOR);

        // Add Module Panels
        contentPanel.add(createHomePanel(), "Home");
        contentPanel.add(new EmergencyAlertsForm(), "Emergency Alerts");
        contentPanel.add(new DonorRewardForm(), "Donor Certificate");
        contentPanel.add(new CrossMatchSimulatorForm(), "Matrix");
        contentPanel.add(new MedicalScreenerForm(), "Screener");
        contentPanel.add(new SearchDonorForm(), "Search");
        contentPanel.add(new BloodRequestForm(), "Request");
        contentPanel.add(new RegisterDonorForm(), "Register");
        contentPanel.add(new ViewCampsForm(), "Camps");

        java.util.List<UIUtils.WebNavLink> navLinks = new java.util.ArrayList<>();

        // Add buttons to Navbar
        for (String name : btnNames) {
            UIUtils.WebNavLink btn = new UIUtils.WebNavLink(name);
            btn.addActionListener(e -> {
                if (name.equals("Logout")) {
                    dispose();
                    new MainApp();
                } else {
                    for(UIUtils.WebNavLink link : navLinks) link.setActive(false);
                    btn.setActive(true);
                    
                    if (name.equals("Home")) loadDashboardData();
                    cardLayout.show(contentPanel, name);
                }
            });
            navLinks.add(btn);
            topNavbar.add(btn);
            if(name.equals("Home")) btn.setActive(true);
        }

        headerWrapper.add(topNavbar, BorderLayout.CENTER);
        add(headerWrapper, BorderLayout.NORTH);

        // Apply drop shadow wrapper 
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        UIUtils.WebContainer webContainer = new UIUtils.WebContainer(contentPanel);
        add(webContainer, BorderLayout.CENTER);

        loadDashboardData();
        cardLayout.show(contentPanel, "Home");
        setVisible(true);

        // Window Dragger
        final Point[] initialClick = new Point[1];
        topBar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) { initialClick[0] = e.getPoint(); }
        });
        topBar.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (initialClick[0] != null) {
                    int thisX = getLocation().x;
                    int thisY = getLocation().y;
                    setLocation(thisX + e.getX() - initialClick[0].x, thisY + e.getY() - initialClick[0].y);
                }
            }
        });
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtils.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        JLabel title = new JLabel("DASHBOARD OVERVIEW");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        topContainer.add(title);

        barChartPanel = new UIUtils.BarChartPanel("Blood Group Distribution (Overview)");
        barChartPanel.setPreferredSize(new Dimension(800, 180));
        barChartPanel.setMaximumSize(new Dimension(800, 180));
        topContainer.add(barChartPanel);

        panel.add(topContainer, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setOpaque(false);

        // --- Cards Row ---
        JPanel cardsContainer = new JPanel(new GridLayout(1, 3, 20, 20));
        cardsContainer.setOpaque(false);
        cardsContainer.setPreferredSize(new Dimension(800, 150));

        JPanel card1 = createMetricCard("Total Donors", lblTotalDonors = new JLabel("0", SwingConstants.CENTER), UIUtils.SECONDARY_COLOR);
        JPanel card2 = createMetricCard("Pending Requests", lblRequests = new JLabel("0", SwingConstants.CENTER), UIUtils.PRIMARY_COLOR);
        JPanel card3 = createMetricCard("Eligible Today", lblEligible = new JLabel("0", SwingConstants.CENTER), new Color(39, 174, 96));

        cardsContainer.add(card1);
        cardsContainer.add(card2);
        cardsContainer.add(card3);
        
        centerPanel.add(cardsContainer, BorderLayout.NORTH);

        // --- Recent Requests Table ---
        UIUtils.CardPanel tableCard = new UIUtils.CardPanel();
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel viewTitle = new JLabel("Recent Blood Requests");
        viewTitle.setFont(UIUtils.FONT_SUBTITLE);
        tableCard.add(viewTitle, BorderLayout.NORTH);

        String[] cols = {"Patient", "Blood Group", "City", "Urgency", "Date"};
        recentModel = new DefaultTableModel(cols, 0);
        recentTable = new JTable(recentModel);
        recentTable.setRowHeight(35);
        recentTable.setFont(UIUtils.FONT_REGULAR);
        JScrollPane sp = new JScrollPane(recentTable);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(sp, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel lblValue, Color accentColor) {
        UIUtils.CardPanel card = new UIUtils.CardPanel();
        card.setLayout(null);

        JLabel lblText = new JLabel(title);
        lblText.setBounds(20, 20, 200, 25);
        lblText.setFont(UIUtils.FONT_SUBTITLE);
        lblText.setForeground(UIUtils.TEXT_LIGHT);
        card.add(lblText);

        lblValue.setBounds(20, 60, 200, 45);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblValue.setForeground(UIUtils.TEXT_DARK);
        card.add(lblValue);

        // Accent bar
        JPanel bar = new JPanel();
        bar.setBackground(accentColor);
        bar.setBounds(20, 115, 60, 6);
        card.add(bar);

        return card;
    }

    private void loadDashboardData() {
        try (Connection con = DBConnection.getConnection()) {
            
            // Total Donors
            ResultSet rs1 = con.createStatement().executeQuery("SELECT COUNT(*) FROM donors");
            if (rs1.next()) lblTotalDonors.setText(String.valueOf(rs1.getInt(1)));

            // Pending Requests
            ResultSet rs2 = con.createStatement().executeQuery("SELECT COUNT(*) FROM blood_requests WHERE status != 'Completed'");
            if (rs2.next()) lblRequests.setText(String.valueOf(rs2.getInt(1)));

            // Eligible Today
            ResultSet rs3 = con.createStatement().executeQuery("SELECT COUNT(*) FROM donors WHERE next_eligible <= CURDATE()");
            if (rs3.next()) lblEligible.setText(String.valueOf(rs3.getInt(1)));

            // Recent Requests Table
            recentModel.setRowCount(0);
            ResultSet rsTable = con.createStatement().executeQuery("SELECT patient_name, blood_group, city, urgency, request_date FROM blood_requests ORDER BY id DESC LIMIT 5");
            while (rsTable.next()) {
                recentModel.addRow(new Object[]{
                    rsTable.getString(1), rsTable.getString(2), rsTable.getString(3), rsTable.getString(4), rsTable.getDate(5)
                });
            }

            // Populate BarChart using actual data
            ResultSet rsChart = con.createStatement().executeQuery("SELECT blood_group, COUNT(*) as count FROM donors GROUP BY blood_group");
            boolean hasChart = false;
            while(rsChart.next()) {
                hasChart = true;
                barChartPanel.addData(rsChart.getString("blood_group"), rsChart.getInt("count"));
            }
            if(!hasChart) {
                barChartPanel.addData("No Data", 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}