package medicaltesttrackingsystem;

import java.sql.Connection;

public class TestDBConnection {

    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("DATABASE CONNECTED SUCCESSFULLY!");
            System.out.println("Connection closed.");
        } catch (Exception e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            e.printStackTrace();
        }
    }
}
