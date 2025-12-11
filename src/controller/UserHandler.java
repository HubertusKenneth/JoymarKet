package controller;

import utils.Database;
import utils.Users;
import java.sql.*;

import model.User;

public class UserHandler {

	// Validasi credentials dan inisialisasi sesi
	public static boolean login(String email, String password) {
		try {
			String query = "SELECT * FROM users WHERE email = ? AND password = ?";
			PreparedStatement ps = Database.getConnection().prepareStatement(query);
			ps.setString(1, email);
			ps.setString(2, password);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				// Inisialisasi singleton Users dengan data pengguna
				Users user = Users.getInstance();

				user.setId(rs.getString("idUser"));
				user.setFullName(rs.getString("fullName"));
				user.setEmail(rs.getString("email"));
				user.setRole(rs.getString("role"));
				user.setPhone(rs.getString("phone"));
				user.setAddress(rs.getString("address"));

				return true;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		// Return FALSE if login failed or exception occurred
		return false;
	}

	// Update user profile
	public static String editProfile(String idUser, String fullName, String email, String password, String phone, String address) {
		// Validasi
		if (fullName.isEmpty() || password.length() < 6 || phone.length() < 10 || address.isEmpty()) {
			return "Semua field harus diisi dengan benar.";
		}
		try {
			String query = "UPDATE users SET fullName = ?, email = ?, password = ?, phone = ?, address = ? WHERE idUser = ?";
			PreparedStatement ps = Database.getConnection().prepareStatement(query);

			ps.setString(1, fullName);
			ps.setString(2, email);
			ps.setString(3, password);
			ps.setString(4, phone);
			ps.setString(5, address);
			ps.setString(6, idUser); // WHERE clause

			int rowsAffected = ps.executeUpdate();

			if (rowsAffected > 0) {
				// Update juga singleton Users jika pengguna yang sedang login yang diubah
				Users currentUser = Users.getInstance();
				if (currentUser.getId().equals(idUser)) {
					currentUser.setFullName(fullName);
					currentUser.setEmail(email);
					currentUser.setPhone(phone);
					currentUser.setAddress(address);
					// Password tidak diupdate di singleton karena sensitivitas.
				}
				return "SUCCESS";
			} else {
				return "Pengguna tidak ditemukan atau tidak ada data yang diubah.";
			}

		} catch (Exception e) {
			e.printStackTrace();
			return "Database error saat mengedit profil.";
		}
	}

	// Mengambil detail user dari id
	public static User getUser(String idUser) {
		try {
			String query = "SELECT * FROM users WHERE idUser = ?";
			PreparedStatement ps = Database.getConnection().prepareStatement(query);
			ps.setString(1, idUser);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				// Buat objek User baru menggunakan data dari database
				return new User(rs.getString("idUser"), rs.getString("fullName"), rs.getString("email"),
						rs.getString("password"), rs.getString("phone"), rs.getString("address"), rs.getString("role"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
