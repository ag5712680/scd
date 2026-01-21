package com.mycompany.scd_maven;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends JFrame {
        
    private JTextField idField;
    private JPasswordField passField;

    public Login() {
        setTitle("Admin Login - Sale Point");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout());

        // 1. Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        // --- TITLE CENTERED ---
        JLabel adminTitle = new JLabel("Admin Login", SwingConstants.CENTER); // SwingConstants.CENTER use kiya
        adminTitle.setFont(new Font("Arial", Font.BOLD, 42));
        adminTitle.setForeground(Color.WHITE);
        headerPanel.add(adminTitle, BorderLayout.CENTER); // BorderLayout.CENTER mein add kiya

        // --- BACK BUTTON (REMAINS EAST) ---
        JButton backBtn = new JButton("BACK");
        backBtn.setBackground(new Color(231, 76, 60)); 
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new HomePage().setVisible(true);
            this.dispose();
        });
        headerPanel.add(backBtn, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel idLabel = new JLabel("ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 18));
        idField = new JTextField(15);
        
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 18));
        passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        loginBtn.setPreferredSize(new Dimension(100, 30));
        loginBtn.addActionListener(e -> performValidation());

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(idLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passField, gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(loginBtn, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void performValidation() {
        String id = idField.getText().trim();
        String password = new String(passField.getPassword());

        if (id.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Error: All fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Database authentication
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String query = "SELECT * FROM admins WHERE admin_id = ? AND password = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, id);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String adminName = rs.getString("name");
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + adminName + ".");
                new AdminSuggestionPage().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID or Password!", "Login Failed", JOptionPane.WARNING_MESSAGE);
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            URL imgUrl = getClass().getResource("/pictures/login.jpg");
            if (imgUrl != null) backgroundImage = new ImageIcon(imgUrl).getImage();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}