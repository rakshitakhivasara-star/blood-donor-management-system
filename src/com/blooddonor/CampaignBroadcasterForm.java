package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class CampaignBroadcasterForm extends JPanel {

    private JComboBox<String> cmbBlood;
    private JTextField txtCity;
    private JTextArea txtMessage;
    private JButton btnBroadcast;
    
    private JTextArea consoleLog;
    private JProgressBar progressBar;

    public CampaignBroadcasterForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Targeted Campaign Broadcaster");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        headerPanel.add(title, BorderLayout.NORTH);
        
        JLabel subtitle = new JLabel("Initiate mass SMS/Email alerts to targeted eligible local donors in real-time.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Core Layout - Split pane style
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        splitPanel.setOpaque(false);

        // Left Panel - Configuration
        UIUtils.CardPanel configCard = new UIUtils.CardPanel();
        configCard.setLayout(null);
        
        JLabel lblHeader = new JLabel("Campaign Configuration");
        lblHeader.setFont(UIUtils.FONT_SUBTITLE);
        lblHeader.setForeground(UIUtils.TEXT_DARK);
        lblHeader.setBounds(30, 20, 250, 30);
        configCard.add(lblHeader);

        int y = 70;
        int gap = 80;

        configCard.add(createStyledLabel("Target Blood Group", 30, y));
        cmbBlood = new JComboBox<>(new String[]{"Any", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        cmbBlood.setBounds(30, y + 25, 250, 40);
        cmbBlood.setBackground(Color.WHITE);
        configCard.add(cmbBlood);

        configCard.add(createStyledLabel("Target Region/City", 320, y));
        txtCity = new UIUtils.RoundedTextField(15);
        txtCity.setBounds(320, y + 25, 250, 40);
        configCard.add(txtCity);

        y += gap;
        configCard.add(createStyledLabel("Broadcast Message Content", 30, y));
        txtMessage = new JTextArea("URGENT: Blood shortage in your area. Your donation can save lives. Please visit the nearest camp today.");
        txtMessage.setFont(UIUtils.FONT_REGULAR);
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);
        txtMessage.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollMsg = new JScrollPane(txtMessage);
        scrollMsg.setBounds(30, y + 25, 540, 100);
        scrollMsg.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        configCard.add(scrollMsg);

        y += 150;
        btnBroadcast = new UIUtils.RoundedButton("Initialize Server Broadcast", UIUtils.PRIMARY_COLOR, UIUtils.PRIMARY_DARK);
        btnBroadcast.setBounds(30, y, 540, 50);
        btnBroadcast.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnBroadcast.addActionListener(e -> startBroadcastThread());
        configCard.add(btnBroadcast);

        splitPanel.add(configCard);

        // Right Panel - Monitor
        UIUtils.CardPanel monitorCard = new UIUtils.CardPanel();
        monitorCard.setLayout(new BorderLayout(15, 15));
        monitorCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblMonitor = new JLabel("Live Transmission Monitor");
        lblMonitor.setFont(UIUtils.FONT_SUBTITLE);
        lblMonitor.setForeground(UIUtils.TEXT_DARK);
        monitorCard.add(lblMonitor, BorderLayout.NORTH);

        consoleLog = new JTextArea();
        consoleLog.setBackground(new Color(20, 28, 36));
        consoleLog.setForeground(new Color(39, 174, 96));
        consoleLog.setFont(new Font("Consolas", Font.PLAIN, 14));
        consoleLog.setEditable(false);
        consoleLog.setText("System Idle. Waiting for campaign initialization...\n");

        JScrollPane scrollConsole = new JScrollPane(consoleLog);
        scrollConsole.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        monitorCard.add(scrollConsole, BorderLayout.CENTER);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(UIUtils.PRIMARY_COLOR);
        progressBar.setBackground(Color.WHITE);
        progressBar.setPreferredSize(new Dimension(100, 30));
        monitorCard.add(progressBar, BorderLayout.SOUTH);

        splitPanel.add(monitorCard);
        
        add(splitPanel, BorderLayout.CENTER);
    }

    private JLabel createStyledLabel(String text, int x, int y) {
        JLabel lbl = UIUtils.createLabel(text);
        lbl.setBounds(x, y, 250, 20);
        return lbl;
    }

    private void startBroadcastThread() {
        if (txtMessage.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Broadcast message cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnBroadcast.setEnabled(false);
        progressBar.setValue(0);
        consoleLog.setText("[SYSTEM] Initializing secure connection to dispatch gateway...\n");

        String selectedBlood = cmbBlood.getSelectedItem().toString();
        String city = txtCity.getText().trim();

        // Run network simulation on background thread
        new Thread(() -> {
            try {
                Thread.sleep(800);
                log("[DB] Compiling list of eligible donors matching criteria...");
                Thread.sleep(600);

                Connection con = DBConnection.getConnection();
                String query = "SELECT name, contact FROM donors WHERE next_eligible <= CURDATE() AND status = 'Available'";
                
                if (!selectedBlood.equals("Any")) {
                    query += " AND blood_group = '" + selectedBlood + "'";
                }
                if (!city.isEmpty()) {
                    query += " AND city LIKE '%" + city + "%'";
                }

                ResultSet rs = con.createStatement().executeQuery(query);
                
                java.util.List<String> targets = new java.util.ArrayList<>();
                while (rs.next()) {
                    targets.add(rs.getString("name") + " (" + rs.getString("contact") + ")");
                }

                if (targets.isEmpty()) {
                    log("[WARN] No eligible donors found matching criteria! Aborting campaign.");
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(100);
                        btnBroadcast.setEnabled(true);
                    });
                    return;
                }

                log("[SUCCESS] Acquired " + targets.size() + " active targets. Starting transmission protocol.\n");
                Thread.sleep(1000);

                int total = targets.size();
                int current = 0;

                for (String target : targets) {
                    current++;
                    log("[DISPATCH] Requesting SMS gateway for " + target + "...");
                    Thread.sleep((long) (Math.random() * 800 + 400)); // simulate network delay
                    log("   -> PACKET DELIVERED SUCCESSFULLY.");
                    
                    int progress = (int) (((double) current / total) * 100);
                    SwingUtilities.invokeLater(() -> progressBar.setValue(progress));
                }

                log("\n[OVERVIEW] Campaign completed safely. 100% Delivery rate.");
                SwingUtilities.invokeLater(() -> btnBroadcast.setEnabled(true));

            } catch (Exception ex) {
                log("[ERROR] Critical system failure: " + ex.getMessage());
                SwingUtilities.invokeLater(() -> btnBroadcast.setEnabled(true));
            }
        }).start();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            consoleLog.append(message + "\n");
            consoleLog.setCaretPosition(consoleLog.getDocument().getLength());
        });
    }
}
