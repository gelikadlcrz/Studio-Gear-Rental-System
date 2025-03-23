package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.admin.view.AdminView;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminLoginController {

    @FXML private PasswordField adminPassword;
    @FXML private Button adminLoginButton;

    @FXML public void initialize() {
        adminLoginButton.setOnAction(this::adminLogin);
        adminPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                adminLogin(event);
            }
        });
    }
    @FXML public void adminLogin(Event event) {
        String adminPass = adminPassword.getText().toLowerCase().trim();

        if (adminPass.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Error");
            alert.setHeaderText(null);
            alert.setContentText("Please enter your password.");
            alert.showAndWait();
        } else if (!adminPass.equals("admin")) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Error");
            alert.setHeaderText(null);
            alert.setContentText("Incorrect password. Please try again.");
            alert.showAndWait();
        } else {
            AdminView adminView = new AdminView();
//                adminView.start(new Stage());

            // Close the current login window
            Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            loginStage.close();
        }
    }
}

