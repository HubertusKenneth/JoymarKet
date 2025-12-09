package view;

import controller.CustomerHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import utils.Users;

public class TopUpView {

    private GridPane view;

    public TopUpView(Stage stage, Label balanceLabel) {

        view = new GridPane();
        view.setAlignment(Pos.CENTER);
        view.setHgap(8);
        view.setVgap(8);
        view.setPadding(new Insets(12));

        Label title = new Label("Top Up Balance");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField amountField = new TextField();
        Label amountError = new Label();
        amountError.setStyle("-fx-text-fill: red;");

        Button topUpBtn = new Button("Top Up");

        view.add(title, 0, 0, 2, 1);
        view.add(new Label("Amount"), 0, 1);
        view.add(amountField, 1, 1);
        view.add(amountError, 1, 2);
        view.add(topUpBtn, 1, 3);

        topUpBtn.setOnAction(e -> {
            amountError.setText("");

            String amountStr = amountField.getText().trim();

            String result = CustomerHandler.topUp(Users.getInstance().getId(), amountStr);

            if ("SUCCESS".equals(result)) {
            	
                balanceLabel.setText("Balance: Rp " + CustomerHandler.getBalance(Users.getInstance().getId()));

                new Alert(Alert.AlertType.INFORMATION, "Top Up Success.").show();
            } else {
                amountError.setText(result);
            }
        });
    }

    public GridPane getView() {
        return view;
    }
}
