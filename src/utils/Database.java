package utils;

import java.sql.*;

public class Database {
    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null) {
                String url = "jdbc:mysql://localhost:3306/joymarkett";
                String user = "root";
                String pass = "";
                connection = DriverManager.getConnection(url, user, pass);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return connection;
    }
}
