package controller;

import utils.Database;
import utils.Users;
import java.sql.*;

public class UserHandler {

    private static String generateCustomerId() {
        String query = "SELECT userID FROM users WHERE userID LIKE 'C%' ORDER BY userID DESC LIMIT 1";
        try {
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String lastId = rs.getString("userID");
                int num = Integer.parseInt(lastId.substring(1)) + 1;
                return String.format("C%03d", num);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "C001"; 
    }

    public static String register(String fullName, String email, String password,
                                  String confirmPassword, String phone,
                                  String address, String gender) {

    	 if (fullName.isEmpty()) {
             return "Full name must be filled";
         }

         if (email.isEmpty()) {
             return "Email must be filled";
         }

         if (!email.endsWith("@gmail.com")) {
             return "Email must end with @gmail.com";
         }

         if (password.length() < 6) {
             return "Password must be at least 6 characters";
         }

         if (!password.equals(confirmPassword)) {
             return "Confirm password must match";
         }

         if (!phone.matches("\\d+")) {
             return "Phone must be numeric";
         }

         if (phone.length() < 10 || phone.length() > 13) {
             return "Phone must be 10–13 digits";
         }

         if (address.isEmpty()) {
             return "Address must be filled";
         }

         if (gender == null) {
             return "Gender must be chosen";
         }


        try {
            String check = "SELECT * FROM users WHERE email = ?";
            PreparedStatement cek = Database.getConnection().prepareStatement(check);
            cek.setString(1, email);
            if (cek.executeQuery().next())
                return "Email already registered";

            String id = generateCustomerId();

            String query = "INSERT INTO users VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ps.setString(1, id);
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, phone);
            ps.setString(6, address);
            ps.setString(7, gender);
            ps.setString(8, "Customer");
            ps.executeUpdate();

            String query2 = "INSERT INTO customers VALUES (?, ?)";
            PreparedStatement ps2 = Database.getConnection().prepareStatement(query2);
            ps2.setString(1, id);
            ps2.setDouble(2, 0);
            ps2.executeUpdate();

            return "SUCCESS";

        } catch (Exception e) {
            e.printStackTrace();
            return "Database error";
        }
    }

    public static boolean login(String email, String password) {
//        try {
//            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
//            PreparedStatement ps = Database.getConnection().prepareStatement(query);
//            ps.setString(1, email);
//            ps.setString(2, password);
//            ResultSet rs = ps.executeQuery();
//
//            if (rs.next()) {
//                Users.id = rs.getString("userID");
//                Users.fullName = rs.getString("fullName");
//                Users.email = rs.getString("email");
//                Users.role = rs.getString("role");
//                return true;
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
    	try {
            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Store session data in the static utility class
                Users.id = rs.getString("userID");
                Users.fullName = rs.getString("fullName");
                Users.email = rs.getString("email");
                Users.role = rs.getString("role");
                Users.phone = rs.getString("phone"); 
                Users.address = rs.getString("address");
                // Return TRUE to signal successful login and that Users is populated
                return true; 
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Return FALSE if login failed or exception occurred
        return false;
    }
}
