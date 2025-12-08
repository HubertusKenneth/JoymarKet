package controller;
import java.sql.*;
import java.util.ArrayList;

import model.Courier;
import utils.Database;

public class CourierHandler {
	public static ArrayList<Courier> getAllCouriers() { // Method getAllCouriers() dari diagram
        ArrayList<Courier> courierList = new ArrayList<>();
        String query = "SELECT u.*, c.vehicleType, c.vehiclePlate " +
                "FROM users u JOIN couriers c ON u.userID = c.userID " +
                "WHERE u.role = 'Courier'";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
            	Courier courier = new Courier(
                        rs.getString("userID"),
                        rs.getString("fullName"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("vehicleType"),
                        rs.getString("vehiclePlate")
                );
                courierList.add(courier);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all couriers: " + e.getMessage());
        }
        return courierList;
    }
	
	public Courier getCourier(String idCourier) {
        String query = "SELECT * FROM couriers WHERE userID = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, idCourier);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Courier(
                        rs.getString("userID"),
                        rs.getString("fullName"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("vehicleType"),
                        rs.getString("vehiclePlate")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil data kurir dengan ID " + idCourier + ": " + e.getMessage());
        }
        return null; 
    }
	
	public static String assignCourierToOrder(String orderId, String courierId) {
        if (orderId == null || courierId == null || orderId.isEmpty() || courierId.isEmpty()) {
            return "Order ID and Courier ID cannot be empty.";
        }
        
        String sql = "UPDATE delivery SET courierID = ?, deliveryStatus = 'Assigned' WHERE idOrder = ? AND deliveryStatus != 'Delivered' AND deliveryStatus != 'Cancelled'";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courierId);
            ps.setString(2, orderId);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                return "SUCCESS";
            } else {
                return "Order not found or already assigned/completed.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error during courier assignment: " + e.getMessage();
        }
    }
}

