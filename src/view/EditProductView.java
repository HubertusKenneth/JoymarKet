package view;

import java.util.*;

import controller.ProductHandler;
import model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class EditProductView {

	// VBox utama yang akan dikembalikan oleh getView()
    private final VBox view;
    // TableView untuk menampilkan daftar produk
    private final TableView<Product> productTable = new TableView<>();
    // TextField untuk input stok baru
    private final TextField stockField = new TextField();
    // Label untuk menampilkan pesan error atau sukses
    private final Label messageLabel = new Label("");
    // Objek produk yang sedang dipilih di tabel
    private Product selectedProduct = null;

    public VBox getView() {
        return view;
    }

    public EditProductView() {
        this.view = createProductManagementView();
        loadProductData();
    }

    private VBox createProductManagementView() {

        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        // Menyambungkan kolom dengan properti 'idProduct' dari objek Product
        idCol.setCellValueFactory(new PropertyValueFactory<>("idProduct"));
        idCol.setPrefWidth(80);

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(120);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Current Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.setPrefWidth(120);

        productTable.getColumns().addAll(idCol, nameCol, priceCol, stockCol);

        // Menambahkan listener untuk mendeteksi perubahan produk yang dipilih.
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedProduct = newSel;
                stockField.setText(String.valueOf(newSel.getStock()));
                messageLabel.setText("Selected: " + newSel.getName());
                messageLabel.setTextFill(Color.DARKBLUE);
            }
        });

        Label formTitle = new Label("Edit Product Stock");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label stockLbl = new Label("New Stock:");
        stockField.setPromptText("Enter new stock quantity");

        Button updateBtn = new Button("Update Stock");
        updateBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        // VBox untuk menampung form edit
        VBox editForm = new VBox(10);
        editForm.setPadding(new Insets(20));
        editForm.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5;");
        editForm.setAlignment(Pos.TOP_LEFT);
        editForm.setMaxWidth(250);
        editForm.getChildren().addAll(formTitle, stockLbl, stockField, updateBtn, messageLabel);

        // HBox untuk menempatkan productTable dan editForm secara horizontal
        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.getChildren().addAll(productTable, editForm);

        // Mengatur agar tabel produk mengambil ruang horizontal yang tersedia
        HBox.setHgrow(productTable, Priority.ALWAYS);

        VBox root = new VBox(10);
        root.getChildren().add(mainContent);

        // Menetapkan aksi untuk tombol update
        updateBtn.setOnAction(e -> handleUpdateStock());

        return root;
    }

    private void loadProductData() {
    	// Memanggil ProductHandler untuk mendapatkan List produk
        List<Product> products = ProductHandler.getAllProducts();
        // Mengkonversi List ke ObservableList yang dibutuhkan oleh TableView
        ObservableList<Product> data = FXCollections.observableArrayList(products);
        productTable.setItems(data);
    }

    private void handleUpdateStock() {

        if (selectedProduct == null) {
            messageLabel.setText("Error: Please select a product first.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        String stockText = stockField.getText().trim();
        if (stockText.isEmpty()) {
            messageLabel.setText("Error: New stock cannot be empty.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        int newStock;
        // Validasi: memastikan input stok adalah bilangan bulat valid
        try {
            newStock = Integer.parseInt(stockText);
        } catch (NumberFormatException ex) {
            messageLabel.setText("Error: Stock must be a valid number.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        // Memanggil ProductHandler untuk melakukan pembaruan stok
        String result = ProductHandler.editProductStock(selectedProduct.getIdProduct(), newStock);

        // Memberikan feedback berdasarkan hasil dari handler
        if (result.equals("SUCCESS")) {
            messageLabel.setText("Stock updated successfully!");
            messageLabel.setTextFill(Color.GREEN);
            // Reload data untuk menampilkan perubahan di tabel
            loadProductData();
        } else {
            messageLabel.setText("Update Failed: " + result);
            messageLabel.setTextFill(Color.RED);
        }
    }
}
