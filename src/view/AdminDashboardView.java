package view;

import utils.Users;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminDashboardView {

    public AdminDashboardView(Stage stage) {
        Label header = new Label("Welcome, " + Users.getInstance().getFullName());
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> {
            System.out.println("Admin " + Users.getInstance().getFullName() + " logging out.");
            new LoginView(stage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(20);
        topBar.getChildren().addAll(header, spacer, logoutBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12)); 
        topBar.setStyle("-fx-background-color: #F0F0F0;");

        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white;");

        Tab productTab = new Tab("Products");
        productTab.setClosable(false);

        StackPane productContainer = new StackPane();
        productTab.setContent(productContainer);

        productTab.setOnSelectionChanged(e -> {
            if (productTab.isSelected()) {
                productContainer.getChildren().clear();
                productContainer.getChildren().add(new EditProductView().getView());
            }
        });

        Tab orderTab = new Tab("Order");
        orderTab.setClosable(false);

        StackPane orderContainer = new StackPane();
        orderTab.setContent(orderContainer);

        orderTab.setOnSelectionChanged(e -> {
            if (orderTab.isSelected()) {
                orderContainer.getChildren().clear();
                orderContainer.getChildren().add(new AssignOrderView().getView());
            }
        });

        Tab courierTab = new Tab("Courier");
        courierTab.setClosable(false);

        StackPane courierContainer = new StackPane();
        courierTab.setContent(courierContainer);

        courierTab.setOnSelectionChanged(e -> {
            if (courierTab.isSelected()) {
                courierContainer.getChildren().clear();
                courierContainer.getChildren().add(new CourierView().getView());
            }
        });

        tabPane.getTabs().addAll(productTab, orderTab, courierTab);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        stage.setScene(new Scene(root, 1000, 700));
        stage.setTitle("JoymarKet - Admin Dashboard");
        stage.show();
    }
}
