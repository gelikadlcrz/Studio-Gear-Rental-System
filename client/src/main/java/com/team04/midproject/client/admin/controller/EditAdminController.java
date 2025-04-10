package com.team04.midproject.client.admin.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Admin;
import service.AdminService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;

public class EditAdminController {

    @FXML private TextField username;
    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private PasswordField confirmPassword;
    @FXML private Label statusLabel;
    @FXML private ImageView profileImage;

    private String tempBase64Image; // For storing uploaded image
    private AdminService adminService;
    private Admin loggedInAdmin;

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }

    public void setLoggedInAdmin(Admin admin) {
        this.loggedInAdmin = admin;
        if (loggedInAdmin != null) {
            fillFormFields();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Logged-in admin data is missing.");
        }
    }

    private void fillFormFields() {
        if (loggedInAdmin != null) {
            System.out.println("Logged-in Admin: " + loggedInAdmin.getUsername());
            username.setText(loggedInAdmin.getUsername());
            email.setText(loggedInAdmin.getEmail());
            password.setText(loggedInAdmin.getPassword());
            confirmPassword.setText(loggedInAdmin.getPassword());

            String base64ImageString = loggedInAdmin.getBase64ImageString();
            if (base64ImageString != null && !base64ImageString.isEmpty()) {
                try {
                    Image image = new Image("data:image/png;base64," + base64ImageString);  // Specify the correct image format
                    profileImage.setImage(image);
                } catch (IllegalArgumentException e) {
                    System.err.println("Error loading Base64 image: " + e.getMessage());
                    profileImage.setImage(null);  // Set to null if the image is invalid
                }
            } else {
                profileImage.setImage(null);  // No image to display
            }
        } else {
            System.out.println("Logged-in admin is null.");
        }
    }

    @FXML
    public void handleSaveChanges(ActionEvent event) {
        try {
            // Check if loggedInAdmin is null before proceeding
            if (loggedInAdmin == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "Logged-in admin data is missing.");
                return;
            }

            // Field validation
            if (username.getText().isEmpty() || email.getText().isEmpty() ||
                    password.getText().isEmpty() || confirmPassword.getText().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all fields");
                return;
            }

            if (!email.getText().matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                showAlert(Alert.AlertType.ERROR, "Error", "Invalid email format");
                return;
            }

            if (!password.getText().equals(confirmPassword.getText())) {
                showAlert(Alert.AlertType.ERROR, "Error", "Passwords do not match");
                return;
            }

            // Update admin object
            loggedInAdmin.setUsername(username.getText());
            loggedInAdmin.setEmail(email.getText());
            loggedInAdmin.setPassword(password.getText());
            loggedInAdmin.setBase64ImageString(tempBase64Image != null ? tempBase64Image : "");

            // Call the service to update the admin
            adminService.updateAdmin(loggedInAdmin);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Admin updated successfully!");

            // Close the window after successful update
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void openFileChooser(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(profileImage.getScene().getWindow());

        if (selectedFile != null) {
            try {
                Image image = new Image(selectedFile.toURI().toString());
                profileImage.setImage(image);
                byte[] imageBytes = Files.readAllBytes(selectedFile.toPath());
                tempBase64Image = Base64.getEncoder().encodeToString(imageBytes);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handleCancel(ActionEvent event) {
        // Close the window without making changes
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}