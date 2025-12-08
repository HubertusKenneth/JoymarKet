package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.CartItem;
import model.OrderHeader;
import model.Product;
import model.Promo;
import utils.Database;

public class OrderHandler {

	private static OrderHeader mapOrderHeader(ResultSet rs) throws SQLException {
		return new OrderHeader(rs.getString("idOrder"), rs.getString("idCustomer"), rs.getString("idPromo"),
				rs.getString("status"),
				rs.getTimestamp("orderedAt") != null ? rs.getTimestamp("orderedAt").toLocalDateTime() : null,
				rs.getDouble("totalAmount"));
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

	public static OrderHeader getCustomerOrderHeader(String idOrder, String idCustomer) {
		String query = "SELECT * FROM orderheader WHERE idOrder = ? AND userID = ?";

		try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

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
		if (idOrder == null || status == null)
			return "Order ID and status cannot be null.";

		String sql = "UPDATE orderheader SET status = ? WHERE idOrder = ?";

		try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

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

	public static String createOrderHeader(String idCustomer, String idPromo, double totalAmount) {
		try (Connection conn = Database.getConnection()) {
			if (conn == null) {
				System.out.println("Database connection failed!");
				return null;
			}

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

	public static boolean createOrderDetail(String idOrder, String idProduct, int qty) {
		try (Connection conn = Database.getConnection()) {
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

	public static String checkout(String idCustomer, String promoCode) {
		try (Connection conn = Database.getConnection()) {
			ArrayList<CartItem> cartItems = CartItemHandler.getCartItems(idCustomer);
			if (cartItems.isEmpty()) {
				return "Cart is empty.";
			}

			double totalPrice = 0;
			for (CartItem item : cartItems) {
				Product product = ProductHandler.getProduct(item.getIdProduct());
				if (product == null)
					return "Product " + item.getIdProduct() + " not found.";
				totalPrice += product.getPrice() * item.getCount();
			}

			double discount = 0;
			if (promoCode != null && !promoCode.isEmpty()) {
				Promo promo = PromoHandler.getPromo(promoCode);
				if (promo == null)
					return "Promo code not found.";

				double discountPercentage = promo.getDiscountPercentage();
				discount = totalPrice * (discountPercentage / 100.0);
			}
			double finalPrice = totalPrice - discount;

			double currentBalance = CustomerHandler.getBalance(idCustomer);
			if (currentBalance < finalPrice) {
				return "Insufficient balance.";
			}

			String idOrder = createOrderHeader(idCustomer, promoCode, finalPrice);
			if (idOrder == null)
				return "Failed to create order.";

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

			double newBalance = currentBalance - finalPrice;
			String updateBalanceSQL = "UPDATE customers SET balance = ? WHERE customerID = ?";
			try (PreparedStatement ps = conn.prepareStatement(updateBalanceSQL)) {
				ps.setDouble(1, newBalance);
				ps.setString(2, idCustomer);
				ps.executeUpdate();
			}

			for (CartItem item : cartItems) {
				CartItemHandler.deleteCartItem(idCustomer, item.getIdProduct());
			}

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

}