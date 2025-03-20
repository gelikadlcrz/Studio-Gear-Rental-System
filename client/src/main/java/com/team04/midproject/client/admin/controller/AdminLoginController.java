package com.team04.midproject.client.admin.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import com.team04.midproject.client.admin.view.AdminView;
import javafx.util.Duration;

import service.AdminService;
import java.io.IOException;

public class AdminLoginController {

    @FXML private TextField username;
    @FXML private PasswordField adminPassword;
    @FXML private Button adminLoginButton;

    @FXML public void initialize() {

        adminLoginButton.setOnAction(this::adminLogin);
        username.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                if (username.getText().isEmpty()) {
                    highlightEmptyTextField(username);
                } else if (adminPassword.getText().isEmpty()) {
                    highlightEmptyTextField(adminPassword);
                } else {
                    adminLogin(event);
                }
            }
        });

        adminPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                if (username.getText().isEmpty()) {
                    highlightEmptyTextField(username);
                } else if (adminPassword.getText().isEmpty()) {
                    highlightEmptyTextField(adminPassword);
                } else {
                    adminLogin(event);
                }
            }
        });

    }

    private void highlightEmptyTextField(TextField textField) {
        textField.setStyle("-fx-border-color: #ff2c2c;"); // Set red border

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), _ -> {
            textField.setStyle(""); // Reset style
        }));
        timeline.play();
    }

    @FXML public void adminLogin(Event event){
        String adminUsername = username.getText();
        String password = adminPassword.getText();

        String adminID = AdminService.loginAdmin(username, password);
        if (adminID.equals(null)) {
            AdminController.showErrorDialog("Login Error","User not found. Please try again.");
        } else {
            try {
                AdminView adminView = new AdminView();
                adminView.start(new Stage());

                // Close the current login window
                Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                loginStage.close();
            } catch (IOException ioe) {
                AdminController.showErrorDialog("IO Error",
                        "Cannot load the administration view. Please try again later.");
            }
        }
    }
}