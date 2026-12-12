
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class CheckStock extends JFrame {

    private DefaultTableModel model;

    public CheckStock() {

        setTitle("Check Stock - MediTrack");
        setSize(750, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("Medicine Stock Details");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setHorizontalAlignment(JLabel.CENTER);

        model = new DefaultTableModel(
            new String[]{"ID", "Medicine Name", "Category", "Quantity"}, 0
        );

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshButton = new JButton("Refresh Stock");
        JButton lowStockButton = new JButton("Show Low Stock");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(lowStockButton);

        setLayout(new BorderLayout(10, 10));
        add(heading, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadStock(false));
        lowStockButton.addActionListener(e -> loadStock(true));

        loadStock(false);

        setVisible(true);
    }

    private void loadStock(boolean lowStockOnly) {

        model.setRowCount(0);

        String sql;

        if (lowStockOnly) {
            sql = "SELECT * FROM medicines WHERE quantity <= ?";
        } else {
            sql = "SELECT * FROM medicines";
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                if (lowStockOnly) {
                    ps.setInt(1, 10);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        model.addRow(new Object[]{
                            rs.getInt("medicine_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getInt("quantity")
                        });
                    }
                }
            }

            if (lowStockOnly && model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No low-stock medicines found.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading stock: " + e.getMessage());
        }
    }
}
