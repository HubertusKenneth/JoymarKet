package view;

import controller.CartItemHandler;
import controller.ProductHandler;
import controller.PromoHandler;
import controller.OrderHandler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.CartItem;
import model.Product;
import model.Promo;
import utils.Users;

public class CartView {
	private BorderPane root;
	private TableView<CartItem> table;
	private ObservableList<CartItem> cartList;

	public CartView() {
		root = new BorderPane();
		root.setPadding(new Insets(12));

		Label title = new Label("Your Cart");
		title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
		
		// Tabel item yang ada di cart
		table = new TableView<>();
		table.setPlaceholder(new Label("No Cart Item Available"));
		TableColumn<CartItem, String> productIdCol = new TableColumn<>("Product ID");
		productIdCol
				.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getIdProduct()));
		TableColumn<CartItem, String> productNameCol = new TableColumn<>("Product Name");
		productNameCol.setCellValueFactory(d -> {
			Product p = ProductHandler.getProduct(d.getValue().getIdProduct());
			return new javafx.beans.property.SimpleStringProperty(p == null ? "-" : p.getName());
		});
		TableColumn<CartItem, Number> countCol = new TableColumn<>("Quantity");
		countCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getCount()));

		table.getColumns().addAll(productIdCol, productNameCol, countCol);

		cartList = FXCollections.observableArrayList(CartItemHandler.getCartItems(Users.getInstance().getId()));
		table.setItems(cartList);

		HBox controls = new HBox(8);
		controls.setAlignment(Pos.CENTER_LEFT);
		TextField qtyField = new TextField();
		qtyField.setPromptText("New quantity");
		Button editBtn = new Button("Edit");
		Button delBtn = new Button("Remove");

		controls.getChildren().addAll(new Label("Qty:"), qtyField, editBtn, delBtn);
		
		// Tombol edit quantity
		editBtn.setOnAction(e -> {
			CartItem sel = table.getSelectionModel().getSelectedItem();
			// Validasi harus ada item yang dipilih untuk melakukan edit
			if (sel == null) {
				info("Select an item first.");
				return;
			}
			// Validasi quantity
			String input = qtyField.getText().trim();
			if (input.isEmpty()) {
				info("Quantity must be filled.");
				return;
			}

			int qty;
			try {
				qty = Integer.parseInt(input);
			} catch (NumberFormatException ex) {
				info("Quantity must be numeric.");
				return;
			}

			if (qty < 1) {
				info("Quantity must be at least 1.");
				return;
			}
			
			// Memeriksa stock produk
			Product prod = ProductHandler.getProduct(sel.getIdProduct());
			if (prod == null) {
				info("Product not found.");
				return;
			}

			if (qty > prod.getStock()) {
				info("Quantity cannot exceed available stock.");
				return;
			}
			
			// Update quantity di cart
			String res = CartItemHandler.editCartItem(Users.getInstance().getId(), sel.getIdProduct(), qty);
			if ("SUCCESS".equals(res)) {
				info("Cart updated.");
				refreshCart();
			} else
				info(res);
		});
		
		// Tombol remove item dari cart
		delBtn.setOnAction(e -> {
			CartItem sel = table.getSelectionModel().getSelectedItem();
			if (sel == null) {
				info("Select an item first.");
				return;
			}
			String res = CartItemHandler.deleteCartItem(Users.getInstance().getId(), sel.getIdProduct());
			if ("SUCCESS".equals(res)) {
				info("Item removed.");
				refreshCart();
			} else
				info(res);
		});

		HBox checkoutBox = new HBox(8);
		checkoutBox.setAlignment(Pos.CENTER_LEFT);
		TextField promoField = new TextField();
		promoField.setPromptText("Enter promo code (optional)");
		Button checkoutBtn = new Button("Checkout");
		checkoutBox.getChildren().addAll(new Label("Promo Code:"), promoField, checkoutBtn);
		
		// Tombol checkout
		checkoutBtn.setOnAction(e -> {
		    String promoCode = promoField.getText().trim();
		    
		 // Validasi untuk kode promo
		    if (!promoCode.isEmpty()) {
		        Promo promo = PromoHandler.getPromo(promoCode);

		        if (promo == null) {
		            info("Invalid Promo Code!");
		            return;
		        }

		        info("Promo Applied: " + promo.getHeadline() + 
		             " (" + promo.getDiscountPercentage() + "% OFF)");
		    }
		    // Proses Checkout
		    String result = OrderHandler.checkout(Users.getInstance().getId(), promoCode);

		    if ("SUCCESS".equals(result)) {
		        info("Checkout successful!");
		        refreshCart();
		    } else {
		        info(result);
		    }
		});


		VBox bottomBox = new VBox(8, controls, checkoutBox);
		root.setBottom(bottomBox);

		VBox centerBox = new VBox(8, title, table);
		root.setCenter(centerBox);
	}

	public Node getView() {
		return root;
	}

	private void refreshCart() {
		cartList.setAll(CartItemHandler.getCartItems(Users.getInstance().getId()));
	}

	private void info(String msg) {
		Alert a = new Alert(Alert.AlertType.INFORMATION);
		a.setHeaderText(null);
		a.setContentText(msg);
		a.showAndWait();
	}
}
