package com.mycompany.scd_maven;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

public class AdminSuggestionPage extends JFrame {

    public AdminSuggestionPage() {
        setTitle("Admin Suggestion Page");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout()); 

        // --- Header Panel (Title + Back Button) ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        // Center Title
        JLabel welcomeLabel = new JLabel("Where You Want to Go", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 42));
        welcomeLabel.setForeground(Color.BLACK);
        headerPanel.add(welcomeLabel, BorderLayout.CENTER);

        // --- BACK BUTTON ---
        JButton backBtn = new JButton("BACK");
        backBtn.setPreferredSize(new Dimension(100, 40));
        backBtn.setBackground(new Color(231, 76, 60)); // Red Color
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            // Yahan wahi page call karein jahan wapas jana hai (e.g., HomePage)
            new HomePage().setVisible(true); 
            dispose();
        });
        headerPanel.add(backBtn, BorderLayout.EAST); // Right side par set kiya

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Center Panel (Existing Buttons) ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false); 

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonRow.setOpaque(false);

        JButton AdminLiveDashboard = new JButton("Live Dashboard");
        JButton AdminPage = new JButton("Inventory ");
        JButton AddEmployee = new JButton("Add Employee ");
        JButton ViewComplaints = new JButton("View Complaints");
        
        AdminLiveDashboard.setPreferredSize(new Dimension(150, 50));
        AdminPage.setPreferredSize(new Dimension(150, 50));
        AddEmployee.setPreferredSize(new Dimension(150, 50));
        ViewComplaints.setPreferredSize(new Dimension(150, 50));

        // Action Listeners
        AdminLiveDashboard.addActionListener(e -> {
            new AdminLiveDashboard().setVisible(true); 
            dispose(); 
        });

        AdminPage.addActionListener(e -> {
            new AdminPage().setVisible(true); 
            dispose();
        });

        AddEmployee.addActionListener(e -> {
            new AddEmployee().setVisible(true);
            dispose();
        });

        ViewComplaints.addActionListener(e -> {
            new ViewComplaints().setVisible(true);
            dispose();
        });

        buttonRow.add(AdminLiveDashboard);
        buttonRow.add(AdminPage);
        buttonRow.add(AddEmployee);
        buttonRow.add(ViewComplaints);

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
        SwingUtilities.invokeLater(() -> new AdminSuggestionPage().setVisible(true));
    }
}