
package service;

import database.DBConnection;
import model.Medicine;
import java.sql.*;

public class PharmacyService {

    // Add Medicine
    public void addMedicine(Medicine m) {

        String sql = "INSERT INTO medicines VALUES (NULL, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, m.getName());
                ps.setString(2, m.getCategory());
                ps.setDouble(3, m.getPrice());
                ps.setInt(4, m.getQuantity());
                ps.setString(5, m.getExpiryDate());

                ps.executeUpdate();

                System.out.println("Medicine Added Successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error adding medicine: " + e.getMessage());
        }
    }

    // View Medicines
    public void viewMedicines() {

        String sql = "SELECT * FROM medicines";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    System.out.println(
                        rs.getInt("medicine_id") + "  " +
                        rs.getString("name") + "  " +
                        rs.getString("category") + "  " +
                        rs.getDouble("price") + "  " +
                        rs.getInt("quantity") + "  " +
                        rs.getDate("expiry_date")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing medicines: " + e.getMessage());
        }
    }

    // Search Medicine by ID
    public void searchMedicine(int id) {

        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        System.out.println("Medicine Found!");
                        System.out.println("ID: " + rs.getInt("medicine_id"));
                        System.out.println("Name: " + rs.getString("name"));
                        System.out.println("Category: " + rs.getString("category"));
                        System.out.println("Price: " + rs.getDouble("price"));
                        System.out.println("Quantity: " + rs.getInt("quantity"));
                        System.out.println("Expiry: " + rs.getDate("expiry_date"));

                    } else {
                        System.out.println("Medicine Not Found!");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching medicine: " + e.getMessage());
        }
    }

    // Search Medicine by Name - Method Overloading
    public void searchMedicine(String name) {

        String sql = "SELECT * FROM medicines WHERE name LIKE ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + name + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    while (rs.next()) {

                        found = true;

                        System.out.println("Medicine ID: " + rs.getInt("medicine_id"));
                        System.out.println("Name: " + rs.getString("name"));
                        System.out.println("Category: " + rs.getString("category"));
                        System.out.println("Price: " + rs.getDouble("price"));
                        System.out.println("Quantity: " + rs.getInt("quantity"));
                        System.out.println("----------------------");
                    }

                    if (!found) {
                        System.out.println("Medicine Not Found!");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching medicine: " + e.getMessage());
        }
    }

    // Update Medicine
    public void updateMedicine(int id, double price, int quantity) {

        String sql = "UPDATE medicines SET price=?, quantity=? WHERE medicine_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setDouble(1, price);
                ps.setInt(2, quantity);
                ps.setInt(3, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Medicine Updated Successfully!");
                } else {
                    System.out.println("Medicine Not Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error updating medicine: " + e.getMessage());
        }
    }

    // Delete Medicine
    public void deleteMedicine(int id) {

        String sql = "DELETE FROM medicines WHERE medicine_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Medicine Deleted Successfully!");
                } else {
                    System.out.println("Medicine Not Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error deleting medicine: " + e.getMessage());
        }
    }
}
