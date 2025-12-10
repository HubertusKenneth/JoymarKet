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
    	// Label header menampilkan nama lengkap admin yang sedang login.
        Label header = new Label("Welcome, " + Users.getInstance().getFullName());
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Button logoutBtn = new Button("Logout");
        // Aksi saat tombol logout diclick: print pesan ke console dan memanggil LoginView baru.
        logoutBtn.setOnAction(e -> {
            System.out.println("Admin " + Users.getInstance().getFullName() + " logging out.");
            new LoginView(stage);
        });
        
        // Region digunakan sebagai spacer untuk mendorong tombol logout ke kanan.
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // HBox untuk menampung header, spacer, dan tombol logout.
        HBox topBar = new HBox(20);
        topBar.getChildren().addAll(header, spacer, logoutBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12)); 
        topBar.setStyle("-fx-background-color: #F0F0F0;");

        // TabPane adalah wadah untuk tab navigasi utama.
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: white;");

        Tab productTab = new Tab("Products");
        productTab.setClosable(false);

        StackPane productContainer = new StackPane();
        productTab.setContent(productContainer);

        // Saat tab Products dipilih akan memuat EditProductView ke dalam container.
        productTab.setOnSelectionChanged(e -> {
            if (productTab.isSelected()) {
                productContainer.getChildren().clear();
                // Memuat konten dari kelas EditProductView (diasumsikan memiliki method getView()).
                productContainer.getChildren().add(new EditProductView().getView());
            }
        });

        Tab orderTab = new Tab("Order");
        orderTab.setClosable(false);

        StackPane orderContainer = new StackPane();
        orderTab.setContent(orderContainer);

        // Saat tab Order dipilih akan memuat AssignOrderView ke dalam container.
        orderTab.setOnSelectionChanged(e -> {
            if (orderTab.isSelected()) {
                orderContainer.getChildren().clear();
                // Memuat konten dari kelas AssignOrderView.
                orderContainer.getChildren().add(new AssignOrderView().getView());
            }
        });

        Tab courierTab = new Tab("Courier");
        courierTab.setClosable(false);

        StackPane courierContainer = new StackPane();
        courierTab.setContent(courierContainer);

        // Saat tab Courier dipilih akan memuat CourierView ke dalam container.
        courierTab.setOnSelectionChanged(e -> {
            if (courierTab.isSelected()) {
                courierContainer.getChildren().clear();
                // Memuat konten dari kelas CourierView
                courierContainer.getChildren().add(new CourierView().getView());
            }
        });

        tabPane.getTabs().addAll(productTab, orderTab, courierTab);

        // BorderPane sebagai layout root utama.
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        // Mengatur Scene, ukuran, judul, dan menampilkan Stage.
        stage.setScene(new Scene(root, 1000, 700));
        stage.setTitle("JoymarKet - Admin Dashboard");
        stage.show();
    }
}
