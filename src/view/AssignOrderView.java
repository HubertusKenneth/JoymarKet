// File: view/AssignOrderView.java (FINAL IMPLEMENTATION)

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
        // Fetches available couriers from the database (Fulfills Fill out the delivery form prerequisite)
        this.availableCouriers = CourierHandler.getAllCouriers(); 
        this.view = createOrderAssignmentView();
        loadOrderData(); // Fetches available orders (Fulfills Fetch order list)
        populateCourierComboBox();
    }

    private VBox createOrderAssignmentView() {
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
        HBox.setHgrow(orderTable, Priority.ALWAYS);

        VBox root = new VBox(10, mainContent);
        
        assignBtn.setOnAction(e -> handleAssignCourier());
        
        return root;
    }

    private void loadOrderData() {
        List<OrderHeader> orders = OrderHandler.getOrdersAwaitingAssignment();
        ObservableList<OrderHeader> data = FXCollections.observableArrayList(orders);
        orderTable.setItems(data);
        
        if (orders.isEmpty()) {
            orderTable.setPlaceholder(new Label("No available orders requiring assignment."));
        }
    }
    
    private void populateCourierComboBox() {
        courierComboBox.getItems().clear();
        if (availableCouriers != null) {
            for (Courier c : availableCouriers) {
                courierComboBox.getItems().add(c.getFullName() + " (" + c.getuserID() + ")"); 
            }
        }
    }

    private void handleAssignCourier() {
        if (selectedOrder == null) {
            messageLabel.setText("Error: Please select an order first.");
            messageLabel.setTextFill(Color.RED);
            return;
        }
        if (courierComboBox.getSelectionModel().isEmpty()) {
            messageLabel.setText("Error: Please select a courier.");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        String selectedString = courierComboBox.getSelectionModel().getSelectedItem();
        String courierId = selectedString.substring(selectedString.lastIndexOf("(") + 1, selectedString.lastIndexOf(")"));

        String result = DeliveryHandler.assignCourierToOrder(selectedOrder.getIdOrder(), courierId); 

        if (result.equals("SUCCESS")) {
            messageLabel.setText("SUCCESS! Courier " + courierId + " assigned to Order " + selectedOrder.getIdOrder());
            messageLabel.setTextFill(Color.GREEN);
            loadOrderData(); 
        } else {
            messageLabel.setText("Assignment Failed: " + result);
            messageLabel.setTextFill(Color.RED);
        }
    }
}