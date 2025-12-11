package view;

import controller.CustomerHandler;
import controller.UserHandler;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class RegisterView {

    public RegisterView(Stage stage) {
        GridPane gp = new GridPane();
        gp.setAlignment(Pos.TOP_CENTER);
        gp.setHgap(10);
        gp.setVgap(6);
        gp.setPadding(new Insets(12));
        
		// Komponen UI
        Label title = new Label("JoymarKet - Register");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Field dan error message
        TextField nameField = new TextField();
        Label nameError = new Label(); nameError.setStyle("-fx-text-fill: red;");

        TextField emailField = new TextField();
        Label emailError = new Label(); emailError.setStyle("-fx-text-fill: red;");

        PasswordField passField = new PasswordField();
        Label passError = new Label(); passError.setStyle("-fx-text-fill: red;");

        PasswordField confirmField = new PasswordField();
        Label confirmError = new Label(); confirmError.setStyle("-fx-text-fill: red;");

        TextField phoneField = new TextField();
        Label phoneError = new Label(); phoneError.setStyle("-fx-text-fill: red;");

        TextField addressField = new TextField();
        Label addressError = new Label(); addressError.setStyle("-fx-text-fill: red;");

        Button registerBtn = new Button("Register");
        Button backBtn = new Button("Back to Login");

        int row = 0;
        gp.add(title, 0, row++, 2, 1);

        // Loop penempatan (Label, Field, Error)
        gp.add(new Label("Full Name"), 0, row); gp.add(nameField, 1, row++); gp.add(nameError, 1, row++);
        gp.add(new Label("Email"), 0, row); gp.add(emailField, 1, row++); gp.add(emailError, 1, row++);
        gp.add(new Label("Password"), 0, row); gp.add(passField, 1, row++); gp.add(passError, 1, row++);
        gp.add(new Label("Confirm Password"), 0, row); gp.add(confirmField, 1, row++); gp.add(confirmError, 1, row++);
        gp.add(new Label("Phone Number"), 0, row); gp.add(phoneField, 1, row++); gp.add(phoneError, 1, row++);
        gp.add(new Label("Address"), 0, row); gp.add(addressField, 1, row++); gp.add(addressError, 1, row++);

        // Button
        gp.add(registerBtn, 0, row); 
        gp.add(backBtn, 1, row);

        registerBtn.setOnAction(e -> {
        	// Bersihkan error message sebelum
            nameError.setText("");
            emailError.setText("");
            passError.setText("");
            confirmError.setText("");
            phoneError.setText("");
            addressError.setText("");

            // Ambil nilai input
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass = passField.getText();
            String conf = confirmField.getText();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();

            boolean valid = true;

            // Validasi
            if (name.isEmpty()) {
                nameError.setText("Full name cannot be empty.");
                valid = false;
            }

            if (email.isEmpty()) {
                emailError.setText("Email cannot be empty.");
                valid = false;
            } else if (!email.endsWith("@gmail.com")) {
                emailError.setText("Email must end with @gmail.com.");
                valid = false;
            }

            if (pass.length() < 6) {
                passError.setText("Password must be at least 6 characters long.");
                valid = false;
            }

            if (!conf.equals(pass)) {
                confirmError.setText("Password confirmation does not match.");
                valid = false;
            }

            if (phone.isEmpty()) {
                phoneError.setText("Phone number cannot be empty.");
                valid = false;
            } else {
                try {
                	// Cek apakah input adalah angka
                    Long.parseLong(phone);
                    if (phone.length() < 10 || phone.length() > 13) {
                        phoneError.setText("Phone number must be 10 - 13 digits.");
                        valid = false;
                    }
                } catch (NumberFormatException ex) {
                    phoneError.setText("Phone number must be numeric.");
                    valid = false;
                }
            }

            if (address.isEmpty()) {
                addressError.setText("Address cannot be empty.");
                valid = false;
            }


            if (!valid) return; // Hentikan proses jika validasi gagal

            // Panggil Handler untuk Registrasi
            String result = CustomerHandler.register(name, email, pass, conf, phone, address);

            if (result.equals("SUCCESS")) {
                new Alert(Alert.AlertType.INFORMATION, "Registration successful. Please log in.").show();
                new LoginView(stage); // Kembali ke login
            } else {
                new Alert(Alert.AlertType.ERROR, result).show();
            }
        });

        backBtn.setOnAction(e -> new LoginView(stage));

        // Setup Scene dan Stage
        stage.setTitle("JoymarKet - Register");
        stage.setScene(new Scene(gp, 520, 620));
        stage.show();
    }
}
