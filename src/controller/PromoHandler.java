package controller;

import model.Promo;
import utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class PromoHandler {
	
	// Mengambil semua promo yang tersedia dari database.
	public static ArrayList<Promo> getAllPromos() {
		ArrayList<Promo> promos = new ArrayList<>();

		try {
			Connection conn = Database.getConnection();
			String query = "SELECT * FROM Promo";
			PreparedStatement ps = conn.prepareStatement(query);
			ResultSet rs = ps.executeQuery();
			
			// Memasukkan promo dari query ke list
			while (rs.next()) {
				promos.add(new Promo(rs.getString("idPromo"), rs.getString("code"), rs.getString("headline"),
						rs.getDouble("discountPercentage")));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return promos;
	}
	
	// Mengambil promo berdasarkan kode promo yang diinput.
	public static Promo getPromo(String code) {
		try {
			Connection conn = Database.getConnection();
			String query = "SELECT * FROM Promo WHERE code = ?";
			PreparedStatement ps = conn.prepareStatement(query);
			ps.setString(1, code);
			ResultSet rs = ps.executeQuery();
			
			// Return promo yang diambil
			if (rs.next()) {
				return new Promo(rs.getString("idPromo"), rs.getString("code"), rs.getString("headline"),
						rs.getDouble("discountPercentage"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}
