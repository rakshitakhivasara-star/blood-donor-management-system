package com.blooddonor;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {
    
    public static MainApp instance;
    private CardLayout cardLayout;
    private JPanel mainContent;

    public MainApp() {
        instance = this;
        
        // Web-like borderless window
        setUndecorated(true);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Custom Window Dragger / Title Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(900, 30));
        
        JLabel dragLabel = new JLabel("  Blood Donor Management - Entry");
        dragLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dragLabel.setForeground(Color.GRAY);
        
        // Window drag listeners
        final Point[] initialClick = new Point[1];
        topBar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                initialClick[0] = e.getPoint();
            }
        });
        topBar.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (initialClick[0] != null) {
                    int thisX = getLocation().x;
                    int thisY = getLocation().y;
                    int xMoved = e.getX() - initialClick[0].x;
                    int yMoved = e.getY() - initialClick[0].y;
                    setLocation(thisX + xMoved, thisY + yMoved);
                }
            }
        });
        
        // Close Button
        JButton btnClose = new JButton("X");
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setBackground(Color.WHITE);
        btnClose.setForeground(Color.DARK_GRAY);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btnClose.setBackground(new Color(231, 76, 60)); btnClose.setForeground(Color.WHITE); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btnClose.setBackground(Color.WHITE); btnClose.setForeground(Color.DARK_GRAY); }
        });
        btnClose.addActionListener(e -> System.exit(0));
        
        topBar.add(dragLabel, BorderLayout.WEST);
        topBar.add(btnClose, BorderLayout.EAST);
        
        getContentPane().add(topBar, BorderLayout.NORTH);

        // Core App Flow setup
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        
        // Add modules to our app router
        mainContent.add(new LoginPanel(), "Login");
        mainContent.add(new UserRegistrationPanel(), "Register");
        
        getContentPane().add(mainContent, BorderLayout.CENTER);
        
        // Add subtle border to the whole app to encapsulate it (for when window isn't full screen)
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        setVisible(true);
    }
    
    // Switch to another route (ex: Register)
    public void navigateTo(String cardName) {
        cardLayout.show(mainContent, cardName);
    }
    
    public static void main(String[] args) {
        // We can apply cross-platform look and feel purely for aesthetics if FlatLaf isn't available
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        
        new MainApp();
    }
}
