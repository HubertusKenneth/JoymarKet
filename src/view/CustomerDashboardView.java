package view;

import controller.CustomerHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import utils.Users;

public class CustomerDashboardView {

	public CustomerDashboardView(Stage stage) {

		Label header = new Label("Welcome, " + Users.fullName + " (ID: " + Users.id + ")");
		header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

		Label balance = new Label("Balance: Rp " + CustomerHandler.getBalance(Users.id));
		balance.setStyle("-fx-font-size: 16px; -fx-text-fill: #006400;");

		Button logoutBtn = new Button("Logout");
		logoutBtn.setOnAction(e -> {
			Users.id = null;
			Users.fullName = null;
			Users.email = null;
			Users.role = null;
			Users.balance = 0;
			new LoginView(stage);
		});

		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);

		HBox topBar = new HBox(20);
		topBar.getChildren().addAll(header, balance, spacer, logoutBtn);
		topBar.setAlignment(Pos.CENTER_LEFT);
		topBar.setPadding(new Insets(10));

		TabPane tabPane = new TabPane();

		Tab cartTab = new Tab("Cart");
		cartTab.setClosable(false);

		StackPane cartContainer = new StackPane();
		cartTab.setContent(cartContainer);

		cartTab.setOnSelectionChanged(e -> {
			if (cartTab.isSelected()) {
				cartContainer.getChildren().setAll(new CartView().getView());
			}
		});

		Tab topupTab = new Tab("Top Up Balance");
		topupTab.setClosable(false);

		StackPane topupContainer = new StackPane();
		topupTab.setContent(topupContainer);

		topupTab.setOnSelectionChanged(e -> {
			if (topupTab.isSelected()) {
				topupContainer.getChildren().clear();
				topupContainer.getChildren().add(new TopUpView(stage, balance).getView());
			}
		});

		Tab profileTab = new Tab("Edit Profile");
		profileTab.setClosable(false);
		
		StackPane profileContainer = new StackPane();
        profileTab.setContent(profileContainer);

        profileTab.setOnSelectionChanged(e -> {
            if (profileTab.isSelected()) {
                profileContainer.getChildren().clear();
                profileContainer.getChildren().add(new EditProfileView().getView());
            }
        });

		Tab productTab = new Tab("Products");
		productTab.setClosable(false);

		StackPane productContainer = new StackPane();
		productTab.setContent(productContainer);

		productTab.setOnSelectionChanged(e -> {
			if (productTab.isSelected()) {
				productContainer.getChildren().setAll(new ProductView().getView());
			}
		});

		tabPane.getTabs().addAll(cartTab, topupTab, profileTab, productTab);

		BorderPane root = new BorderPane();
		root.setTop(topBar);
		root.setCenter(tabPane);

		stage.setScene(new Scene(root, 900, 600));
		stage.setTitle("JoymarKet - Customer Dashboard");
		stage.show();
	}
}
