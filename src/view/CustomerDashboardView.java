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

        Label header = new Label("Welcome, " + Users.getInstance().getFullName());
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label balance = new Label("My Balance: Rp " + CustomerHandler.getBalance(Users.getInstance().getId()));
        balance.setStyle("-fx-font-size: 16px; -fx-text-fill: #006400;");
        // Menampilkan balance user secara realtime berdasarkan ID user yang sedang login

        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> {
            Users.getInstance().clear(); // Menghapus data user dari singleton ketika logout
            new LoginView(stage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS); 

        HBox topBar = new HBox(20);
        topBar.getChildren().addAll(header, balance, spacer, logoutBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));

        TabPane tabPane = new TabPane(); // Container utama yang berisi semua tab fitur customer.

        Tab productTab = new Tab("Products");
        productTab.setClosable(false);

        StackPane productContainer = new StackPane(); 
        // StackPane digunakan agar konten tab bisa diganti dinamis setiap kali tab dibuka.
        productTab.setContent(productContainer);

        productTab.setOnSelectionChanged(e -> {
            if (productTab.isSelected()) {
                productContainer.getChildren().setAll(new ProductView().getView());
                // Memuat ulang view product setiap kali tab diklik untuk update data terbaru.
            }
        });

        Tab cartTab = new Tab("My Cart");
        cartTab.setClosable(false);

        StackPane cartContainer = new StackPane();
        cartTab.setContent(cartContainer);

        cartTab.setOnSelectionChanged(e -> {
            if (cartTab.isSelected()) {
                cartContainer.getChildren().setAll(new CartView().getView());
                // Cart juga direfresh tiap kali tab dibuka agar isi cart selalu akurat.
            }
        });

        Tab orderHistoryTab = new Tab("Order History");
        orderHistoryTab.setClosable(false);

        StackPane orderHistoryContainer = new StackPane();
        orderHistoryTab.setContent(orderHistoryContainer);

        orderHistoryTab.setOnSelectionChanged(e -> {
            if (orderHistoryTab.isSelected()) {
                orderHistoryContainer.getChildren().setAll(new OrderHistoryView().getView());
                // Menampilkan history order secara live saat tab dibuka.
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
                // View top up menerima label balance agar bisa langsung update saldonya setelah top up.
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
                // Memastikan data profile yang ditampilkan selalu yang paling terbaru.
            }
        });

        tabPane.getTabs().addAll(
                productTab,
                cartTab,
                orderHistoryTab,
                topupTab,
                profileTab
        ); // Menambah semua fitur ke dalam tab utama dashboard.

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane); 

        stage.setScene(new Scene(root, 900, 600));
        stage.setTitle("JoymarKet - Customer Dashboard");
        stage.show(); // Menampilkan window ke layar.
    }
}
