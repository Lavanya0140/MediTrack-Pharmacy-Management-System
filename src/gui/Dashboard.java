package gui;

import service.StockAlert;
import javax.swing.*;
import java.awt.*;
import model.Medicine;
import service.PharmacyService;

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

        JButton addButton = new JButton("Add Medicine");
        JButton manageButton = new JButton("Manage Medicines");
        JButton sellButton = new JButton("Sell Medicine");
        JButton stockButton = new JButton("Check Stock");
        JButton exitButton = new JButton("Exit");
        JButton billingButton = new JButton("Billing");

        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(25, 150, 25, 150));

        buttonPanel.add(addButton);
        buttonPanel.add(manageButton);
        buttonPanel.add(sellButton);
        buttonPanel.add(stockButton);
        buttonPanel.add(exitButton);
        buttonPanel.add(billingButton);

        setLayout(new BorderLayout(10, 10));
        add(heading, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        addButton.addActionListener(e -> addMedicine());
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

}
