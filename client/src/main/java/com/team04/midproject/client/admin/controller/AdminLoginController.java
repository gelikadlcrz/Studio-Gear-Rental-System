package com.team04.midproject.client.admin.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Admin;
import service.AdminService;

import java.io.IOException;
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
                    AdminViewController.showErrorDialog("Login Error", "User not found. Please try again.");
                } else {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
                    Parent adminView = loader.load();
                    AdminViewController adminViewController = loader.getController();
                    adminViewController.setAdminService(adminService); // Pass the service
                    adminViewController.initData(adminLoggedIn);     // Pass the logged-in admin

                    Scene scene = new Scene(adminView, 900, 600);
                    Stage stage = new Stage();
                    stage.setScene(scene);
                    stage.setTitle("Gear Rental System (Admin View)");
                    stage.setMinWidth(900);
                    stage.setMinHeight(600);
                    stage.setResizable(false);
                    stage.centerOnScreen();
                    stage.show();

                    // Close the login stage
                    ((Stage) adminLoginButton.getScene().getWindow()).close();
                }
            } catch (RemoteException e) {
                AdminViewController.showErrorDialog("Remote Error", "An error occurred while communicating with the server.\n" + e.getMessage());
            } catch (IOException e) {
                AdminViewController.showErrorDialog("Load Error", "Could not load Admin View.");
            } finally {
                adminLoginButton.setDisable(false);
            }
        }
    }
}