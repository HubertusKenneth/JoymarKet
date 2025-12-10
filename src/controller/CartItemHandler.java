package controller;

import model.CartItem;
import utils.Database;

import java.sql.*;
import java.util.ArrayList;

public class CartItemHandler {
	//Mengambil seluruh item yang ada di cart customer berdasarkan idCustomer
	public static ArrayList<CartItem> getCartItems(String idCustomer) {
		ArrayList<CartItem> items = new ArrayList<>();

		try {
			Connection conn = Database.getConnection();
			String query = "SELECT * FROM cartitem WHERE idCustomer = ?";
			PreparedStatement ps = conn.prepareStatement(query);
			ps.setString(1, idCustomer);
			ResultSet rs = ps.executeQuery();
			
			// Menambahkan semua hasil query ke list
			while (rs.next()) {
				items.add(new CartItem(rs.getString("idCustomer"), rs.getString("idProduct"), rs.getInt("count")));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return items;
	}
	
	// Menambahkan item baru ke dalam cart
	public static String createCartItem(String idCustomer, String idProduct, int count) {
		if (count <= 0) {
			return "Quantity must be more than 0.";
		}

		try {
			// Memeriksa apakah produk sudah ada di dalam cart customer
			Connection conn = Database.getConnection();
			String check = "SELECT * FROM cartitem WHERE idCustomer = ? AND idProduct = ?";
			PreparedStatement psCheck = conn.prepareStatement(check);
			psCheck.setString(1, idCustomer);
			psCheck.setString(2, idProduct);
			ResultSet rs = psCheck.executeQuery();

			if (rs.next()) {
				return "This product is already in your cart!";
			}
			
			// Insert item ke cart
			String insert = "INSERT INTO cartitem VALUES (?, ?, ?)";
			PreparedStatement psInsert = conn.prepareStatement(insert);
			psInsert.setString(1, idCustomer);
			psInsert.setString(2, idProduct);
			psInsert.setInt(3, count);

			psInsert.executeUpdate();

			return "SUCCESS";

		} catch (Exception e) {
			e.printStackTrace();
			return "Database error.";
		}
	}
	
	// Menghapus item dari cart
	public static String deleteCartItem(String idCustomer, String idProduct) {
		try {
			Connection conn = Database.getConnection();
			String delete = "DELETE FROM cartitem WHERE idCustomer = ? AND idProduct = ?";
			PreparedStatement ps = conn.prepareStatement(delete);
			ps.setString(1, idCustomer);
			ps.setString(2, idProduct);
			ps.executeUpdate();
			return "SUCCESS";
		} catch (Exception e) {
			e.printStackTrace();
			return "Database error.";
		}
	}
	
	// Mengedit jumlah item pada cart
	public static String editCartItem(String idCustomer, String idProduct, int count) {

		if (count <= 0) {
			return "Quantity must be more than 0.";
		}

		try {
			Connection conn = Database.getConnection();
			String update = "UPDATE cartitem SET count = ? WHERE idCustomer = ? AND idProduct = ?";
			PreparedStatement ps = conn.prepareStatement(update);
			ps.setInt(1, count);
			ps.setString(2, idCustomer);
			ps.setString(3, idProduct);
			ps.executeUpdate();
			return "SUCCESS";

		} catch (Exception e) {
			e.printStackTrace();
			return "Database error.";
		}
	}
}
