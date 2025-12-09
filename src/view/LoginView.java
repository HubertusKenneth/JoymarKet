package view;

import controller.UserHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import utils.Users;

public class LoginView {

    public LoginView(Stage stage) {

        GridPane gp = new GridPane();
        gp.setAlignment(Pos.CENTER);
        gp.setHgap(10);
        gp.setVgap(8);
        gp.setPadding(new Insets(15));

        Label title = new Label("JoymarKet");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label emailLbl = new Label("Email:");
        TextField emailField = new TextField();
        Label emailError = new Label();
        emailError.setStyle("-fx-text-fill: red;");

        Label passLbl = new Label("Password:");
        PasswordField passField = new PasswordField();
        Label passError = new Label();
        passError.setStyle("-fx-text-fill: red;");

        Button registerBtn = new Button("Register");
        Button loginBtn = new Button("Login");

        gp.add(title, 0, 0, 2, 1);

        gp.add(emailLbl, 0, 1);
        gp.add(emailField, 1, 1);
        gp.add(emailError, 1, 2);

        gp.add(passLbl, 0, 3);
        gp.add(passField, 1, 3);
        gp.add(passError, 1, 4);

        gp.add(registerBtn, 0, 5);
        gp.add(loginBtn, 1, 5);

        Runnable clearErrors = () -> {
            emailError.setText("");
            passError.setText("");
        };

//        loginBtn.setOnAction(e -> {
//            clearErrors.run();
//
//            boolean valid = true;
//            String email = emailField.getText().trim();
//            String password = passField.getText().trim();
//
//            if (email.isEmpty()) {
//                emailError.setText("Email must be filled.");
//                valid = false;
//            }
//
//            if (password.isEmpty()) {
//                passError.setText("Password must be filled.");
//                valid = false;
//            }
//
//            if (!valid) {
//                return;
//            }
//
//            boolean success = UserHandler.login(email, password);
//
//            if (success) {
//                new CustomerDashboardView(stage);
//            } else {
//                passError.setText("Incorrect email or password.");
//            }
//        });
        loginBtn.setOnAction(e -> {
            clearErrors.run();
            boolean valid = true;
            String email = emailField.getText().trim();
            String password = passField.getText().trim();

            if (!valid) {
                return;
            }
            boolean success = UserHandler.login(email, password); 

            if (success) {
                String role = Users.role;  
                if ("Admin".equals(role)) {
                   new AdminDashboardView(stage); 
                } else if ("Customer".equals(role)) {
                    new CustomerDashboardView(stage);
                } else if ("Courier".equals(role)) { 
                    new CourierDashboardView(stage);
                } else {
                    System.err.println("Error: Unknown role encountered: " + role);
                    new LoginView(stage); 
                }
            } else {
                passError.setText("Incorrect email or password.");
            }
        });
        registerBtn.setOnAction(e -> {
            new RegisterView(stage);
        });

        stage.setTitle("JoymarKet - Login");
        stage.setScene(new Scene(gp, 400, 300));
        stage.show();
    }
}
