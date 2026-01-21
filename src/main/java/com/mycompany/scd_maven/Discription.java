package com.mycompany.scd_maven;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

public class Discription extends JFrame {

    private final Color TEXT_COLOR = new Color(236, 240, 241);
    private final Color ACCENT_BLUE = new Color(52, 152, 219);
    private final Color GLASS_BG = new Color(255, 255, 255, 30);

    public Discription() {
        setTitle("Project Description - Sale Point");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout());

        // 1. TOP NAVIGATION (Back to Home)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 30));

        JLabel homeLabel = new JLabel("Go to Home Page");
        homeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        homeLabel.setForeground(ACCENT_BLUE);
        homeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        homeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new HomePage().setVisible(true);
                dispose();
            }
        });
        
        topPanel.add(homeLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 2. CENTER CONTENT
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Main Title Label
        JLabel welcomeMsg = new JLabel("Welcome to Sale Point", SwingConstants.CENTER);
        welcomeMsg.setFont(new Font("Segoe UI", Font.BOLD, 54));
        welcomeMsg.setForeground(TEXT_COLOR);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        centerPanel.add(welcomeMsg, gbc);

        // Glassmorphism Description Box 
        JPanel descBox = new JPanel();
        descBox.setLayout(new BoxLayout(descBox, BoxLayout.Y_AXIS));
        descBox.setBackground(GLASS_BG);
        descBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 50), 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        // Title for Overview
        JLabel overviewTitle = new JLabel("PROJECT OVERVIEW :-");
        overviewTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        overviewTitle.setForeground(ACCENT_BLUE);
        descBox.add(overviewTitle);
        descBox.add(Box.createRigidArea(new Dimension(0, 20)));

        // Adding Feature Points using Labels [cite: 66, 68, 71, 73, 76]
        descBox.add(createFeatureLabel("● Smart Billing:", "Instant receipt generation and tax calculation."));
        descBox.add(createFeatureLabel("● Inventory :", "Real-time tracking of product stock levels."));
        descBox.add(createFeatureLabel("● User Management:", "Secure login for Admins ."));
        descBox.add(createFeatureLabel("● Complaints:", "User can send the complaints about your system."));
        descBox.add(createFeatureLabel("● Modern UI:", "Clean and interactive user experience."));

        gbc.gridy = 1;
        centerPanel.add(descBox, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    // Helper method to create styled feature labels without HTML
    private JPanel createFeatureLabel(String title, String desc) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        line.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(Color.WHITE);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descLbl.setForeground(new Color(200, 200, 200));

        line.add(titleLbl);
        line.add(descLbl);
        return line;
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            URL imgUrl = getClass().getResource("/pictures/images.jpg");
            if (imgUrl != null) backgroundImage = new ImageIcon(imgUrl).getImage();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
            g.setColor(new Color(0, 0, 0, 180)); // Dark overlay for readability
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Discription().setVisible(true));
    }
}