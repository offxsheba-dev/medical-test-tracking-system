package medicaltesttrackingsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/medical_test_tracking_system";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Change if your MySQL root account has a password.

    public static Connection getConnection() throws SQLException {
        try {
            // Driver class for the Connector/J 5.1.48 currently installed in this project.
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J was not found. Check the project Libraries.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
