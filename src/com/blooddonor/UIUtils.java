package com.blooddonor;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
public class UIUtils {
    // Beautiful Modern SaaS Color Palette
    public static final Color PRIMARY_COLOR = new Color(223, 46, 56); // Crimson Red
    public static final Color PRIMARY_DARK = new Color(175, 29, 39);
    public static final Color SECONDARY_COLOR = new Color(41, 128, 185); // Blue
    public static final Color BACKGROUND_COLOR = new Color(245, 247, 250); // Soft grey-white
    public static final Color CARD_COLOR = Color.WHITE;
    public static final Color TEXT_DARK = new Color(44, 62, 80);
    public static final Color TEXT_LIGHT = new Color(149, 165, 166);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    
    // --- Rounded Button ---
    public static class RoundedButton extends JButton {
        private Color normalColor;
        private Color hoverColor;

        public RoundedButton(String text, Color normal, Color hover) {
            super(text);
            this.normalColor = normal;
            this.hoverColor = hover;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverColor);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalColor);
                }
            });
            setBackground(normalColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // --- Rounded Text Field ---
    public static class RoundedTextField extends JTextField {
        public RoundedTextField(int columns) {
            super(columns);
            setOpaque(false);
            setFont(FONT_REGULAR);
            setForeground(TEXT_DARK);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            super.paintComponent(g);
            g2.dispose();
        }
    }

    // --- Rounded Password Field ---
    public static class RoundedPasswordField extends JPasswordField {
        public RoundedPasswordField(int columns) {
            super(columns);
            setOpaque(false);
            setFont(FONT_REGULAR);
            setForeground(TEXT_DARK);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            super.paintComponent(g);
            g2.dispose();
        }
    }

    
    // --- Custom Border for Rounded Fields ---
    public static class RoundedBorder implements Border {
        private int radius;
        private Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }
        public Insets getBorderInsets(Component c) { return new Insets(2, 5, 2, 5); }
        public boolean isBorderOpaque() { return true; }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Double(x, y, width - 1, height - 1, radius, radius));
        }
    }

    // --- Drop Shadow Panel (Card) ---
    public static class CardPanel extends JPanel {
        public CardPanel() {
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Soft shadow effect
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-2, 20, 20);
            
            g2.setColor(CARD_COLOR);
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);
            
            super.paintComponent(g);
            g2.dispose();
        }
    }

    // --- Beautiful Table Styling ---
    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setRowHeight(35);
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(new Color(236, 240, 241));
        table.setSelectionForeground(PRIMARY_DARK);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBorder(null);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(BACKGROUND_COLOR);
        table.getTableHeader().setForeground(TEXT_LIGHT);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));
        table.getTableHeader().setOpaque(true);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
    }

    // --- Image Panel Cover ---
    public static class ImagePanel extends JPanel {
        private Image backgroundImage;

        public ImagePanel(String imagePath) {
            try {
                backgroundImage = new ImageIcon(imagePath).getImage();
            } catch (Exception e) {
                System.err.println("Image not found: " + imagePath);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                // Cover behavior: scale to fill while maintaining aspect ratio, or just fill
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    // Form Field Helper
    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 100, 100));
        return lbl;
    }

    // --- Elegant Gradient Panel ---
    public static class GradientPanel extends JPanel {
        private Color color1;
        private Color color2;

        public GradientPanel(Color color1, Color color2) {
            this.color1 = color1;
            this.color2 = color2;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // --- Glassmorphism Card Panel ---
    public static class GlassCardPanel extends JPanel {
        public GlassCardPanel() {
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Soft multi-layered shadow effect for 3D pop
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 3, 20, 20);
            g2.setColor(new Color(0, 0, 0, 6));
            g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 5, 20, 20);
            
            // Frosted glass background
            g2.setColor(new Color(255, 255, 255, 230)); // Semi-transparent white
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);
            
            // Subtle glass border
            g2.setColor(new Color(255, 255, 255, 180));
            g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);

            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // --- Advanced Custom Bar Chart ---
    public static class BarChartPanel extends JPanel {
        private Map<String, Integer> data;
        private String title;
        private int maxValue;

        public BarChartPanel(String title) {
            this.title = title;
            this.data = new LinkedHashMap<>();
            setOpaque(false);
        }

        public void addData(String label, int value) {
            data.put(label, value);
            if (value > maxValue) maxValue = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(title, 20, 25);

            int width = getWidth();
            int height = getHeight();
            int topPadding = 50;
            int bottomPadding = 30;
            int chartHeight = height - topPadding - bottomPadding;
            
            int barWidth = 40;
            int spacing = (width - 40 - (data.size() * barWidth)) / (data.size() + 1);
            if(spacing < 10) spacing = 10;
            
            int x = 20 + spacing;
            
            // Draw axes
            g2.setColor(new Color(220, 220, 220));
            g2.drawLine(20, topPadding, 20, height - bottomPadding);
            g2.drawLine(20, height - bottomPadding, width - 20, height - bottomPadding);

            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                String label = entry.getKey();
                int value = entry.getValue();

                int barHeight = (int) (((double) value / (maxValue == 0 ? 1 : maxValue)) * chartHeight);
                int y = height - bottomPadding - barHeight;

                // Create a beautiful gradient for the bar
                GradientPaint gp = new GradientPaint(0, y, PRIMARY_COLOR, 0, height - bottomPadding, SECONDARY_COLOR);
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
                
                // Draw label
                g2.setColor(TEXT_LIGHT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                g2.drawString(label, x + (barWidth - labelWidth) / 2, height - bottomPadding + 20);

                // Draw value on top of bar
                String valStr = String.valueOf(value);
                int valWidth = fm.stringWidth(valStr);
                g2.drawString(valStr, x + (barWidth - valWidth) / 2, y - 5);

                x += barWidth + spacing;
            }

            g2.dispose();
        }
    }

    // --- Advanced Pie Chart Panel ---
    public static class PieChartPanel extends JPanel {
        private Map<String, Double> data;
        private Map<String, Color> colors;
        private String title;

        public PieChartPanel(String title) {
            this.title = title;
            this.data = new LinkedHashMap<>();
            this.colors = new LinkedHashMap<>();
            setOpaque(false);
        }

        public void addData(String label, double value, Color color) {
            data.put(label, value);
            colors.put(label, color);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString(title, 20, 25);

            double total = 0;
            for (Double v : data.values()) total += v;

            int width = getWidth();
            int height = getHeight();
            int diameter = Math.min(width - 200, height - 60);
            int x = 20;
            int y = 50;

            double currentAngle = 0;
            int legendY = 50;
            int legendX = x + diameter + 40;

            for (Map.Entry<String, Double> entry : data.entrySet()) {
                String label = entry.getKey();
                double value = entry.getValue();
                Color color = colors.get(label);

                double angle = (value / total) * 360;
                
                // Draw slice
                g2.setColor(color);
                g2.fillArc(x, y, diameter, diameter, (int) currentAngle, (int) Math.ceil(angle));
                currentAngle += angle;

                // Draw legend
                g2.fillRoundRect(legendX, legendY, 15, 15, 5, 5);
                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String pct = String.format("%.1f%%", (value / total) * 100);
                g2.drawString(label + " (" + pct + ")", legendX + 25, legendY + 13);
                legendY += 30;
            }

            // Inner circle for Donut Chart effect
            g2.setColor(CARD_COLOR);
            int innerDiameter = (int)(diameter * 0.5);
            int innerX = x + (diameter - innerDiameter) / 2;
            int innerY = y + (diameter - innerDiameter) / 2;
            g2.fillOval(innerX, innerY, innerDiameter, innerDiameter);

            g2.dispose();
        }
    }

    // --- Pulsing Card Panel for Alerts ---
    public static class PulsingCardPanel extends JPanel {
        private float alpha = 0.1f;
        private boolean increasing = true;
        private Color pulseColor;
        private Timer timer;

        public PulsingCardPanel(Color pulseColor) {
            this.pulseColor = pulseColor;
            setOpaque(false);
            setLayout(null);
            
            timer = new Timer(50, e -> {
                if(increasing) {
                    alpha += 0.05f;
                    if(alpha >= 0.4f) increasing = false;
                } else {
                    alpha -= 0.05f;
                    if(alpha <= 0.1f) increasing = true;
                }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Soft shadow
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-2, 20, 20);
            
            // Main card
            g2.setColor(CARD_COLOR);
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);
            
            // Pulse overlay
            int r = pulseColor.getRed();
            int gCol = pulseColor.getGreen();
            int b = pulseColor.getBlue();
            g2.setColor(new Color(r, gCol, b, (int)(alpha * 255)));
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);
            
            // Pulse Border
            g2.setColor(pulseColor);
            g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);

            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // --- Web Navigation Link ---
    public static class WebNavLink extends JButton {
        private boolean isHovered = false;
        private boolean isActive = false;
        
        public WebNavLink(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (isHovered || isActive) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(getWidth() / 2 - 15, getHeight() - 5, 30, 3, 3, 3);
                g2.dispose();
            }
        }
    }

    // --- High-End CSS Container Mock ---
    public static class WebContainer extends JPanel {
        public WebContainer(JPanel content) {
            setLayout(new BorderLayout()); 
            setBackground(BACKGROUND_COLOR);

            // Container mx-auto emulation using thick margins 
            setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
            add(content, BorderLayout.CENTER);
        }
    }
}
