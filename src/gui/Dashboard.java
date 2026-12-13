package gui;

import model.PrescriptionMedicine;
import service.StockAlert;
import javax.swing.*;
import java.awt.*;
import model.Medicine;
import service.PharmacyService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import database.DBConnection;

public class Dashboard extends JFrame {

    private PharmacyService service = new PharmacyService();

    public Dashboard() {

        setTitle("MediTrack - Pharmacy Management System");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("MediTrack Pharmacy Management System");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setHorizontalAlignment(JLabel.CENTER);

        JButton prescriptionButton = new JButton("Prescription Medicine");
        JButton addButton = new JButton("Add Medicine");
        JButton manageButton = new JButton("Manage Medicines");
        JButton sellButton = new JButton("Sell Medicine");
        JButton stockButton = new JButton("Check Stock");
        JButton exitButton = new JButton("Exit");
        JButton billingButton = new JButton("Billing");

        JPanel buttonPanel = new JPanel(new GridLayout(7, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(25, 150, 25, 150));

        buttonPanel.add(addButton);
        buttonPanel.add(prescriptionButton);
        buttonPanel.add(manageButton);
        buttonPanel.add(sellButton);
        buttonPanel.add(stockButton);
        buttonPanel.add(exitButton);
        buttonPanel.add(billingButton);

        setLayout(new BorderLayout(10, 10));
        add(heading, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        addButton.addActionListener(e -> addMedicine());
        prescriptionButton.addActionListener(e -> addPrescriptionMedicine());
        manageButton.addActionListener(e -> new ManageMedicines());
        sellButton.addActionListener(e -> new SellMedicine());
        stockButton.addActionListener(e -> new CheckStock());
        billingButton.addActionListener(e -> new Billing());
        exitButton.addActionListener(e -> System.exit(0));

        StockAlert alert = new StockAlert();
        alert.start();

        setVisible(true);
    }

private void addMedicine() {

    try {
        String name = JOptionPane.showInputDialog(this, "Enter medicine name:");
        if (name == null) return;

        String category = JOptionPane.showInputDialog(this, "Enter category:");
        if (category == null) return;

        String priceText = JOptionPane.showInputDialog(this, "Enter price:");
        if (priceText == null) return;

        String quantityText = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (quantityText == null) return;

        String expiryDate = JOptionPane.showInputDialog(
            this, "Enter expiry date (YYYY-MM-DD):"
        );
        if (expiryDate == null) return;

        if (name.trim().isEmpty() || category.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Name and category cannot be empty.");
            return;
        }

        double price = Double.parseDouble(priceText);
        int quantity = Integer.parseInt(quantityText);

        if (price <= 0 || quantity < 0) {
            JOptionPane.showMessageDialog(this,
                "Price must be positive and quantity cannot be negative.");
            return;
        }

        java.time.LocalDate date = java.time.LocalDate.parse(expiryDate);

        if (date.isBefore(java.time.LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                "Expiry date cannot be in the past.");
            return;
        }

        Medicine medicine = new Medicine(
            0, name.trim(), category.trim(), price, quantity, expiryDate
        );

        service.addMedicine(medicine);

        JOptionPane.showMessageDialog(this,
            "Medicine added successfully!");

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
            "Enter a valid price and quantity.");
    } catch (java.time.format.DateTimeParseException e) {
        JOptionPane.showMessageDialog(this,
            "Enter expiry date in YYYY-MM-DD format.");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Error: " + e.getMessage());
    }
}

private void addPrescriptionMedicine() {
    try {

            int medicineId = Integer.parseInt(
                JOptionPane.showInputDialog(this, "Enter Existing Medicine ID:")
            );

        String name = JOptionPane.showInputDialog(
            this, "Enter Medicine Name:");

        if (name == null || name.trim().isEmpty()) return;

        String category = JOptionPane.showInputDialog(
            this, "Enter Category:");

        if (category == null) return;

        double price = Double.parseDouble(
            JOptionPane.showInputDialog(this, "Enter Price:"));

        int quantity = Integer.parseInt(
            JOptionPane.showInputDialog(this, "Enter Quantity:"));

        String expiryDate = JOptionPane.showInputDialog(
            this, "Enter Expiry Date (YYYY-MM-DD):");

        if (expiryDate == null) return;

        String doctorName = JOptionPane.showInputDialog(
            this, "Enter Doctor Name:");

        if (doctorName == null || doctorName.trim().isEmpty()) return;

        PrescriptionMedicine pm = new PrescriptionMedicine(
            0, name, category, price, quantity,
            expiryDate, doctorName
        );

        String sql = "INSERT INTO prescriptions " +
    "(medicine_id, medicine_name, doctor_name, category, price, quantity, expiry_date) " +
    "VALUES (?, ?, ?, ?, ?, ?, ?)";

try (Connection con = DBConnection.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {

    ps.setInt(1, medicineId);
    ps.setString(2, pm.getName());
    ps.setString(3, pm.getDoctorName());
    ps.setString(4, pm.getCategory());
    ps.setDouble(5, pm.getPrice());
    ps.setInt(6, pm.getQuantity());
    ps.setDate(7, java.sql.Date.valueOf(pm.getExpiryDate()));

    ps.executeUpdate();

    JOptionPane.showMessageDialog(this,
        "Prescription saved successfully!");

} catch (Exception e) {
    e.printStackTrace();

    JOptionPane.showMessageDialog(this,
        "Error saving prescription: " + e.toString());
}

        JOptionPane.showMessageDialog(this,
            "PRESCRIPTION DETAILS\n\n" +
            "Medicine: " + pm.getName() + "\n" +
            "Category: " + pm.getCategory() + "\n" +
            "Price: Rs. " + pm.getPrice() + "\n" +
            "Quantity: " + pm.getQuantity() + "\n" +
            "Expiry Date: " + pm.getExpiryDate() + "\n" +
            "Doctor Name: " + pm.getDoctorName()
        );

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
            "Please enter valid price and quantity.");
    }
}

}
