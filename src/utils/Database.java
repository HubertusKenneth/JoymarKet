package utils;

import java.sql.*;

public class Database {
//    private static Connection connection;
//
//    public static Connection getConnection() {
//        try {
//            if (connection == null) {
//                String url = "jdbc:mysql://localhost:3306/JoymarKet";
//                String user = "root";
//                String pass = "";
//                connection = DriverManager.getConnection(url, user, pass);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return connection;
//    }
	private static final String URL = "jdbc:mysql://localhost:3306/JoymarKet";
    private static final String USER = "root";
    private static final String PASS = "";
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
