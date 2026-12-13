package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() {

        try {
            String url = "jdbc:mysql://localhost:3306/meditrack_db";
            String user = "root";
            String password = "Lavanyada@14";

            Connection con = DriverManager.getConnection(
                url, user, password
            );

            return con;

        } catch (SQLException e) {

            System.out.println("Database Connection Failed!");
            System.out.println("Error: " + e.getMessage());

            return null;
        }
    }
}
