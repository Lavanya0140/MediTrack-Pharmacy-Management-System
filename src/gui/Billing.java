
package gui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import database.DBConnection;

public class Billing extends JFrame {

    private JTextField idField;
    private JTextField quantityField;
    private JTextArea billArea;

    private int pendingMedicineId;
    private int pendingQuantity;
    private boolean billSaved = false;

    public Billing() {

        setTitle("Billing System - MediTrack");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("MediTrack Billing System");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setHorizontalAlignment(JLabel.CENTER);

        idField = new JTextField();
        quantityField = new JTextField();

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        formPanel.add(new JLabel("Medicine ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        billArea = new JTextArea();
        billArea.setEditable(false);

        JButton generateButton = new JButton("Generate Bill");
        JButton saveButton = new JButton("Save Bill");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(generateButton);
        buttonPanel.add(saveButton);

        setLayout(new BorderLayout(10, 10));
        add(heading, BorderLayout.NORTH);
        add(formPanel, BorderLayout.BEFORE_FIRST_LINE);
        add(new JScrollPane(billArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> generateBill());
        saveButton.addActionListener(e -> saveBill());

        setVisible(true);
    }

    // Generate Bill
    private void generateBill() {

        try {
            int id = Integer.parseInt(idField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (id <= 0 || quantity <= 0) {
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

                String sql = "SELECT name, price, quantity FROM medicines WHERE medicine_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            JOptionPane.showMessageDialog(this,
                                "Medicine not found.");
                            return;
                        }

                        String name = rs.getString("name");
                        double price = rs.getDouble("price");
                        int available = rs.getInt("quantity");

                        if (quantity > available) {
                            JOptionPane.showMessageDialog(this,
                                "Insufficient stock. Available: " + available);
                            return;
                        }

                        double total = price * quantity;

                        String date = LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
                        );

                        pendingMedicineId = id;
                        pendingQuantity = quantity;
                        billSaved = false;

                        billArea.setText(
                            "          MEDI TRACK PHARMACY\n"
                            + "----------------------------------------\n"
                            + "Date: " + date + "\n"
                            + "Medicine ID: " + id + "\n"
                            + "Medicine Name: " + name + "\n"
                            + "Price: Rs. " + price + "\n"
                            + "Quantity: " + quantity + "\n"
                            + "----------------------------------------\n"
                            + "TOTAL AMOUNT: Rs. " + total + "\n"
                            + "----------------------------------------\n"
                            + "       Thank you for shopping!\n"
                        );
                    }
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Enter valid Medicine ID and quantity.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage());
        }
    }

    // Save Bill and Deduct Stock
    private void saveBill() {

        if (billArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Generate a bill first.");
            return;
        }

        if (billSaved) {
            JOptionPane.showMessageDialog(this,
                "This bill has already been saved and stock deducted.");
            return;
        }

        String sql = "UPDATE medicines SET quantity = quantity - ? "
                   + "WHERE medicine_id = ? AND quantity >= ?";

        File folder = new File("bills");

        if (!folder.exists() && !folder.mkdirs()) {
            JOptionPane.showMessageDialog(this,
                "Could not create bills folder.");
            return;
        }

        File file = new File(folder,
            "Bill_" + System.currentTimeMillis() + ".txt");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed.");
                return;
            }

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, pendingQuantity);
                    ps.setInt(2, pendingMedicineId);
                    ps.setInt(3, pendingQuantity);

                    int updated = ps.executeUpdate();

                    if (updated == 0) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this,
                            "Stock is insufficient. Please generate the bill again.");
                        return;
                    }
                }

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(billArea.getText());
                }

                int remaining = getRemainingStock(con);

                con.commit();
                billSaved = true;

                JOptionPane.showMessageDialog(this,
                    "Bill saved successfully!\n"
                    + "Stock updated!\n"
                    + "Remaining quantity: " + remaining);

                if (remaining <= 10) {
                    JOptionPane.showMessageDialog(this,
                        "LOW STOCK ALERT!\nOnly " + remaining
                        + " units remaining.",
                        "Stock Warning",
                        JOptionPane.WARNING_MESSAGE);
                }

            } catch (Exception e) {

                con.rollback();

                if (file.exists()) {
                    file.delete();
                }

                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error saving bill: " + e.getMessage());
        }
    }

    // Get Remaining Stock
    private int getRemainingStock(Connection con) throws SQLException {

        String sql = "SELECT quantity FROM medicines WHERE medicine_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pendingMedicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        }

        return 0;
    }
}
