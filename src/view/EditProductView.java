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

    private final VBox view;
    private final TableView<Product> productTable = new TableView<>();
    private final TextField stockField = new TextField();
    private final Label messageLabel = new Label("");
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
        idCol.setCellValueFactory(new PropertyValueFactory<>("idProduct"));
        idCol.setPrefWidth(60);

        TableColumn<Product, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Current Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        stockCol.setPrefWidth(100);
        
        productTable.getColumns().addAll(idCol, nameCol, priceCol, stockCol);
        
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedProduct = newSelection;
                stockField.setText(String.valueOf(newSelection.getStock()));
                messageLabel.setText("Selected: " + newSelection.getName());
                messageLabel.setTextFill(Color.DARKBLUE);
            }
        });

        Label formTitle = new Label("Edit Product Stock");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label stockLbl = new Label("New Stock:");
        stockField.setPromptText("Enter new stock quantity");
        
        Button updateBtn = new Button("Update Stock");
        updateBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");

        VBox editForm = new VBox(10);
        editForm.setPadding(new Insets(20));
        editForm.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5;");
        editForm.setAlignment(Pos.TOP_LEFT);
        editForm.getChildren().addAll(formTitle, stockLbl, stockField, updateBtn, messageLabel);
        
        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.getChildren().addAll(productTable, editForm);
        HBox.setHgrow(productTable, Priority.ALWAYS);

        VBox root = new VBox(10, mainContent);
        root.setPadding(new Insets(10));
        
        updateBtn.setOnAction(e -> handleUpdateStock());
        
        return root;
    }

    private void loadProductData() {
        List<Product> products = ProductHandler.getAllProducts(); 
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
            messageLabel.setText("Error: New stock quantity cannot be empty.");
            messageLabel.setTextFill(Color.RED);
            return;
        }
        
        int newStock;
        try {
            newStock = Integer.parseInt(stockText);
        } catch (NumberFormatException ex) {
            messageLabel.setText("Error: Stock must be a valid number.");
            messageLabel.setTextFill(Color.RED);
            return;
        }
        
        String result = ProductHandler.editProductStock(selectedProduct.getIdProduct(), newStock);

        if (result.equals("SUCCESS")) {
            // Display success message
            messageLabel.setText("Stock updated successfully for " + selectedProduct.getName() + "!");
            messageLabel.setTextFill(Color.GREEN);
            loadProductData(); 
        } else {
            messageLabel.setText("Update Failed: " + result);
            messageLabel.setTextFill(Color.RED);
        }
    }
}