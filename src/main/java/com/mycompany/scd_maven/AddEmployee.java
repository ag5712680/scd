package com.mycompany.scd_maven;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class AddEmployee extends JFrame {

    private JTextField sapIdField, nameField, payField, desigField;
    private JTable empTable;
    private DefaultTableModel model;
    
    // Theme Colors 
    private final Color ACCENT_BLUE = new Color(52, 152, 219);
    private final Color BG_OVERLAY = new Color(0, 0, 0, 160);
    private final Color TEXT_WHITE = new Color(236, 240, 241);

    public AddEmployee() {
        setTitle("Admin Panel - Employee Management");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout(15, 15));

        // 1. HEADER (Back Button + Title) [cite: 131]
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 0, 25));

        JLabel title = new JLabel("EMPLOYEE HUB");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_WHITE);
        header.add(title, BorderLayout.WEST);

        JButton backBtn = new JButton("← BACK");
        styleButton(backBtn, new Color(231, 76, 60));
        
       backBtn.addActionListener(e -> {
            new AdminSuggestionPage().setVisible(true);
            this.dispose();
        });
       
        header.add(backBtn, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // 2. MAIN CONTENT AREA
        JPanel contentArea = new JPanel(new BorderLayout(15, 0));
        contentArea.setOpaque(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        // LEFT: COMPACT INPUT FORM 
        contentArea.add(createCompactInputPanel(), BorderLayout.WEST);

        // CENTER: TABLE PANEL
        contentArea.add(createTablePanel(), BorderLayout.CENTER);

        mainPanel.add(contentArea, BorderLayout.CENTER);
        add(mainPanel);
        loadEmployees();
    }

    private JPanel createCompactInputPanel() {
        // JPanel ko FlowLayout mein rakha taake width choti rahe
        JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER));
        container.setOpaque(false);
        
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(280, 500)); // Width choti kar di
        panel.setBackground(new Color(255, 255, 255, 35)); // Modern Transparency
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255,255,255,80), 1),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // Adding Fields with Labels
        panel.add(createLabel("SAP ID:"));
        sapIdField = createSmallField();
        panel.add(sapIdField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createLabel("Full Name:"));
        nameField = createSmallField();
        panel.add(nameField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createLabel("Designation:"));
        desigField = createSmallField();
        panel.add(desigField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createLabel("Monthly Pay (PKR):"));
        payField = createSmallField();
        panel.add(payField);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Buttons 
        JButton addBtn = new JButton("SAVE EMPLOYEE");
        JButton delBtn = new JButton("DELETE ENTRY");
        styleButton(addBtn, new Color(46, 204, 113));
        styleButton(delBtn, new Color(192, 57, 43));
        
        addBtn.setMaximumSize(new Dimension(250, 40));
        delBtn.setMaximumSize(new Dimension(250, 40));

        panel.add(addBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(delBtn);

        // Logic
        addBtn.addActionListener(e -> {
            if(sapIdField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "SAP ID is required!");
                return;
            }
            if(nameField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required!");
                return;
            }
            addEmployee();
        });

        delBtn.addActionListener(e -> {
            int row = empTable.getSelectedRow();
            if(row != -1) {
                deleteEmployee(row);
            } else {
                JOptionPane.showMessageDialog(this, "Select an employee to delete!");
            }
        });

        container.add(panel);
        return container;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        String[] cols = {"ID", "NAME", "ROLE", "SALARY"};
        model = new DefaultTableModel(cols, 0);
        empTable = new JTable(model);
        styleTable(empTable);

        JScrollPane sp = new JScrollPane(empTable);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // DATABASE CRUD METHODS
    private void loadEmployees() {
        model.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM employees");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("designation"),
                    rs.getDouble("salary")
                });
            }
            rs.close();
            stmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading employees: " + ex.getMessage());
        }
    }

    private void addEmployee() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO employees (sap_id, name, designation, salary) VALUES (?, ?, ?, ?)");
            pstmt.setString(1, sapIdField.getText());
            pstmt.setString(2, nameField.getText());
            pstmt.setString(3, desigField.getText());
            pstmt.setDouble(4, payField.getText().isEmpty() ? 0 : Double.parseDouble(payField.getText()));
            pstmt.executeUpdate();
            pstmt.close();
            loadEmployees();
            clearFields();
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteEmployee(int row) {
        int empId = Integer.parseInt(model.getValueAt(row, 0).toString());
        String empName = model.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Delete employee '" + empName + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM employees WHERE id = ?");
                pstmt.setInt(1, empId);
                pstmt.executeUpdate();
                pstmt.close();
                loadEmployees();
                JOptionPane.showMessageDialog(this, "Employee deleted!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    // UI Utility Methods
    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField createSmallField() {
        JTextField f = new JTextField();
        f.setMaximumSize(new Dimension(250, 30)); // Width choti kar di
        f.setBackground(new Color(255, 255, 255));
        f.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return f;
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(new Color(255,255,255,50));
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(44, 62, 80));
        header.setForeground(Color.WHITE);
    }

    private void clearFields() {
        sapIdField.setText(""); nameField.setText(""); desigField.setText(""); payField.setText("");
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
            g.setColor(BG_OVERLAY); 
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AddEmployee().setVisible(true));
    }
}