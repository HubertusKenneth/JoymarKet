package controller;

import model.OrderHeader;
import utils.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderHandler {

    private static OrderHeader mapOrderHeader(ResultSet rs) throws SQLException {
        return new OrderHeader(
        		rs.getString("idOrder"),
                rs.getString("idCustomer"), 
                rs.getString("idPromo"),
                rs.getString("status"),
                rs.getTimestamp("orderedAt") != null ? rs.getTimestamp("orderedAt").toLocalDateTime() : null, 
                rs.getDouble("totalAmount")
        );
    }
    
    public static List<OrderHeader> getOrdersAwaitingAssignment() {
        List<OrderHeader> orders = new ArrayList<>();
        String query = "SELECT oh.* FROM orderheader oh JOIN delivery d ON oh.idOrder = d.idOrder WHERE d.deliveryStatus = 'Awaiting Assignment'";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                orders.add(mapOrderHeader(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
   
    public static List<OrderHeader> getAllOrders() {
        List<OrderHeader> orders = new ArrayList<>();
        String query = "SELECT * FROM orderheader";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                orders.add(mapOrderHeader(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public static List<OrderHeader> getCustomerOrders(String idCustomer) {
        List<OrderHeader> orders = new ArrayList<>();
        String query = "SELECT * FROM orderheader WHERE userID = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, idCustomer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrderHeader(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public static OrderHeader getOrderHeader(String idOrder) {
        String query = "SELECT * FROM orderheader WHERE idOrder = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, idOrder);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrderHeader(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    

    public static OrderHeader getCustomerOrderHeader(String idOrder, String idCustomer) {
        String query = "SELECT * FROM orderheader WHERE idOrder = ? AND userID = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, idOrder);
            ps.setString(2, idCustomer);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrderHeader(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String editOrderHeaderStatus(String idOrder, String status) {
        if (idOrder == null || status == null) return "Order ID and status cannot be null.";
        
        String sql = "UPDATE orderheader SET status = ? WHERE idOrder = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, status);
            ps.setString(2, idOrder);
            
            if (ps.executeUpdate() > 0) {
                return "SUCCESS";
            } else {
                return "Order not found or update failed.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error: " + e.getMessage();
        }
    }

    public static String checkout(String idOrder, String idPromo) {
        System.out.println("LOG: Checkout logic for " + idOrder + " is highly complex and requires transaction management.");
        return "SUCCESS"; // Placeholder success
    }
}