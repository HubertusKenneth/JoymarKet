package controller;

import model.Product;
import java.sql.*;
import java.util.*;

import utils.Database;


public class ProductHandler {

    public static String editProductStock(String idProduct, int newStock) {
        if (idProduct == null || idProduct.isEmpty()) {
            return "Product ID cannot be empty.";
        }
        if (newStock < 0) {
            return "Stock must be zero or positive.";
        }

        String sql = "UPDATE product SET stock = ? WHERE idProduct = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newStock);
            ps.setString(2, idProduct);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                return "SUCCESS";
            } else {
                return "Product not found or update failed.";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error during stock update: " + e.getMessage();
        }
    }

    public static Product getProduct(String idProduct) {
        String query = "SELECT * FROM product WHERE idProduct = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, idProduct);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                        rs.getString("idProduct"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock"),
                        rs.getString("category")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                products.add(new Product(
                    rs.getString("idProduct"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"),
                    rs.getString("category")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }
    
    public static List<Product> getAvailableProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM product WHERE stock > 0";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                products.add(new Product(
                    rs.getString("idProduct"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"),
                    rs.getString("category")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }
}