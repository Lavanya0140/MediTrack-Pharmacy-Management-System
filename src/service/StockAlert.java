package service;


import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import database.DBConnection;

public class StockAlert extends Thread {

    public void run() {

        System.out.println("Stock Alert Thread Started");

        try {
            Connection con = DBConnection.getConnection();

            if (con == null) {
                System.out.println("Database connection failed.");
                return;
            }

            String sql = "SELECT name, quantity FROM medicines WHERE quantity <= 10";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                System.out.println(
                    "LOW STOCK ALERT: " + rs.getString("name")
                    + " - Remaining: " + rs.getInt("quantity")
                );
            }

            rs.close();
            stmt.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Stock Alert Error: " + e.getMessage());
        }
    }
}
