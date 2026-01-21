package com.mycompany.scd_maven;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class ViewComplaints extends JFrame {

    private JTable complaintsTable;
    private DefaultTableModel tableModel;
    
    private final Color TEXT_WHITE = new Color(236, 240, 241);
    private final Color BG_DARK = new Color(44, 62, 80, 200);

    public ViewComplaints() {
        setTitle("View Complaints - Admin");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout(15, 15));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JLabel title = new JLabel("CUSTOMER COMPLAINTS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_WHITE);
        header.add(title, BorderLayout.WEST);

        JButton backBtn = new JButton("BACK");
        backBtn.setBackground(new Color(231, 76, 60));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new AdminSuggestionPage().setVisible(true);
            this.dispose();
        });
        header.add(backBtn, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // TABLE
        String[] cols = {"ID", "CUSTOMER NAME", "COMPLAINT", "DATE/TIME"};
        tableModel = new DefaultTableModel(cols, 0);
        complaintsTable = new JTable(tableModel);
        styleTable(complaintsTable);

        JScrollPane sp = new JScrollPane(complaintsTable);
        sp.getViewport().setBackground(BG_DARK);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        tablePanel.add(sp, BorderLayout.CENTER);

        // Refresh button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadComplaints());
        footer.add(refreshBtn);
        tablePanel.add(footer, BorderLayout.SOUTH);

        mainPanel.add(tablePanel, BorderLayout.CENTER);
        add(mainPanel);

        loadComplaints();
    }

    private void loadComplaints() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM complaints ORDER BY created_at DESC");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getString("description"),
                    rs.getTimestamp("created_at").toString()
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading complaints: " + ex.getMessage());
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(new Color(255, 255, 255, 230));
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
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
            if (backgroundImage != null) g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewComplaints().setVisible(true));
    }
}
