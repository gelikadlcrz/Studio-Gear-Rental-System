package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.model.AdminModel;
import com.team04.midproject.client.admin.view.AdminView;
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
import javafx.util.Duration;
import model.Admin;
import java.io.IOException;
import java.rmi.RemoteException;

public class AdminLoginController {

    @FXML private TextField username;
    @FXML private PasswordField adminPassword;
    @FXML private Button adminLoginButton;

    private final AdminModel adminModel;

    private static final String RED_BORDER_STYLE = "-fx-border-color: #ff2c2c;";
    private static final int HIGHLIGHT_DURATION_SECONDS = 1;

    public AdminLoginController(AdminModel adminModel) {
        this.adminModel = adminModel;
    }

    @FXML
    public void initialize() {
        adminLoginButton.setOnAction(this::adminLogin);
        username.setOnKeyPressed(this::handleKeyPressed);
        adminPassword.setOnKeyPressed(this::handleKeyPressed);
    }

    private void handleKeyPressed(javafx.scene.input.KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            if (username.getText().isEmpty()) {
                highlightEmptyTextField(username);
            } else if (adminPassword.getText().isEmpty()) {
                highlightEmptyTextField(adminPassword);
            } else {
                adminLogin(event);
            }
        }
    }

    private void highlightEmptyTextField(TextField textField) {
        textField.setStyle(RED_BORDER_STYLE);
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(HIGHLIGHT_DURATION_SECONDS), _ -> textField.setStyle("")));
        timeline.play();
    }

    @FXML
    public void adminLogin(Event event) {
        String adminUsername = username.getText();
        String password = adminPassword.getText();

        try {
            adminLoginButton.setDisable(true); // Disable button during login
            Admin admin = adminModel.login(adminUsername, password);

            if (admin == null) {
                AdminViewController.showErrorDialog("Login Error", "User not found. Please try again.");
            } else {
                AdminView adminView = new AdminView();
                adminView.start(new Stage());

                // Close the current login window
                Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                loginStage.close();
            }
        } catch (RemoteException e) {
            AdminViewController.showErrorDialog("Remote Error", "An error occurred while communicating with the server.\n" + e.getMessage());
            e.printStackTrace();
        } finally {
            adminLoginButton.setDisable(false); // Re-enable button
        }
    }
}