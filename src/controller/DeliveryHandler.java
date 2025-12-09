package controller;

import model.Delivery;
import utils.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryHandler {
	public static List<Delivery> getActiveDeliveriesByCourier(String courierId) {
        List<Delivery> deliveries = new ArrayList<>();
        String query = "SELECT idOrder, courierID, deliveryStatus FROM delivery WHERE courierID = ? AND deliveryStatus != 'Delivered' AND deliveryStatus != 'Cancelled'";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, courierId);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    deliveries.add(new Delivery(
                        rs.getString("idOrder"),
                        rs.getString("courierID"),
                        rs.getString("deliveryStatus")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }
	public static String assignCourierToOrder(String orderId, String courierId) {
        if (orderId == null || courierId == null || orderId.isEmpty() || courierId.isEmpty()) {
            return "Order ID and Courier ID cannot be empty.";
        }

        String sql = "UPDATE delivery SET courierID = ?, deliveryStatus = 'Assigned' WHERE idOrder = ? AND deliveryStatus = 'Awaiting Assignment'";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courierId);
            ps.setString(2, orderId);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                String orderUpdateResult = OrderHandler.editOrderHeaderStatus(orderId, "Assigned");

                if (orderUpdateResult.equals("SUCCESS")) {
                    return "SUCCESS"; 
                } else {
                    System.err.println("Warning: Delivery assigned, but OrderHeader failed to update status.");
                    return "SUCCESS"; 
                }
            } else {
                return "Order not found, or it's already assigned/delivered.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error during courier assignment: " + e.getMessage();
        }
    }
    
	public static String editDeliveryStatus(String orderId, String courierId, String status) {
        if (orderId == null || courierId == null || status == null) {
            return "IDs and Status cannot be null.";
        }

        List<String> allowedStatuses = List.of("Pending", "In Progress", "Delivered");
        if (!allowedStatuses.contains(status)) {
            return "Invalid status selected. Must be one of: " + allowedStatuses;
        }

        String sql = "UPDATE delivery SET deliveryStatus = ? WHERE idOrder = ? AND courierID = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, orderId);
            ps.setString(3, courierId);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                if (status.equals("Delivered")) {
                    OrderHandler.editOrderHeaderStatus(orderId, "Completed");
                } else if (status.equals("In Progress")) {
                    OrderHandler.editOrderHeaderStatus(orderId, "In Delivery");
                }
                
                return "SUCCESS";
            } else {
                return "Delivery record not found.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error during status update: " + e.getMessage();
        }
    }
    public static String createDelivery(String idOrder) {
        String sql = "INSERT INTO delivery (idOrder, courierID, deliveryStatus) VALUES (?, NULL, 'Awaiting Assignment')";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, idOrder);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                return "SUCCESS";
            } else {
                return "Failed to create initial delivery record.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error during creation: " + e.getMessage();
        }
    }

    public static List<Delivery> getAllDeliveries() {
        List<Delivery> deliveries = new ArrayList<>();
        String query = "SELECT idOrder, courierID, deliveryStatus FROM delivery";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                deliveries.add(new Delivery(
                    rs.getString("idOrder"),
                    rs.getString("courierID"),
                    rs.getString("deliveryStatus")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }
    
    public static Delivery getDelivery(String idOrder, String idCourier) {
        String query = "SELECT idOrder, courierID, deliveryStatus FROM delivery WHERE idOrder = ? AND courierID = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, idOrder);
            ps.setString(2, idCourier);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Delivery(
                        rs.getString("idOrder"),
                        rs.getString("courierID"),
                        rs.getString("deliveryStatus")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}