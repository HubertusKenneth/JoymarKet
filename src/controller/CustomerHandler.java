package controller;

import utils.Database;
import java.sql.*;

public class CustomerHandler {

    public static String topUp(String idCustomer, String amountStr) {
        if (amountStr.isEmpty()) {
            return "Amount must be filled";
        }
        try {
            // Coba konversi string ke Long. Jika ini berhasil, berarti string hanya berisi angka.
            Long.parseLong(amountStr); 
        } catch (NumberFormatException e) {
            // Jika NumberFormatException terjadi, berarti string mengandung karakter non-digit.
            return "Phone must be numeric";
        }

        double amount = Double.parseDouble(amountStr);
        
        // nominal minimum
        if (amount < 10000) {
            return "Minimum top up is 10000";
        }
        
        try {
        	// Query untuk menambah saldo ke saldo yang sudah ada di database
            String query = "UPDATE customers SET balance = balance + ? WHERE idCustomer = ?";
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ps.setDouble(1, amount);
            ps.setString(2, idCustomer);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return "Database error";
        }
    }

    public static String updateProfile(String id, String name, String phone, String address) {
        if (name.isEmpty()) {
            return "Name must be filled";
        }
        
		try {
            // Coba konversi string ke Long. Jika ini berhasil, berarti string hanya berisi angka.
            Long.parseLong(phone); 
        } catch (NumberFormatException e) {
            // Jika NumberFormatException terjadi, berarti string mengandung karakter non-digit.
            return "Phone must be numeric";
        }

		if (phone.length() < 10 || phone.length() > 13) {
			return "Phone must be 10–13 digits";
		}

        if (address.isEmpty()) {
            return "Address must be filled";
        }

        try {
        	// Query untuk memperbarui data di tabel users
            String query = "UPDATE users SET fullName=?, phone=?, address=? WHERE idUser=?";
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setString(4, id);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return "Database error";
        }
    }

    public static double getBalance(String idCustomer) {
        try {
        	// Query untuk mendapatkan nilai 'balance' dari tabel customers
            String query = "SELECT balance FROM customers WHERE idCustomer = ?";
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ps.setString(1, idCustomer);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
