package com.mycompany.scd_maven;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class AdminLiveDashboard extends JFrame {

    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JLabel revenueLabel;
    private JComboBox<String> statusFilter;
    
    private final Color ACCENT_BLUE = new Color(52, 152, 219);
    private final Color BG_DARK = new Color(44, 62, 80, 200);
    private final Color TEXT_WHITE = new Color(236, 240, 241);

    public AdminLiveDashboard() {
        setTitle("Admin Live Tracking - Sale Hub");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 0, 30));

        JLabel title = new JLabel("ADMIN PANEL - LIVE TRACKING");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(TEXT_WHITE);
        header.add(title, BorderLayout.WEST);

        JButton backBtn = new JButton("BACK");
        styleButton(backBtn, new Color(231, 76, 60));
        backBtn.addActionListener(e -> {
            new AdminSuggestionPage().setVisible(true);
            this.dispose();
        });
        header.add(backBtn, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // REVENUE PANEL
        JPanel revenuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        revenuePanel.setOpaque(false);
        revenuePanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 0, 30));
        revenueLabel = new JLabel("TOTAL REVENUE: PKR 0.00");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        revenueLabel.setForeground(new Color(46, 204, 113));
        revenuePanel.add(revenueLabel);

        // STATUS FILTER DROPDOWN
        JLabel filterLabel = new JLabel("  Filter: ");
        filterLabel.setForeground(TEXT_WHITE);
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        revenuePanel.add(filterLabel);
        
        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "Completed", "Cancelled"});
        statusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusFilter.addActionListener(e -> loadOrders());
        revenuePanel.add(statusFilter);

        // ORDERS TABLE
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setOpaque(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        contentArea.add(revenuePanel, BorderLayout.NORTH);
        contentArea.add(createLiveOrdersPanel(), BorderLayout.CENTER);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        add(mainPanel);
        loadOrders();
        updateRevenue();
    }

    private JPanel createLiveOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TEXT_WHITE),
                "ORDERS", 0, 0, new Font("Segoe UI", Font.BOLD, 18), TEXT_WHITE));

        String[] cols = {"ORDER ID", "CUSTOMER", "ITEMS", "TOTAL", "TIME", "STATUS"};
        tableModel = new DefaultTableModel(cols, 0);
        orderTable = new JTable(tableModel);
        styleTable(orderTable);

        JScrollPane sp = new JScrollPane(orderTable);
        sp.getViewport().setBackground(BG_DARK);
        panel.add(sp, BorderLayout.CENTER);

        // BUTTONS
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);

        JButton completeBtn = new JButton("Complete Order");
        JButton cancelBtn = new JButton("Cancel Order");
        JButton refreshBtn = new JButton("Refresh");
        styleButton(completeBtn, new Color(46, 204, 113));
        styleButton(cancelBtn, new Color(231, 76, 60));
        styleButton(refreshBtn, ACCENT_BLUE);

        completeBtn.addActionListener(e -> completeOrder());
        cancelBtn.addActionListener(e -> cancelOrder());
        refreshBtn.addActionListener(e -> { loadOrders(); updateRevenue(); });

        footer.add(completeBtn);
        footer.add(cancelBtn);
        footer.add(refreshBtn);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void loadOrders() {
        tableModel.setRowCount(0);
        String filter = statusFilter.getSelectedItem().toString().toLowerCase();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT o.id, o.total, o.status, o.created_at, c.name as customer_name, " +
                "GROUP_CONCAT(CONCAT(oi.product_name, ' x', oi.quantity) SEPARATOR ', ') as items " +
                "FROM orders o LEFT JOIN order_items oi ON o.id = oi.order_id " +
                "LEFT JOIN customers c ON o.customer_id = c.id ";
            if (!filter.equals("all")) {
                sql += "WHERE o.status = '" + filter + "' ";
            }
            sql += "GROUP BY o.id ORDER BY o.created_at DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    "#" + rs.getInt("id"),
                    rs.getString("customer_name") != null ? rs.getString("customer_name") : "N/A",
                    rs.getString("items"),
                    "PKR " + rs.getDouble("total"),
                    rs.getTimestamp("created_at").toString().substring(11, 16),
                    rs.getString("status")
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + ex.getMessage());
        }
    }

    private void updateRevenue() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(total), 0) as revenue FROM orders WHERE status = 'completed'");
            if (rs.next()) {
                revenueLabel.setText("TOTAL REVENUE: PKR " + String.format("%.2f", rs.getDouble("revenue")));
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void completeOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order to complete!");
            return;
        }
        int orderId = Integer.parseInt(tableModel.getValueAt(row, 0).toString().replace("#", ""));
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement("UPDATE orders SET status = 'completed' WHERE id = ?");
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
            pstmt.close();
            JOptionPane.showMessageDialog(this, "Order #" + orderId + " completed!");
            loadOrders();
            updateRevenue();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cancelOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order to cancel!");
            return;
        }
        int orderId = Integer.parseInt(tableModel.getValueAt(row, 0).toString().replace("#", ""));
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Restore product quantities
            PreparedStatement itemStmt = conn.prepareStatement(
                "SELECT product_name, quantity FROM order_items WHERE order_id = ?");
            itemStmt.setInt(1, orderId);
            ResultSet rs = itemStmt.executeQuery();
            while (rs.next()) {
                PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE products SET quantity = quantity + ? WHERE name = ?");
                updateStmt.setInt(1, rs.getInt("quantity"));
                updateStmt.setString(2, rs.getString("product_name"));
                updateStmt.executeUpdate();
                updateStmt.close();
            }
            rs.close();
            itemStmt.close();

            // Update order status
            PreparedStatement pstmt = conn.prepareStatement("UPDATE orders SET status = 'cancelled' WHERE id = ?");
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
            pstmt.close();

            JOptionPane.showMessageDialog(this, "Order #" + orderId + " cancelled! Items restored to inventory.");
            loadOrders();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleTable(JTable table) {
        table.setRowHeight(45);
        table.setBackground(new Color(255, 255, 255, 230));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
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
        SwingUtilities.invokeLater(() -> new AdminLiveDashboard().setVisible(true));
    }
}