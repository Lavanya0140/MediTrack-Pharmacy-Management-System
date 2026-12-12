
package gui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class SellMedicine extends JFrame {

    private JTextField idField;
    private JTextField quantityField;

    public SellMedicine() {

        setTitle("Sell Medicine - MediTrack");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("Sell Medicine");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setHorizontalAlignment(JLabel.CENTER);

        JLabel idLabel = new JLabel("Medicine ID:");
        JLabel quantityLabel = new JLabel("Quantity:");

        idField = new JTextField();
        quantityField = new JTextField();

        JButton sellButton = new JButton("Sell");
        JButton clearButton = new JButton("Clear");

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(quantityLabel);
        formPanel.add(quantityField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(sellButton);
        buttonPanel.add(clearButton);

        setLayout(new BorderLayout());
        add(heading, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        sellButton.addActionListener(e -> sellMedicine());

        clearButton.addActionListener(e -> {
            idField.setText("");
            quantityField.setText("");
        });

        setVisible(true);
    }

    private void sellMedicine() {

        try {
            int medicineId = Integer.parseInt(idField.getText().trim());
            int sellQuantity = Integer.parseInt(quantityField.getText().trim());

            if (medicineId <= 0 || sellQuantity <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Medicine ID and quantity must be greater than zero.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                    return;
                }

                String selectSql =
                    "SELECT name, price, quantity FROM medicines WHERE medicine_id = ?";

                String name;
                double price;
                int availableQuantity;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, medicineId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            JOptionPane.showMessageDialog(this,
                                "Medicine not found.");
                            return;
                        }

                        name = rs.getString("name");
                        price = rs.getDouble("price");
                        availableQuantity = rs.getInt("quantity");
                    }
                }

                if (sellQuantity > availableQuantity) {
                    JOptionPane.showMessageDialog(this,
                        "Not enough stock! Available quantity: "
                        + availableQuantity);
                    return;
                }

                String updateSql =
                    "UPDATE medicines SET quantity = quantity - ? "
                    + "WHERE medicine_id = ? AND quantity >= ?";

                try (PreparedStatement updatePs =
                     con.prepareStatement(updateSql)) {

                    updatePs.setInt(1, sellQuantity);
                    updatePs.setInt(2, medicineId);
                    updatePs.setInt(3, sellQuantity);

                    int updated = updatePs.executeUpdate();

                    if (updated == 0) {
                        JOptionPane.showMessageDialog(this,
                            "Stock is insufficient. Please try again.");
                        return;
                    }
                }

                int remainingQuantity = availableQuantity - sellQuantity;
                double total = price * sellQuantity;

                JOptionPane.showMessageDialog(this,
                    "Medicine Sold Successfully!\n"
                    + "Medicine: " + name + "\n"
                    + "Quantity: " + sellQuantity + "\n"
                    + "Total Amount: Rs. " + total + "\n"
                    + "Remaining Stock: " + remainingQuantity);

                if (remainingQuantity <= 10) {
                    JOptionPane.showMessageDialog(this,
                        "LOW STOCK ALERT!\n"
                        + name + " has only "
                        + remainingQuantity + " units remaining.",
                        "Stock Warning",
                        JOptionPane.WARNING_MESSAGE);
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numeric values.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage());
        }
    }
}
