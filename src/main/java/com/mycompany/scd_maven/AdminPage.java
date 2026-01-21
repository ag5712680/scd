package com.mycompany.scd_maven;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.sql.*;

public class AdminPage extends JFrame {

    private JTextField nameField, priceField, qtyField;
    private JTable itemTable;
    private DefaultTableModel tableModel;
    
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SECONDARY_COLOR = new Color(44, 62, 80);
    private final Color TEXT_COLOR = new Color(236, 240, 241);

    public AdminPage() {
        setTitle("Inventory Pro - Admin Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));

        // 1. Header (Updated with Back Button)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JLabel titleLabel = new JLabel("ADMIN PANEL - INVENTORY");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // --- NEW BACK BUTTON CODE ---
        JButton backBtn = new JButton("BACK");
        backBtn.setBackground(new Color(231, 76, 60)); // Red Color
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        backBtn.addActionListener(e -> {
            
             new AdminSuggestionPage().setVisible(true);
            this.dispose();
            
        });
        headerPanel.add(backBtn, BorderLayout.EAST);
        // --- END BACK BUTTON CODE ---

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Sidebar Form
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255, 20));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 50)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        addLabel(formPanel, "Product Details", gbc, 0);

        addFormLabel(formPanel, "Item Name (Letters only):", gbc, 1);
        nameField = createStyledTextField("Enter Name...");
        gbc.gridy = 2; formPanel.add(nameField, gbc);

        addFormLabel(formPanel, "Price ($):", gbc, 3);
        priceField = createStyledTextField("Enter Price...");
        gbc.gridy = 4; formPanel.add(priceField, gbc);

        addFormLabel(formPanel, "Stock Quantity:", gbc, 5);
        qtyField = createStyledTextField("Enter Quantity...");
        gbc.gridy = 6; formPanel.add(qtyField, gbc);

        // Buttons
        JPanel btnGroup = new JPanel(new GridLayout(1, 3, 10, 0));
        btnGroup.setOpaque(false);
        JButton addBtn = createStyledButton("Add", PRIMARY_COLOR);
        JButton updateBtn = createStyledButton("Update", new Color(46, 204, 113));
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));

        btnGroup.add(addBtn);
        btnGroup.add(updateBtn);
        btnGroup.add(deleteBtn);

        gbc.gridy = 7;
        gbc.insets = new Insets(20, 5, 5, 5);
        formPanel.add(btnGroup, gbc);

        sidebar.add(formPanel);
        mainPanel.add(sidebar, BorderLayout.WEST);

        // 3. Table
        String[] columns = {"ID", "Product Name", "Price", "Qty"};
        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);
        styleTable(itemTable);

        itemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = itemTable.getSelectedRow();
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                nameField.setForeground(Color.BLACK);
                nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                
                priceField.setText(tableModel.getValueAt(row, 2).toString());
                priceField.setForeground(Color.BLACK);
                priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                
                qtyField.setText(tableModel.getValueAt(row, 3).toString());
                qtyField.setForeground(Color.BLACK);
                qtyField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.getViewport().setBackground(new Color(44, 62, 80, 200));
        
        JPanel tableArea = new JPanel(new BorderLayout());
        tableArea.setOpaque(false);
        tableArea.setBorder(BorderFactory.createEmptyBorder(0, 10, 30, 30));
        tableArea.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(tableArea, BorderLayout.CENTER);

        // 4. Action Listeners with Database CRUD
        addBtn.addActionListener(e -> {
            if (validateFields()) {
                addProduct(nameField.getText(), priceField.getText(), qtyField.getText());
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = itemTable.getSelectedRow();
            if (row != -1) {
                int id = (int) tableModel.getValueAt(row, 0);
                deleteProduct(id);
            } else {
                JOptionPane.showMessageDialog(this, "Select a row to delete!");
            }
        });

        updateBtn.addActionListener(e -> {
            int row = itemTable.getSelectedRow();
            if (row != -1 && validateFields()) {
                int id = (int) tableModel.getValueAt(row, 0);
                updateProduct(id, nameField.getText(), priceField.getText(), qtyField.getText());
            } else if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a row to update!");
            }
        });

        add(mainPanel);
        loadProducts(); // Load products from database on startup
    }

    // === DATABASE CRUD METHODS ===
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    private void addProduct(String name, String price, String qty) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement("INSERT INTO products (name, price, quantity) VALUES (?, ?, ?)");
            pstmt.setString(1, name);
            pstmt.setDouble(2, Double.parseDouble(price));
            pstmt.setInt(3, Integer.parseInt(qty));
            pstmt.executeUpdate();
            pstmt.close();
            loadProducts();
            resetForm();
            JOptionPane.showMessageDialog(this, "Product added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + ex.getMessage());
        }
    }

    private void updateProduct(int id, String name, String price, String qty) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement("UPDATE products SET name=?, price=?, quantity=? WHERE id=?");
            pstmt.setString(1, name);
            pstmt.setDouble(2, Double.parseDouble(price));
            pstmt.setInt(3, Integer.parseInt(qty));
            pstmt.setInt(4, id);
            pstmt.executeUpdate();
            pstmt.close();
            loadProducts();
            resetForm();
            JOptionPane.showMessageDialog(this, "Product updated successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating product: " + ex.getMessage());
        }
    }

    private void deleteProduct(int id) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE id=?");
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                pstmt.close();
                loadProducts();
                resetForm();
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting product: " + ex.getMessage());
            }
        }
    }

    // --- HELPER METHODS REMAIN THE SAME ---

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setBackground(new Color(255, 255, 255, 230));
        tf.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        tf.setForeground(Color.GRAY);
        tf.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(Color.BLACK);
                    tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(Color.GRAY);
                    tf.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                }
            }
        });
        return tf;
    }

    private void addFormLabel(JPanel p, String text, GridBagConstraints gbc, int y) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_COLOR);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = y;
        gbc.insets = new Insets(10, 5, 2, 5);
        p.add(l, gbc);
    }

    private void resetForm() {
        nameField.setText("Enter Name..."); nameField.setForeground(Color.GRAY);
        nameField.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        priceField.setText("Enter Price..."); priceField.setForeground(Color.GRAY);
        priceField.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        qtyField.setText("Enter Quantity..."); qtyField.setForeground(Color.GRAY);
        qtyField.setFont(new Font("Segoe UI", Font.ITALIC, 14));
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setSelectionBackground(PRIMARY_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTableHeader header = table.getTableHeader();
        header.setBackground(SECONDARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 40));
    }

    private void addLabel(JPanel p, String text, GridBagConstraints gbc, int y) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_COLOR);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridy = y; gbc.gridwidth = 2;
        p.add(l, gbc);
        gbc.gridwidth = 1;
    }

    private void reIndexIDs() {
        for (int i = 0; i < tableModel.getRowCount(); i++) tableModel.setValueAt(i + 1, i, 0);
    }

    private boolean validateFields() {
        String name = nameField.getText().trim();
        String price = priceField.getText().trim();
        String qty = qtyField.getText().trim();

        if (name.isEmpty() || name.equals("Enter Name...") || 
            price.isEmpty() || price.equals("Enter Price...") || 
            qty.isEmpty() || qty.equals("Enter Quantity...")) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!name.matches("^[a-zA-Z\\s]+$")) {
            JOptionPane.showMessageDialog(this, "Name must contain only letters and spaces!", "Format Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            Double.parseDouble(price);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number (e.g., 50 or 50.50)!", "Format Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            Double.parseDouble(qty);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number!", "Format Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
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
            g.setColor(new Color(0, 0, 0, 170)); 
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminPage().setVisible(true));
    }
}