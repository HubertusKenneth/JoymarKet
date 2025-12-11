package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.CartItem;
import model.OrderDetail;
import model.OrderHeader;
import model.Product;
import model.Promo;
import utils.Database;

public class OrderHandler {

	// Metode helper untuk memetakan (map) ResultSet menjadi objek OrderHeader. Memastikan konversi tipe data yang benar (misalnya Timestamp ke LocalDateTime).
	private static OrderHeader mapOrderHeader(ResultSet rs) throws SQLException {
		return new OrderHeader(rs.getString("idOrder"), rs.getString("idCustomer"), rs.getString("idPromo"),
				rs.getString("status"),
				// Konversi java.sql.Timestamp ke java.time.LocalDateTime
				rs.getTimestamp("orderedAt") != null ? rs.getTimestamp("orderedAt").toLocalDateTime() : null,
				rs.getDouble("totalAmount"));
	}

	// Mengambil daftar semua pesanan yang status pengirimannya ('deliveryStatus') adalah 'Awaiting Assignment', menggunakan JOIN dengan tabel 'delivery' untuk memfilter status.
	public static List<OrderHeader> getOrdersAwaitingAssignment() {
		List<OrderHeader> orders = new ArrayList<>();
		// Query JOIN untuk mendapatkan OrderHeader yang memiliki Delivery dengan status 'Awaiting Assignment'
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

	// Mengambil semua record OrderHeader dari database.
	public static List<OrderHeader> getAllOrders() {
		List<OrderHeader> orders = new ArrayList<>();
		// Mengambil daftar pesanan yang dibuat oleh pelanggan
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

	// Mengambil daftar pesanan berdasarkan ID Customer tertentu.
	public static List<OrderHeader> getCustomerOrders(String idCustomer) {
		List<OrderHeader> orders = new ArrayList<>();
		// Filter berdasarkan(idCustomer)
	    String query = "SELECT * FROM orderheader WHERE idCustomer = ?";


		try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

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

	// Mengambil satu objek OrderHeader berdasarkan idOrder-nya.
	public static OrderHeader getOrderHeader(String idOrder) {
		String query = "SELECT * FROM orderheader WHERE idOrder = ?";

		try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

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

	public static OrderHeader getCustomerOrderHeader(String idCustomer) {
		// Memfilter berdasarkan ID Customer, dan mengurutkan berdasarkan waktu (orderedAt) secara DESC, lalu ambil LIMIT 1 (pesanan terbaru).
		String query = "SELECT * FROM orderheader WHERE idCustomer = ? ORDER BY orderedAt DESC LIMIT 1";

	    try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

	        ps.setString(1, idCustomer);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	            	return mapOrderHeader(rs);
	            }
	        }
	    } catch (SQLException e) {
	    	System.err.println("Error for customer: " + idCustomer);
	        e.printStackTrace();
	    }
	    return null;
	}

	// Mengubah status pesanan (OrderHeader) berdasarkan idOrder.
	public static String editOrderHeaderStatus(String idOrder, String status) {
		// Memeriksa apakah ID Order atau Status yang dimasukkan adalah null.
		if (idOrder == null || status == null)
			return "Order ID and status cannot be null.";

		// Query UPDATE untuk mengubah kolom 'status' di tabel 'orderheader' berdasarkan 'idOrder' yang spesifik.
		String sql = "UPDATE orderheader SET status = ? WHERE idOrder = ?";

		// Memastikan Connection dan PreparedStatement tertutup secara otomatis (menghemat resource).
		try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			// Set parameter ke dalam PreparedStatement
			ps.setString(1, status);
			ps.setString(2, idOrder);

			if (ps.executeUpdate() > 0) { // Cek apakah ada baris yang terpengaruh
				return "SUCCESS";
			} else {
				return "Order not found or update failed.";
			}
		} catch (SQLException e) {
			e.printStackTrace();
			return "Database error: " + e.getMessage();
		}
	}
	
	// Membuat order header baru
	public static String createOrderHeader(String idCustomer, String idPromo, double totalAmount) {
		try (Connection conn = Database.getConnection()) {
			if (conn == null) {
				System.out.println("Database connection failed!");
				return null;
			}
			
			// Mengambil idOrder terakhir untuk generate ID baru dengan format 0xxx
			String lastIdQuery = "SELECT idOrder FROM orderheader ORDER BY idOrder DESC LIMIT 1";
			PreparedStatement psId = conn.prepareStatement(lastIdQuery);
			ResultSet rsId = psId.executeQuery();
			String idOrder = "O001";
			if (rsId.next()) {
				try {
					String lastId = rsId.getString("idOrder");
					int num = Integer.parseInt(lastId.substring(1)) + 1; // asumsi format Oxxx
					idOrder = String.format("O%03d", num);
				} catch (NumberFormatException e) {
					System.out.println("Warning: last order ID format invalid, default to O001");
				}
			}
			
			// Insert data order header baru
			String insert = "INSERT INTO orderheader (idOrder, idCustomer, idPromo, status, orderedAt, totalAmount) VALUES (?, ?, ?, ?, NOW(), ?)";
			PreparedStatement ps = conn.prepareStatement(insert);
			ps.setString(1, idOrder);
			ps.setString(2, idCustomer);

			if (idPromo == null || idPromo.isEmpty()) {
				ps.setNull(3, java.sql.Types.VARCHAR);
			} else {
				ps.setString(3, idPromo);
			}

			ps.setString(4, "Awaiting Assignment");
			ps.setDouble(5, totalAmount);

			System.out.println("Inserting order: idOrder=" + idOrder + ", customer=" + idCustomer + ", promo=" + idPromo
					+ ", total=" + totalAmount);

			int res = ps.executeUpdate();
			if (res > 0) {
				return idOrder;
			} else {
				System.out.println("Insert failed!");
				return null;
			}

		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	// Menyimpan detail produk yang dibeli ke dalam tabel orderdetail
	public static boolean createOrderDetail(String idOrder, String idProduct, int qty) {
		try (Connection conn = Database.getConnection()) {
			// Insert setiap produk dari cart ke orderdetail
			String insert = "INSERT INTO orderdetail (idOrder, idProduct, quantity) VALUES (?, ?, ?)";
			PreparedStatement ps = conn.prepareStatement(insert);
			ps.setString(1, idOrder);
			ps.setString(2, idProduct);
			ps.setInt(3, qty);

			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	// Menjalankan seluruh proses checkout
	public static String checkout(String idCustomer, String promoCode) {
		try (Connection conn = Database.getConnection()) {
			// Mengambil semua item dalam cart, jika cart kosong return message
			ArrayList<CartItem> cartItems = CartItemHandler.getCartItems(idCustomer);
			if (cartItems.isEmpty()) {
				return "Cart is empty.";
			}
			
			// Menghitung total harga sebelum diskon
			double totalPrice = 0;
			for (CartItem item : cartItems) {
				Product product = ProductHandler.getProduct(item.getIdProduct());
				if (product == null)
					return "Product " + item.getIdProduct() + " not found.";
				totalPrice += product.getPrice() * item.getCount();
			}
			
			// Menghitung diskon jika promo valid
			double discount = 0;
			if (promoCode != null && !promoCode.isEmpty()) {
				Promo promo = PromoHandler.getPromo(promoCode);
				if (promo == null)
					return "Promo code not found.";

				double discountPercentage = promo.getDiscountPercentage();
				discount = totalPrice * (discountPercentage / 100.0);
			}
			double finalPrice = totalPrice - discount;
			
			// Memeriksa apakah saldo cukup
			double currentBalance = CustomerHandler.getBalance(idCustomer);
			if (currentBalance < finalPrice) {
				return "Insufficient balance.";
			}
			
			// Membuat order header
			String idOrder = createOrderHeader(idCustomer, promoCode, finalPrice);
			if (idOrder == null)
				return "Failed to create order.";
			
			// Insert detail order dan update stock
			for (CartItem item : cartItems) {
				boolean detailCreated = createOrderDetail(idOrder, item.getIdProduct(), item.getCount());
				if (!detailCreated)
					return "Failed to create order detail for " + item.getIdProduct();

				Product product = ProductHandler.getProduct(item.getIdProduct());
				int newStock = product.getStock() - item.getCount();
				String stockResult = ProductHandler.editProductStock(item.getIdProduct(), newStock);
				if (!stockResult.equals("SUCCESS"))
					return "Failed to update stock for " + item.getIdProduct();
			}
			
			// Mengurangi saldo customer
			double newBalance = currentBalance - finalPrice;
			String updateBalanceSQL = "UPDATE customers SET balance = ? WHERE idCustomer = ?";
			try (PreparedStatement ps = conn.prepareStatement(updateBalanceSQL)) {
				ps.setDouble(1, newBalance);
				ps.setString(2, idCustomer);
				ps.executeUpdate();
			}
			
			// Menghapus item dari cart setelah checkout
			for (CartItem item : cartItems) {
				CartItemHandler.deleteCartItem(idCustomer, item.getIdProduct());
			}
			
			// Membuat delivery untuk order ini
			String deliveryResult = DeliveryHandler.createDelivery(idOrder);
			if (!deliveryResult.equals("SUCCESS")) {
				return "Failed to create delivery record.";
			}

			return "SUCCESS";

		} catch (Exception e) {
			e.printStackTrace();
			return "Database error: " + e.getMessage();
		}
	}
	
	public static List<OrderDetail> getOrderDetail(String idOrder) {
	    List<OrderDetail> details = new ArrayList<>();

	    // Query menggunakan parameterized statement untuk mencegah SQL Injection.
	    String query = "SELECT * FROM orderdetail WHERE idOrder = ?";

	    try (Connection conn = Database.getConnection();
	         PreparedStatement ps = conn.prepareStatement(query)) {
	        ps.setString(1, idOrder); 
	        try (ResultSet rs = ps.executeQuery()) {

	        	// Membuat objek OrderDetail dari data baris tabel dan memasukkannya ke list.
	            while (rs.next()) {
	                details.add(new OrderDetail(
	                    rs.getString("idOrder"),
	                    rs.getString("idProduct"),
	                    rs.getInt("quantity")
	                ));
	            }
	        }

	        //Menampilkan error jika terjadi masalah pada DB.
	    } catch (SQLException e) {
	        e.printStackTrace(); 
	    }

	    return details; 
	}

	
	public static List<OrderDetail> getCustomerOrderDetail(String idCustomer, String idOrder) {
	    List<OrderDetail> details = new ArrayList<>();

	    // Query untuk menggabungkan orderdetail dan orderheader untuk memastikan order benar-benar milik customer yang login.
	    String query =
	        "SELECT od.* FROM orderdetail od " +
	        "JOIN orderheader oh ON od.idOrder = oh.idOrder " +
	        "WHERE oh.idCustomer = ? AND od.idOrder = ?";

	    try (Connection conn = Database.getConnection();
	         PreparedStatement ps = conn.prepareStatement(query)) {

	    	// Parameter pertama untuk memfilter order sesuai pemilik customer.
	        ps.setString(1, idCustomer); 

	        // Parameter kedua memastikan hanya detail untuk order tertentu yang diambil.
	        ps.setString(2, idOrder);     

	        try (ResultSet rs = ps.executeQuery()) {

	        	// Membuat instance OrderDetail dari data database lalu menambahkannya ke list.
	            while (rs.next()) {
	                details.add(new OrderDetail(
	                    rs.getString("idOrder"),
	                    rs.getString("idProduct"),
	                    rs.getInt("quantity")
	                ));
	            }
	        }

	        // Menampilkan error jika terjadi kegagalan query
	    } catch (SQLException e) {
	        e.printStackTrace(); 
	    }

	    return details; 
	}



}