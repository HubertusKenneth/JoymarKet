package view;

import controller.CustomerHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import utils.Users;

public class EditProfileView {

    private GridPane view;

    public EditProfileView() {
        view = new GridPane();
        view.setAlignment(Pos.TOP_CENTER);
        view.setHgap(10);
        view.setVgap(8);
        view.setPadding(new Insets(15));

        Label title = new Label("Edit Profile");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField nameField = new TextField(Users.getInstance().getFullName());
        TextField phoneField = new TextField(Users.getInstance().getPhone());
        TextField addressField = new TextField(Users.getInstance().getAddress());

        Label nameError = new Label(); nameError.setTextFill(Color.RED);
        Label phoneError = new Label(); phoneError.setTextFill(Color.RED);
        Label addressError = new Label(); addressError.setTextFill(Color.RED);

        Label messageLabel = new Label(); 
        messageLabel.setTextFill(Color.DARKBLUE);

        Button updateBtn = new Button("Update Profile");

        int row = 0;
        view.add(title, 0, row++, 2, 1);

        view.add(new Label("Full Name:"), 0, row); 
        view.add(nameField, 1, row++); 
        view.add(nameError, 1, row++);

        view.add(new Label("Phone Number:"), 0, row);
        view.add(phoneField, 1, row++); 
        view.add(phoneError, 1, row++);

        view.add(new Label("Address:"), 0, row); 
        view.add(addressField, 1, row++); 
        view.add(addressError, 1, row++);

        view.add(updateBtn, 1, row++);
        view.add(messageLabel, 1, row);

        updateBtn.setOnAction(e -> {
            nameError.setText("");
            phoneError.setText("");
            addressError.setText("");
            messageLabel.setText("");

            String name = nameField.getText();
            String phone = phoneField.getText();
            String address = addressField.getText();

            String result = CustomerHandler.updateProfile(Users.getInstance().getId(), name, phone, address);

            if ("SUCCESS".equals(result)) {
                messageLabel.setText("Profile updated successfully!");
                messageLabel.setTextFill(Color.DARKBLUE);
                
                Users user = Users.getInstance();

                user.setFullName(name);
                user.setPhone(phone);
                user.setAddress(address);

            } else {
                messageLabel.setTextFill(Color.RED);
                messageLabel.setText(result);

                if(result.contains("Name")) nameError.setText(result);
                else if(result.contains("Phone")) phoneError.setText(result);
                else if(result.contains("Address")) addressError.setText(result);
            }
        });
    }

    public GridPane getView() {
        return view;
    }
}
