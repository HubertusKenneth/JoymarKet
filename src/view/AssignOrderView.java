package view;

import controller.CourierHandler;
import controller.DeliveryHandler; // IMPORTANT: Import the dedicated handler
import controller.OrderHandler;
import model.OrderHeader;
import model.Courier;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.util.List;

public class AssignOrderView {	

    private final VBox view;
    private final TableView<OrderHeader> orderTable = new TableView<>();
    private final ComboBox<String> courierComboBox = new ComboBox<>();
    private final Label messageLabel = new Label("");
    private OrderHeader selectedOrder = null;
    private final List<Courier> availableCouriers;

    public VBox getView() {
        return view;
    }

    public AssignOrderView() {
    	// Mengambil daftar kurir yang tersedia dari database saat inisialisasi
        this.availableCouriers = CourierHandler.getAllCouriers(); 
        this.view = createOrderAssignmentView();
        loadOrderData(); // Memuat daftar pesanan yang statusnya 'Awaiting Assignment'
        // Mengisi ComboBox kurir
        populateCourierComboBox();
    }

    private VBox createOrderAssignmentView() {
    	// --- Kolom Tabel Order ---
        TableColumn<OrderHeader, String> idCol = new TableColumn<>("ID Order");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        idCol.setPrefWidth(80);
        
        // Add columns to display relevant information
        TableColumn<OrderHeader, String> customerIdCol = new TableColumn<>("Customer ID");
        customerIdCol.setCellValueFactory(new PropertyValueFactory<>("idCustomer"));
        
        TableColumn<OrderHeader, Double> totalCol = new TableColumn<>("Total Amount");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        
        TableColumn<OrderHeader, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        orderTable.getColumns().addAll(idCol, customerIdCol, totalCol, statusCol);

        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedOrder = newSelection;
            // Bersihkan pilihan kurir saat pesanan baru dipilih
            courierComboBox.getSelectionModel().clearSelection();
            if (newSelection != null) {
                messageLabel.setText("Selected Order: " + newSelection.getIdOrder() + " (Status: " + newSelection.getStatus() + ")");
                messageLabel.setTextFill(Color.DARKBLUE);
            }
        });

        
        Label formTitle = new Label("Assign Courier to Order");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label courierLbl = new Label("Select Courier:");
        courierComboBox.setPromptText("Choose Courier");
        
        Button assignBtn = new Button("Assign Courier"); 
        assignBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");

        VBox assignForm = new VBox(10);
        assignForm.setPadding(new Insets(20));
        assignForm.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5;");
        assignForm.getChildren().addAll(formTitle, courierLbl, courierComboBox, assignBtn, messageLabel);

        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.getChildren().addAll(orderTable, assignForm);
        // Memastikan tabel mengambil ruang sisa yang tersedia
        HBox.setHgrow(orderTable, Priority.ALWAYS);

        VBox root = new VBox(10, mainContent);
        
        // Menetapkan event handler untuk tombol penugasan
        assignBtn.setOnAction(e -> handleAssignCourier());
        
        return root;
    }

    private void loadOrderData() {
    	// Memanggil OrderHandler untuk mendapatkan data yang difilter
        List<OrderHeader> orders = OrderHandler.getOrdersAwaitingAssignment();
        ObservableList<OrderHeader> data = FXCollections.observableArrayList(orders);
        orderTable.setItems(data);
        
        if (orders.isEmpty()) {
            orderTable.setPlaceholder(new Label("No available orders requiring assignment."));
        }
    }
    // Mengisi ComboBox dengan kurir yang tersedia, menggunakan format "Nama Lengkap (ID Kurir)".
    private void populateCourierComboBox() {
        courierComboBox.getItems().clear();
        if (availableCouriers != null) {
            for (Courier c : availableCouriers) {
                courierComboBox.getItems().add(c.getFullName() + " (" + c.getUserID() + ")"); 
            }
        }
    }

    private void handleAssignCourier() {
    	// Pesanan harus dipilih
        if (selectedOrder == null) {
            messageLabel.setText("Error: Please select an order first.");
            messageLabel.setTextFill(Color.RED);
            return;
        }
        // Kurir harus dipilih
        if (courierComboBox.getSelectionModel().isEmpty()) {
            messageLabel.setText("Error: Please select a courier.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        // Extract CourierID dari string ComboBox (misal "John Doe (C001)" -> "C001")        
        String selectedString = courierComboBox.getSelectionModel().getSelectedItem();
        String courierId = selectedString.substring(selectedString.lastIndexOf("(") + 1, selectedString.lastIndexOf(")"));

        // Memanggil DeliveryHandler untuk penugasan
        String result = DeliveryHandler.assignCourierToOrder(selectedOrder.getIdOrder(), courierId); 

        // Feedback dan reload data jika berhasil
        if (result.equals("SUCCESS")) {
            messageLabel.setText("SUCCESS! Courier " + courierId + " assigned to Order " + selectedOrder.getIdOrder());
            messageLabel.setTextFill(Color.GREEN);
            loadOrderData(); 
        } else {
        	// Error message jika gagal
            messageLabel.setText("Assignment Failed: " + result);
            messageLabel.setTextFill(Color.RED);
        }
    }
}