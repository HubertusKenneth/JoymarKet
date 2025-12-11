package controller;

import utils.Database;
import utils.Users;
import java.sql.*;

import model.User;

public class UserHandler {

	private static String generateCustomerId() {
		// Query untuk mendapatkan ID Customer terbesar saat ini
		String query = "SELECT idUser FROM users WHERE idUser LIKE 'C%' ORDER BY idUser DESC LIMIT 1";
		try {
			PreparedStatement ps = Database.getConnection().prepareStatement(query);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				String lastId = rs.getString("idUser");
				// Mengambil bagian numerik dan menambah 1
				int num = Integer.parseInt(lastId.substring(1)) + 1;
				// Mengembalikan format ID baru dengan padding nol (C001, C002, dst.)
				return String.format("C%03d", num);
			}
		} catch (Exception e) {
			e.printStackTrace();
            // Jika terjadi error (misalnya NumberFormatException karena ID rusak), 
            // kita akan memulai dari C004 (sehingga next ID adalah C005 jika C004 sudah ada)
            return "C004";
		}
        
		// Jika tidak ada data customer SAMA SEKALI (rs.next() false), 
		// ID pertama yang akan dihasilkan adalah C004.
        // ID user berikutnya (setelah C004 di-insert) akan menjadi C005.
		return "C004"; 
	}

	public static String register(String fullName, String email, String password, String confirmPassword, String phone,
			String address) {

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


		if (phone.isEmpty()) {
            return "Phone must be filled";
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
			// Cek apakah email terdaftar
			String check = "SELECT * FROM users WHERE email = ?";
			PreparedStatement cek = Database.getConnection().prepareStatement(check);
			cek.setString(1, email);
			if (cek.executeQuery().next())
				return "Email already registered";

			// Generate ID baru
			String id = generateCustomerId();

			// Masukkan data ke tabel users
			String query = "INSERT INTO users VALUES (?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement ps = Database.getConnection().prepareStatement(query);
			ps.setString(1, id);
			ps.setString(2, fullName);
			ps.setString(3, email);
			ps.setString(4, password);
			ps.setString(5, phone);
			ps.setString(6, address);
			ps.setString(7, "Customer");
			ps.executeUpdate();

			// Masukkan data ke tabel customers (inisialisasi saldo 0)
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
