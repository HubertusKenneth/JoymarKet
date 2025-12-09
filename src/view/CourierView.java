package view;

import controller.CourierHandler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Courier;

import java.util.List;

public class CourierView {

    private final VBox view;
    private final TableView<Courier> courierTable = new TableView<>();

    public VBox getView() {
        return view;
    }

    public CourierView() {
        view = new VBox(15);
        view.setPadding(new Insets(20));

        Label title = new Label("Courier List");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableColumn<Courier, String> idCol = new TableColumn<>("Courier ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userID"));

        TableColumn<Courier, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Courier, String> typeCol = new TableColumn<>("Vehicle Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));

        TableColumn<Courier, String> plateCol = new TableColumn<>("Vehicle Plate");
        plateCol.setCellValueFactory(new PropertyValueFactory<>("vehiclePlate"));

        courierTable.getColumns().addAll(idCol, nameCol, typeCol, plateCol);

        loadCourierData();

        view.getChildren().addAll(title, courierTable);
    }

    private void loadCourierData() {
        List<Courier> couriers = CourierHandler.getAllCouriers();
        ObservableList<Courier> data = FXCollections.observableArrayList(couriers);
        courierTable.setItems(data);

        if (couriers.isEmpty()) {
            courierTable.setPlaceholder(new Label("No couriers registered."));
        }
    }
}
