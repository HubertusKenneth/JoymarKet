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

        // Komponen UI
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

        gp.add(title, 0, 0, 2, 1); // Judul (Kolom 0, Baris 0, mencakup 2 kolom)

        // Field untuk email (Baris 1 & 2)
        gp.add(emailLbl, 0, 1);
        gp.add(emailField, 1, 1);
        gp.add(emailError, 1, 2);

        // Field untuk Password (Baris 3 & 4)
        gp.add(passLbl, 0, 3);
        gp.add(passField, 1, 3);
        gp.add(passError, 1, 4);

        // Tombol (Baris 5)
        gp.add(registerBtn, 0, 5);
        gp.add(loginBtn, 1, 5);

        // Utility
        // Runnable untuk membersihkan pesan error
        Runnable clearErrors = () -> {
            emailError.setText("");
            passError.setText("");
        };

        // Aksi ketika button login diclick
        loginBtn.setOnAction(e -> {
            clearErrors.run();
            boolean valid = true;
            String email = emailField.getText().trim();
            String password = passField.getText().trim();

            if (!valid) {
                return; // Jika validasi gagal, hentikan proses
            }
            
            // Memanggil controller untuk memproses login
            boolean success = UserHandler.login(email, password); 

            if (success) {
            	// Login sukses: Arahkan ke dashboard berdasarkan peran
                String role = Users.getInstance().getRole();  
                if ("Admin".equals(role)) {
                	// Membuat instance AdminDashboardView baru dan mengganti Scene Stage
                   new AdminDashboardView(stage); 
                } else if ("Customer".equals(role)) {
                    new CustomerDashboardView(stage);
                } else if ("Courier".equals(role)) { 
                    new CourierDashboardView(stage);
                } else { // role tidak dikenal
                    System.err.println("Error: Unknown role encountered: " + role);
                    new LoginView(stage); 
                }
            } else { // Login gagal
                passError.setText("Incorrect email or password.");
            }
        });
        
        // Mengalihkan ke tampilan Register
        registerBtn.setOnAction(e -> {
            new RegisterView(stage);
        });

        stage.setTitle("JoymarKet - Login");
        // Membuat Scene baru dengan ukuran 400x300
        stage.setScene(new Scene(gp, 400, 300));
        stage.show();
    }
}
