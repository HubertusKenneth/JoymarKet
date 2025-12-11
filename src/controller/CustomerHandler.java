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
            return "Amount must be numeric";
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
    
    private static String generateCustomerId() {

        // Query Mengambil idUser terakhir yang memiliki role Customer.
        String query = "SELECT idUser FROM users WHERE role = 'Customer' ORDER BY idUser DESC LIMIT 1";

        try {
            // Menyiapkan statement untuk menjalankan query.
            PreparedStatement ps = Database.getConnection().prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                // Mengambil ID terakhir milik customer.
                String lastId = rs.getString("idUser");

                // Memastikan karakter kedua ID adalah angka (misal C001).
                if (lastId.length() > 1 && Character.isDigit(lastId.charAt(1))) {
                    int num = Integer.parseInt(lastId.substring(1));
                    num++;

                    // Mengembalikan ID baru dengan format Cxxx.
                    return "C" + String.format("%03d", num);
                }
            }
        } catch (Exception e) {
            // Jika terjadi kesalahan, tampilkan error dan kembalikan ID awal.
            e.printStackTrace();
            return "C001";
        }

        // Jika belum ada customer sama sekali, ID pertama adalah C001.
        return "C001";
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
}
