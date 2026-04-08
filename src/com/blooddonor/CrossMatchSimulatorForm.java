package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CrossMatchSimulatorForm extends JPanel {

    private JComboBox<String> cmbRecipient;
    private JPanel resultsPanel;
    private Map<String, List<String>> compatibilityMap;

    public CrossMatchSimulatorForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        initCompatibilityMap();

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Intelligent Cross-Match Matrix");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        headerPanel.add(title, BorderLayout.NORTH);
        
        JLabel subtitle = new JLabel("Instantly evaluates safe blood compatibility and cross-references live available inventory.");
        subtitle.setFont(UIUtils.FONT_REGULAR);
        subtitle.setForeground(UIUtils.TEXT_LIGHT);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center Container
        JPanel centerContainer = new JPanel(new BorderLayout(0, 20));
        centerContainer.setOpaque(false);

        // Control Panel
        UIUtils.CardPanel controlCard = new UIUtils.CardPanel();
        controlCard.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        controlCard.setPreferredSize(new Dimension(800, 80));

        JLabel lblSelect = new JLabel("Patient Blood Group:");
        lblSelect.setFont(UIUtils.FONT_SUBTITLE);
        controlCard.add(lblSelect);

        cmbRecipient = new JComboBox<>(new String[]{"<Select Group>", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        cmbRecipient.setPreferredSize(new Dimension(200, 40));
        cmbRecipient.setBackground(Color.WHITE);
        cmbRecipient.setFont(UIUtils.FONT_REGULAR);
        cmbRecipient.addActionListener(e -> evaluateCompatibility());
        controlCard.add(cmbRecipient);

        centerContainer.add(controlCard, BorderLayout.NORTH);

        // Results Panel
        resultsPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        resultsPanel.setOpaque(false);
        centerContainer.add(resultsPanel, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private void initCompatibilityMap() {
        compatibilityMap = new HashMap<>();
        compatibilityMap.put("A+", Arrays.asList("A+", "A-", "O+", "O-"));
        compatibilityMap.put("A-", Arrays.asList("A-", "O-"));
        compatibilityMap.put("B+", Arrays.asList("B+", "B-", "O+", "O-"));
        compatibilityMap.put("B-", Arrays.asList("B-", "O-"));
        compatibilityMap.put("AB+", Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        compatibilityMap.put("AB-", Arrays.asList("AB-", "A-", "B-", "O-"));
        compatibilityMap.put("O+", Arrays.asList("O+", "O-"));
        compatibilityMap.put("O-", Arrays.asList("O-"));
    }

    private void evaluateCompatibility() {
        resultsPanel.removeAll();

        String selected = cmbRecipient.getSelectedItem().toString();
        if ("<Select Group>".equals(selected)) {
            resultsPanel.revalidate();
            resultsPanel.repaint();
            return;
        }

        List<String> compatibleTypes = compatibilityMap.get(selected);

        // Fetch live inventory for compatible types
        Map<String, Integer> stockData = new HashMap<>();
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT blood_group, COUNT(*) as qty FROM donors WHERE next_eligible <= CURDATE() AND status='Available' GROUP BY blood_group";
            ResultSet rs = con.createStatement().executeQuery(query);
            while (rs.next()) {
                stockData.put(rs.getString("blood_group"), rs.getInt("qty"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Render Cards dynamically based on compatibility
        String[] allTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

        for (String type : allTypes) {
            boolean isCompatible = compatibleTypes.contains(type);
            int stock = stockData.getOrDefault(type, 0);

            UIUtils.CardPanel displayCard = new UIUtils.CardPanel();
            displayCard.setLayout(null);

            // Conditional Coloring
            Color highlightColor = isCompatible ? new Color(39, 174, 96) : new Color(200, 200, 200);

            JPanel badge = new JPanel() {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(highlightColor);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
            };
            badge.setOpaque(false);
            badge.setBounds(20, 20, 60, 60);
            
            JLabel lblGroup = new JLabel(type, SwingConstants.CENTER);
            lblGroup.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblGroup.setForeground(isCompatible ? Color.WHITE : Color.DARK_GRAY);
            badge.setLayout(new BorderLayout());
            badge.add(lblGroup, BorderLayout.CENTER);
            displayCard.add(badge);

            JLabel lblStatus = new JLabel(isCompatible ? "COMPATIBLE" : "INCOMPATIBLE");
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblStatus.setForeground(isCompatible ? new Color(39, 174, 96) : Color.GRAY);
            lblStatus.setBounds(90, 25, 120, 20);
            displayCard.add(lblStatus);

            JLabel lblQty = new JLabel(isCompatible ? stock + " Units Available" : "Cross-Match Fail");
            lblQty.setFont(new Font("Segoe UI", isCompatible ? Font.BOLD : Font.PLAIN, 14));
            lblQty.setForeground(isCompatible ? UIUtils.TEXT_DARK : Color.LIGHT_GRAY);
            lblQty.setBounds(90, 50, 150, 20);
            displayCard.add(lblQty);

            resultsPanel.add(displayCard);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }
}
