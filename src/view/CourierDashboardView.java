package view;

import utils.Users;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CourierDashboardView {

    public CourierDashboardView(Stage stage) {
        Label header = new Label("Welcome, " + Users.fullName + " (ID: " + Users.id + ")");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #A9A9A9; -fx-text-fill: white; -fx-font-weight: bold;"); 
        
        logoutBtn.setOnAction(e -> {
            Users.id = null;
            Users.fullName = null;
            Users.email = null;
            Users.role = null;
            new LoginView(stage); 
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(20);
        topBar.getChildren().addAll(header, spacer, logoutBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 10, 15, 10)); 
        topBar.setStyle("-fx-background-color: #F0F0F0;"); 
        
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white;");

        Tab statusTab = new Tab("Update Delivery Status");
        statusTab.setClosable(false);

        StackPane statusContainer = new StackPane();
        statusTab.setContent(statusContainer);

        statusTab.setOnSelectionChanged(e -> {
            if (statusTab.isSelected()) {
                statusContainer.getChildren().clear();
                statusContainer.getChildren().add(new UpdateDeliveryStatusView().getView());
            }
        });

        tabPane.getTabs().addAll(statusTab);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        stage.setScene(new Scene(root, 1000, 700)); 
        stage.setTitle("JoymarKet - COURIER Dashboard");
        stage.show();
    }
}