package controller;

import model.Product;
import java.sql.*;
import java.util.*;

import utils.Database;


public class ProductHandler {

	// Metode untuk mengedit/update jumlah stock suatu produk
    public static String editProductStock(String idProduct, int newStock) {
        if (idProduct == null || idProduct.isEmpty()) {
            return "Product ID cannot be empty.";
        }
        // Validasi
        if (newStock < 0) {
            return "Stock must be zero or positive.";
        }

        // Query untuk UPDATE kolom 'stock' untuk produk dengan 'idProduct' tertentu
        String sql = "UPDATE product SET stock = ? WHERE idProduct = ?";
        
        // Penutupan Connection dan PreparedStatement secara otomatis.
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

        	// Set parameter ke dalam PreparedStatement
            ps.setInt(1, newStock);
            ps.setString(2, idProduct);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                return "SUCCESS";
            } else {
                return "Product not found or update failed.";
            }

        } catch (SQLException e) {
        	// Menangkap semua pengecualian SQL (misalnya, masalah koneksi atau query).
            e.printStackTrace();
            return "Database error during stock update: " + e.getMessage();
        }
    }

    // Metode untuk mengambil satu objek Product berdasarkan ID-nya.
    public static Product getProduct(String idProduct) {
    	// Query untuk SELECT semua kolom dari tabel 'product' berdasarkan 'idProduct'.
        String query = "SELECT * FROM product WHERE idProduct = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, idProduct);
            
            // Eksekusi SELECT query dan menggunakan try-catch untuk ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                	// Jika data ditemukan (rs.next() true), buat objek Product barudengan data yang diambil dari ResultSet.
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
        return null; // Mengembalikan null jika produk tidak ditemukan atau terjadi error
    }
    
    // Metode untuk mengambil semua daftar produk yang ada di database.
    public static List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        // Query untuk mengambil semua produk tanpa filter.
        String query = "SELECT * FROM product";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
            	// Lakukan looping (iterasi) selama masih ada baris data.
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
    
    // Metode untuk mengambil daftar produk yang stoknya masih tersedia (lebih dari 0)
    public static List<Product> getAvailableProducts() {
        List<Product> products = new ArrayList<>();
        // Filter produk di mana nilai kolom 'stock' lebih besar dari 0.
        String query = "SELECT * FROM product WHERE stock > 0";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
            	// Lakukan looping dan tambahkan produk yang tersedia ke list.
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
        return products; // Mengembalikan daftar produk yang stoknya tersedia.
    }
}