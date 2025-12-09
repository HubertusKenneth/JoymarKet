package view;

import controller.DeliveryHandler;
import controller.OrderHandler;
import model.Delivery; 
import model.OrderHeader;
import utils.Users;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.util.ArrayList; 
import java.util.List;
import java.util.stream.Collectors; 

public class UpdateDeliveryStatusView {

    private final VBox view;
    private final TableView<OrderHeader> orderTable = new TableView<>();
    private final ComboBox<String> statusComboBox = new ComboBox<>();
    private final Label messageLabel = new Label("");
    private OrderHeader selectedOrder = null;

    public VBox getView() {
        return view;
    }

    public UpdateDeliveryStatusView() {
        this.view = createStatusUpdateView();
        loadOrderData();
        populateStatusComboBox();
    }

    private VBox createStatusUpdateView() {
        TableColumn<OrderHeader, String> idCol = new TableColumn<>("ID Order");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        idCol.setPrefWidth(80);
        
        TableColumn<OrderHeader, String> customerIdCol = new TableColumn<>("Customer ID");
        customerIdCol.setCellValueFactory(new PropertyValueFactory<>("idCustomer"));
        
        TableColumn<OrderHeader, Double> totalCol = new TableColumn<>("Total Amount");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        
        TableColumn<OrderHeader, String> statusCol = new TableColumn<>("Delivery Status"); 
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        orderTable.getColumns().addAll(idCol, customerIdCol, totalCol, statusCol);

        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedOrder = newSelection;
            statusComboBox.getSelectionModel().clearSelection();
            if (newSelection != null) {
                messageLabel.setText("Selected Order: " + newSelection.getIdOrder() + " (Current Status: " + newSelection.getStatus() + ")");
                messageLabel.setTextFill(Color.DARKBLUE);
            }
        });

        
        Label formTitle = new Label("Update Order Delivery Status");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label statusLbl = new Label("New Status:");
        statusComboBox.setPromptText("Select New Status");
        
        Button updateBtn = new Button("Update Status"); 
        updateBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");

        VBox updateForm = new VBox(10);
        updateForm.setPadding(new Insets(20));
        updateForm.setStyle("-fx-border-color: #ccc; -fx-border-radius: 5;");
        updateForm.getChildren().addAll(formTitle, statusLbl, statusComboBox, updateBtn, messageLabel);

        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.getChildren().addAll(orderTable, updateForm);
        HBox.setHgrow(orderTable, Priority.ALWAYS);

        VBox root = new VBox(10, mainContent);
        
        updateBtn.setOnAction(e -> handleUpdateStatus());
        
        return root;
    }

    private void loadOrderData() {
        List<Delivery> activeDeliveries = DeliveryHandler.getActiveDeliveriesByCourier(Users.getInstance().getId());
        
        List<OrderHeader> courierOrders = new ArrayList<>();
        for (Delivery delivery : activeDeliveries) {
            OrderHeader order = OrderHandler.getOrderHeader(delivery.getIdOrder());
            if (order != null) {
                order.setStatus(delivery.getStatus()); 
                courierOrders.add(order);
            }
        }
        
        ObservableList<OrderHeader> data = FXCollections.observableArrayList(courierOrders);
        orderTable.setItems(data);
        
        if (courierOrders.isEmpty()) {
            orderTable.setPlaceholder(new Label("No assigned orders currently awaiting update."));
        }
    }
    
    private void populateStatusComboBox() {
        statusComboBox.getItems().clear();
        statusComboBox.getItems().addAll("Pending", "In Progress", "Delivered");
    }

    private void handleUpdateStatus() {
        if (selectedOrder == null) {
            messageLabel.setText("Error: Please select an order first.");
            messageLabel.setTextFill(Color.RED);
            return;
        }
        if (statusComboBox.getSelectionModel().isEmpty()) {
            messageLabel.setText("Error: Please select a new status.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        String newStatus = statusComboBox.getSelectionModel().getSelectedItem();

        String result = DeliveryHandler.editDeliveryStatus(
            selectedOrder.getIdOrder(), 
            Users.getInstance().getId(), 
            newStatus
        ); 

        if (result.equals("SUCCESS")) {
            messageLabel.setText("Delivery status updated to " + newStatus + " for Order " + selectedOrder.getIdOrder());
            messageLabel.setTextFill(Color.GREEN);
            loadOrderData(); 
        } else {
            messageLabel.setText("Update Failed: " + result);
            messageLabel.setTextFill(Color.RED);
        }
    }
}