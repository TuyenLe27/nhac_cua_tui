// src/main/java/com/example/nhaccuatui/controller/LoginController.java
package com.example.nhaccuatui.controller;

import com.example.nhaccuatui.App;
import com.example.nhaccuatui.dao.UserDAO;
import com.example.nhaccuatui.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void login() throws IOException {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Vui lòng nhập đầy đủ!");
            return;
        }

        User user = userDAO.login(email, password);
        if (user != null) {
            App.setCurrentUser(user);
            loadScene("/com/example/nhaccuatui/fxml/home-user.fxml", "Trang chủ - " + user.getFullName());
        } else {
            showError("Sai email hoặc mật khẩu!");
        }
    }

    // ĐÃ THAY ĐỔI: ĐI ĐẾN TRANG ĐĂNG KÝ
    @FXML
    private void goToRegister() {
        try {
            App.setRoot("register");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Không thể mở trang đăng ký!");
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void loadScene(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Scene scene = new Scene(loader.load(), 1200, 700);
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
    }
}