package view;

import controller.CartItemHandler;
import controller.ProductHandler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Product;
import utils.Users;

public class ProductView {
	private BorderPane root;
	private TableView<Product> table;
	private ObservableList<Product> productList;

	public ProductView() {
		root = new BorderPane();
		root.setPadding(new Insets(12));

		Label title = new Label("Available Products");
		title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
		
		// Tabel produk yang tersedia
		table = new TableView<>();
		TableColumn<Product, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getIdProduct()));
		TableColumn<Product, String> nameCol = new TableColumn<>("Name");
		nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));
		TableColumn<Product, Number> priceCol = new TableColumn<>("Price");
		priceCol.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getPrice()));
		TableColumn<Product, Number> stockCol = new TableColumn<>("Stock");
		stockCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getStock()));
		TableColumn<Product, String> catCol = new TableColumn<>("Category");
		catCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCategory()));

		table.getColumns().addAll(idCol, nameCol, priceCol, stockCol, catCol);

		productList = FXCollections.observableArrayList(ProductHandler.getAvailableProducts());
		table.setItems(productList);

		HBox controls = new HBox(8);
		controls.setAlignment(Pos.CENTER_LEFT);
		// Menginput quantity pembelian
		TextField qtyField = new TextField();
		qtyField.setPromptText("Quantity");
		// Tombol menambahkan produk ke cart
		Button addBtn = new Button("Add to Cart");

		controls.getChildren().addAll(new Label("Qty:"), qtyField, addBtn);
		
		// Validasi ketika tombol cart ditekan
		addBtn.setOnAction(e -> {
			Product selected = table.getSelectionModel().getSelectedItem();
			if (selected == null) {
				info("Please select a product first.");
				return;
			}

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

			if (qty > selected.getStock()) {
				info("Quantity cannot exceed available stock.");
				return;
			}
			
			 // Meenambah item ke cart database
			String result = CartItemHandler.createCartItem(Users.getInstance().getId(), selected.getIdProduct(), qty);
			if ("SUCCESS".equals(result)) {
				info("Product added to cart.");
				qtyField.clear();
				refreshProducts();
			} else {
				info(result);
			}
		});

		VBox topBox = new VBox(8, title, table);
		root.setCenter(topBox);
		root.setBottom(controls);
	}

	public Node getView() {
		return root;
	}

	private void refreshProducts() {
		productList.setAll(ProductHandler.getAvailableProducts());
	}

	private void info(String msg) {
		Alert a = new Alert(Alert.AlertType.INFORMATION);
		a.setHeaderText(null);
		a.setContentText(msg);
		a.showAndWait();
	}
}
