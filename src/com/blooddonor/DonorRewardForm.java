package com.blooddonor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DonorRewardForm extends JPanel {

    private JTextField txtSearch;
    private JButton btnGenerate;
    private CertificatePanel certificatePanel;

    public DonorRewardForm() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel topContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topContainer.setOpaque(false);

        JLabel title = new JLabel("Donor Certificate Generator");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_COLOR);
        topContainer.add(title);
        
        add(topContainer, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Enter Donor Name: "));
        searchPanel.add(txtSearch = new UIUtils.RoundedTextField(20));
        btnGenerate = new UIUtils.RoundedButton("Generate Certificate", UIUtils.SECONDARY_COLOR, new Color(41, 100, 185));
        searchPanel.add(btnGenerate);
        
        btnGenerate.addActionListener(this::generateCertificate);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        
        certificatePanel = new CertificatePanel();
        certificatePanel.setPreferredSize(new Dimension(700, 500));
        centerPanel.add(certificatePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void generateCertificate(ActionEvent e) {
        String name = txtSearch.getText().trim();
        if(name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a donor name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        certificatePanel.setDonorName(name);
    }

    // Custom Canvas Rendering for the Certificate
    private static class CertificatePanel extends JPanel {
        private String donorName = null;
        private Image ribbonImage;

        public CertificatePanel() {
            setOpaque(false);
            try {
                ribbonImage = new ImageIcon("src/images/ribbon.png").getImage();
            } catch(Exception ignored) {}
        }

        public void setDonorName(String name) {
            this.donorName = name;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (donorName == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background canvas shape
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(20, 20, w - 40, h - 40, 20, 20);

            // Double border (Elegant style)
            g2.setColor(UIUtils.PRIMARY_DARK);
            g2.setStroke(new BasicStroke(4));
            g2.drawRoundRect(35, 35, w - 70, h - 70, 10, 10);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(40, 40, w - 80, h - 80, 5, 5);

            // Watermark or elegant gradient in background
            GradientPaint gp = new GradientPaint(w/2, 40, new Color(245, 245, 245), w/2, h - 40, new Color(255, 240, 240));
            g2.setPaint(gp);
            g2.fillRoundRect(42, 42, w - 84, h - 84, 5, 5);

            // Typography
            g2.setColor(UIUtils.TEXT_DARK);
            g2.setFont(new Font("Serif", Font.BOLD, 42));
            String title = "CERTIFICATE OF APPRECIATION";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(title, (w - fm.stringWidth(title))/2, 120);

            g2.setFont(new Font("Serif", Font.ITALIC, 22));
            g2.setColor(UIUtils.TEXT_LIGHT);
            String sub = "This certificate is proudly resented to";
            fm = g2.getFontMetrics();
            g2.drawString(sub, (w - fm.stringWidth(sub))/2, 170);

            // Donor Name
            g2.setFont(new Font("Monotype Corsiva", Font.BOLD | Font.ITALIC, 65));
            g2.setColor(UIUtils.PRIMARY_COLOR);
            fm = g2.getFontMetrics();
            g2.drawString(donorName, (w - fm.stringWidth(donorName))/2, 270);
            
            // Line under name
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(w/2 - 200, 280, w/2 + 200, 280);

            // Appreciation text
            g2.setFont(new Font("Serif", Font.PLAIN, 18));
            g2.setColor(UIUtils.TEXT_DARK);
            String desc = "For their selfless contribution and commitment to saving lives";
            String desc2 = "through voluntary blood donation. You are a true hero.";
            fm = g2.getFontMetrics();
            g2.drawString(desc, (w - fm.stringWidth(desc))/2, 330);
            g2.drawString(desc2, (w - fm.stringWidth(desc2))/2, 360);

            // Date & Signature
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("Date: " + java.time.LocalDate.now().toString(), 80, 420);
            g2.drawString("Authorized By: Dr. Jonathan Administrator", w - 350, 420);

            if (ribbonImage != null) {
                g2.drawImage(ribbonImage, w - 150, h - 150, 80, 80, this);
            }

            g2.dispose();
        }
    }
}
