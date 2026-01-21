package com.mycompany.scd_maven;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class UserDashboard extends JFrame {

    private JTable itemsTable, cartTable;
    private DefaultTableModel itemsModel, cartModel;
    private JButton btnAddToCart, btnRemoveFromCart, btnGenerateSlip, btnBack, btnComplaint;

    public UserDashboard() {
        setTitle("User Panel - Sale Point");
        setSize(800, 650); // Increased height slightly for the back button
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        // 1. Custom Background Panel
        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(null);

        // 2. Items Table
        itemsModel = new DefaultTableModel(new String[]{"Item Name", "Quantity", "Price"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        itemsTable = new JTable(itemsModel);
        JScrollPane scrollItems = new JScrollPane(itemsTable);
        scrollItems.setBounds(20, 20, 740, 200);
        mainPanel.add(scrollItems);

        // Load products from database
        loadProducts();

        // 3. Cart Table
        cartModel = new DefaultTableModel(new String[]{"Item Name", "Quantity", "Price"}, 0);
        cartTable = new JTable(cartModel);
        JScrollPane scrollCart = new JScrollPane(cartTable);
        scrollCart.setBounds(20, 250, 740, 200);
        mainPanel.add(scrollCart);

        // 4. Action Buttons
        btnAddToCart = new JButton("Add to Cart");
        btnAddToCart.setBounds(20, 470, 150, 30);
        btnAddToCart.addActionListener(e -> addToCart());
        mainPanel.add(btnAddToCart);

        btnRemoveFromCart = new JButton("Remove from Cart");
        btnRemoveFromCart.setBounds(200, 470, 170, 30);
        btnRemoveFromCart.addActionListener(e -> removeFromCart());
        mainPanel.add(btnRemoveFromCart);

        btnGenerateSlip = new JButton("Generate Slip");
        btnGenerateSlip.setBounds(400, 470, 150, 30);
        btnGenerateSlip.addActionListener(e -> generateSlip());
        mainPanel.add(btnGenerateSlip);

        // 5. Back Button (Navigate to HomePage)
        btnBack = new JButton("BACK");
        btnBack.setBounds(610, 470, 150, 30);
        btnBack.setBackground(new Color(231, 76, 60)); // Redish color
        btnBack.setForeground(Color.WHITE);
        btnBack.addActionListener(e -> {
            new HomePage().setVisible(true);
            this.dispose();
        });
        mainPanel.add(btnBack);

        // 6. Complaint Button
        btnComplaint = new JButton("Place Complaint");
        btnComplaint.setBounds(20, 520, 150, 30);
        btnComplaint.setBackground(new Color(155, 89, 182));
        btnComplaint.setForeground(Color.WHITE);
        btnComplaint.addActionListener(e -> placeComplaint());
        mainPanel.add(btnComplaint);

        this.add(mainPanel);
    }

    // --- Logic Methods (addToCart, removeFromCart, generateSlip) ---

    private void addToCart() {
        int row = itemsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to add to cart");
            return;
        }

        String name = itemsModel.getValueAt(row, 0).toString();
        int qty = Integer.parseInt(itemsModel.getValueAt(row, 1).toString());
        double price = Double.parseDouble(itemsModel.getValueAt(row, 2).toString());

        String input = JOptionPane.showInputDialog(this, "Enter quantity to add:");
        if (input == null || input.isEmpty()) return;
        
        try {
            int addQty = Integer.parseInt(input);
            if (addQty > qty) {
                JOptionPane.showMessageDialog(this, "Not enough stock!");
                return;
            }
            itemsModel.setValueAt(qty - addQty, row, 1);

            boolean found = false;
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                if (cartModel.getValueAt(i, 0).equals(name)) {
                    int existingQty = Integer.parseInt(cartModel.getValueAt(i, 1).toString());
                    cartModel.setValueAt(existingQty + addQty, i, 1);
                    found = true;
                    break;
                }
            }
            if (!found) {
                cartModel.addRow(new Object[]{name, addQty, price});
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity!");
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to remove from cart");
            return;
        }

        String name = cartModel.getValueAt(row, 0).toString();
        int qty = Integer.parseInt(cartModel.getValueAt(row, 1).toString());

        for (int i = 0; i < itemsModel.getRowCount(); i++) {
            if (itemsModel.getValueAt(i, 0).equals(name)) {
                int stock = Integer.parseInt(itemsModel.getValueAt(i, 1).toString());
                itemsModel.setValueAt(stock + qty, i, 1);
                break;
            }
        }
        cartModel.removeRow(row);
    }

    private void generateSlip() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        // Build receipt
        StringBuilder slip = new StringBuilder();
        slip.append("--- RECEIPT ---\n\n");
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String name = cartModel.getValueAt(i, 0).toString();
            int qty = Integer.parseInt(cartModel.getValueAt(i, 1).toString());
            double price = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
            double subtotal = qty * price;
            slip.append(name).append(" x").append(qty).append(" = PKR ").append(subtotal).append("\n");
            total += subtotal;
        }
        slip.append("\nTotal: PKR ").append(total);

        // Show Cancel/Place Order dialog
        Object[] options = {"Place Order", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, slip.toString(), "Confirm Order",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice == 0) { // Place Order
            // Ask for customer name
            String customerName = JOptionPane.showInputDialog(this, "Enter Customer Name:");
            if (customerName == null || customerName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer name is required!");
                return;
            }
            placeOrder(total, customerName.trim());
        }
    }

    private void placeOrder(double total, String customerName) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Insert customer
            PreparedStatement custStmt = conn.prepareStatement(
                "INSERT INTO customers (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            custStmt.setString(1, customerName);
            custStmt.executeUpdate();
            
            ResultSet custKeys = custStmt.getGeneratedKeys();
            int customerId = 0;
            if (custKeys.next()) customerId = custKeys.getInt(1);
            custKeys.close();
            custStmt.close();
            
            // Insert order with customer_id
            PreparedStatement orderStmt = conn.prepareStatement(
                "INSERT INTO orders (total, status, customer_id) VALUES (?, 'pending', ?)", Statement.RETURN_GENERATED_KEYS);
            orderStmt.setDouble(1, total);
            orderStmt.setInt(2, customerId);
            orderStmt.executeUpdate();
            
            ResultSet keys = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (keys.next()) orderId = keys.getInt(1);
            keys.close();
            orderStmt.close();

            // Insert order items and update product quantities
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String name = cartModel.getValueAt(i, 0).toString();
                int qty = Integer.parseInt(cartModel.getValueAt(i, 1).toString());
                double price = Double.parseDouble(cartModel.getValueAt(i, 2).toString());

                // Insert order item
                PreparedStatement itemStmt = conn.prepareStatement(
                    "INSERT INTO order_items (order_id, product_name, quantity, price) VALUES (?, ?, ?, ?)");
                itemStmt.setInt(1, orderId);
                itemStmt.setString(2, name);
                itemStmt.setInt(3, qty);
                itemStmt.setDouble(4, price);
                itemStmt.executeUpdate();
                itemStmt.close();

                // Update product quantity in database
                PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE products SET quantity = quantity - ? WHERE name = ?");
                updateStmt.setInt(1, qty);
                updateStmt.setString(2, name);
                updateStmt.executeUpdate();
                updateStmt.close();
            }

            JOptionPane.showMessageDialog(this, "Order #" + orderId + " placed successfully for " + customerName + "!");
            cartModel.setRowCount(0); // Clear cart
            loadProducts(); // Refresh products

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error placing order: " + ex.getMessage());
        }
    }

    private void placeComplaint() {
        // Create complaint form panel
        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        
        panel.add(new JLabel("Customer Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Complaint Details:"));
        panel.add(new JScrollPane(descArea));

        int result = JOptionPane.showConfirmDialog(this, panel, "Place Complaint", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String desc = descArea.getText().trim();
            
            if (name.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both fields are required!");
                return;
            }
            
            try {
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO complaints (customer_name, description) VALUES (?, ?)");
                pstmt.setString(1, name);
                pstmt.setString(2, desc);
                pstmt.executeUpdate();
                pstmt.close();
                JOptionPane.showMessageDialog(this, "Complaint submitted successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    // Load products from database
    private void loadProducts() {
        itemsModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name, quantity, price FROM products");
            while (rs.next()) {
                itemsModel.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price")
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    // 6. Background Image Class
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel() {
            // Looks for images.jpg in your pictures package
            URL imgUrl = getClass().getResource("/pictures/images.jpg");
            if (imgUrl != null) backgroundImage = new ImageIcon(imgUrl).getImage();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
            // Add dark overlay for readability
            g.setColor(new Color(0, 0, 0, 150)); 
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserDashboard().setVisible(true));
    }
}