package view;

import controller.OrderHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.OrderHeader;
import utils.Users;

import java.util.List;

public class OrderHistoryView {

    public VBox getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20)); 
        layout.setAlignment(Pos.TOP_CENTER); 

        Label title = new Label("My Order History");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;"); 

        List<OrderHeader> histories = OrderHandler.getCustomerOrders(Users.getInstance().getId()); 
        // Mengambil daftar order milik customer berdasarkan id user yang sedang login.

        if (histories.isEmpty()) { 
            // Mengecek jika user belum memiliki histori order.
            Label noData = new Label("No Order History Available");
            noData.setStyle("-fx-font-size: 14px; -fx-text-fill: #888;"); 
            layout.getChildren().addAll(title, noData);
            return layout;
        }

        TableView<OrderHeader> table = new TableView<>(); 
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); 
        TableColumn<OrderHeader, String> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getIdOrder())
        ); 
        // Menghubungkan nilai idOrder ke kolom tabel menggunakan property JavaFX.

        TableColumn<OrderHeader, String> promoCol = new TableColumn<>("Promo");
        promoCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getIdPromo() == null ? "-" : data.getValue().getIdPromo()
            )
        ); 

        TableColumn<OrderHeader, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus())
        ); 
        // Menampilkan status order (Pending, Finished, dll.)

        TableColumn<OrderHeader, String> totalCol = new TableColumn<>("Total Amount");
        totalCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty("Rp " + data.getValue().getTotalAmount())
        ); 

        // Menambahkan semua kolom ke dalam tabel.
        table.getColumns().addAll(idCol, promoCol, statusCol, totalCol); 

        // Memasukkan semua data histori order ke tabel.
        table.getItems().addAll(histories); 

        layout.getChildren().addAll(title, table); 
        return layout;
    }
}
