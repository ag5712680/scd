package com.mycompany.scd_maven;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

public class HomePage extends JFrame {

    public HomePage() {
        setTitle("Sale Point System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout()); 

        JLabel welcomeLabel = new JLabel("Welcome to Sale Point", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 42));
        welcomeLabel.setForeground(Color.BLACK);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false); 

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonRow.setOpaque(false);

        JButton userButton = new JButton("User");
        JButton adminButton = new JButton("Admin");
        
        userButton.setPreferredSize(new Dimension(150, 50));
        adminButton.setPreferredSize(new Dimension(150, 50));

        // --- Action Listeners Start ---

        // User Button Logic
        userButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                new UserDashboard().setVisible(true); 
                dispose(); 
              
            }
        });

        // Admin Button Logic
        adminButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Admin Login Page open karne ke liye
                new Login().setVisible(true); 
                dispose(); // HomePage ko band karne ke liye
            }
        });

        // --- Action Listeners End ---

        buttonRow.add(userButton);
        buttonRow.add(adminButton);

        centerPanel.add(buttonRow);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            URL imgUrl = getClass().getResource("/pictures/home.jpg");
            if (imgUrl != null) {
                backgroundImage = new ImageIcon(imgUrl).getImage();
            } else {
                System.out.println("Image not found!");
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HomePage().setVisible(true));
    }
}