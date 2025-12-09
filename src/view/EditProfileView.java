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

     TextField nameField = new TextField(Users.fullName); 
     TextField phoneField = new TextField(Users.phone); 
     TextField addressField = new TextField(Users.address); 

     Label nameError = new Label(); nameError.setTextFill(Color.BLACK);
     Label phoneError = new Label(); phoneError.setTextFill(Color.BLACK);
     Label addressError = new Label(); addressError.setTextFill(Color.BLACK);
     
     Label messageLabel = new Label(); messageLabel.setTextFill(Color.DARKBLUE);

     Button updateBtn = new Button("Update Profile");

     int row = 0;
     view.add(title, 0, row++, 2, 1);

     view.add(new Label("Full Name:"), 0, row); view.add(nameField, 1, row++); view.add(nameError, 1, row++);
     view.add(new Label("Phone Number:"), 0, row); view.add(phoneField, 1, row++); view.add(phoneError, 1, row++);
     view.add(new Label("Address:"), 0, row); view.add(addressField, 1, row++); view.add(addressError, 1, row++);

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
         
         String result = CustomerHandler.updateProfile(Users.id, name, phone, address); 

         if ("SUCCESS".equals(result)) {
             messageLabel.setText("Profile updated successfully!");
             messageLabel.setTextFill(Color.DARKBLUE);
             
             Users.fullName = name;
             Users.phone = phone;
             Users.address = address; 
         } else {
             messageLabel.setText(result);
             messageLabel.setTextFill(Color.BLACK);
             
             if(result.contains("Name")) nameError.setText(result);
             else if(result.contains("Phone")) phoneError.setText(result);
             else if(result.contains("Address")) addressError.setText(result);
             else messageLabel.setText("Update Failed: " + result); 
         }
     });
 }

 public GridPane getView() {
     return view;
 }
}