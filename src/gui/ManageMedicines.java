
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class ManageMedicines extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public ManageMedicines() {

        setTitle("Manage Medicines - MediTrack");
        setSize(800, 450);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Price", "Quantity", "Expiry Date"}, 0
        );

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton viewButton = new JButton("Refresh");
        JButton searchButton = new JButton("Search");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(viewButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        viewButton.addActionListener(e -> loadMedicines());
        searchButton.addActionListener(e -> searchMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());

        loadMedicines();

        setVisible(true);
    }

    // View All Medicines
    private void loadMedicines() {

        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed.");
                return;
            }

            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM medicines")) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getDate("expiry_date")
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading medicines: " + e.getMessage());
        }
    }

    // Search Medicine
    private void searchMedicine() {

        String idText = JOptionPane.showInputDialog(this,
            "Enter Medicine ID:");

        if (idText == null) return;

        try {
            int id = Integer.parseInt(idText);

            model.setRowCount(0);

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM medicines WHERE medicine_id = ?")) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            model.addRow(new Object[]{
                                rs.getInt("medicine_id"),
                                rs.getString("name"),
                                rs.getString("category"),
                                rs.getDouble("price"),
                                rs.getInt("quantity"),
                                rs.getDate("expiry_date")
                            });
                        } else {
                            JOptionPane.showMessageDialog(this,
                                "Medicine not found.");
                        }
                    }
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error searching medicine: " + e.getMessage());
        }
    }

    // Update Medicine
    private void updateMedicine() {

        String idText = JOptionPane.showInputDialog(this,
            "Enter Medicine ID:");
        if (idText == null) return;

        String priceText = JOptionPane.showInputDialog(this,
            "Enter new price:");
        if (priceText == null) return;

        String quantityText = JOptionPane.showInputDialog(this,
            "Enter new quantity:");
        if (quantityText == null) return;

        try {
            int id = Integer.parseInt(idText);
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (price <= 0 || quantity < 0) {
                JOptionPane.showMessageDialog(this,
                    "Price must be positive and quantity cannot be negative.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE medicines SET price = ?, quantity = ? WHERE medicine_id = ?")) {

                    ps.setDouble(1, price);
                    ps.setInt(2, quantity);
                    ps.setInt(3, id);

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Medicine updated successfully!");
                        loadMedicines();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Medicine not found.");
                    }
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numeric values.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error updating medicine: " + e.getMessage());
        }
    }

    // Delete Medicine
    private void deleteMedicine() {

        String idText = JOptionPane.showInputDialog(this,
            "Enter Medicine ID:");

        if (idText == null) return;

        try {
            int id = Integer.parseInt(idText);

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM medicines WHERE medicine_id = ?")) {

                    ps.setInt(1, id);

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Medicine deleted successfully!");
                        loadMedicines();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Medicine not found.");
                    }
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error deleting medicine: " + e.getMessage());
        }
    }
}
