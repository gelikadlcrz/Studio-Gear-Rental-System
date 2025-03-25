package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.AdminServiceClient;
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
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Admin;
import service.AdminService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public class AdminLoginController {

    @FXML private TextField adminEmail;
    @FXML private PasswordField adminPassword;
    @FXML private Button adminLoginButton;

    private AdminService adminService;

    public AdminLoginController() {}

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }

    @FXML
    public void initialize() {
        adminLoginButton.setOnAction(this::adminLogin);
        adminEmail.setOnKeyPressed(this::handleKeyPressed);
        adminPassword.setOnKeyPressed(this::handleKeyPressed);
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            if (validateFields()) {
                adminLogin(event);
            }
        }
    }

    private boolean validateFields() {
        boolean isValid = true;

        if (adminEmail.getText().isEmpty()) {
            highlightField(adminEmail);
            isValid = false;
        } else if (!isValidEmail(adminEmail.getText())) {
            highlightField(adminEmail);
            isValid = false;
        }

        if (adminPassword.getText().isEmpty()) {
            highlightField(adminPassword);
            isValid = false;
        }

        return isValid;
    }

    private static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private void highlightField(TextField textField) {
        textField.setStyle("-fx-border-color: #ff2c2c;");
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> textField.setStyle("")));
        timeline.play();
    }

    @FXML
    public void adminLogin(Event event) {
        if (validateFields()) {
            try {
                adminLoginButton.setDisable(true);
                Admin adminLoggedIn = adminService.login(adminEmail.getText().trim(), adminPassword.getText().trim());

                if (adminLoggedIn == null) {
                    AdminViewController.showErrorDialog("Login Error", "User  not found. Please try again.");
                } else {
                    AdminView adminView = new AdminView(new AdminServiceClient(), adminLoggedIn);
                    Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    loginStage.close();
                }
            } catch (RemoteException e) {
                AdminViewController.showErrorDialog("Remote Error", "An error occurred while communicating with the server.\n" + e.getMessage());
            } catch (NotBoundException e) {
                throw new RuntimeException(e);
            } finally {
                adminLoginButton.setDisable(false);
            }
        }
    }
}