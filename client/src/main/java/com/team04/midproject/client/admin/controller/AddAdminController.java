package com.team04.midproject.client.admin.controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.team04.midproject.client.admin.model.AdminModel;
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
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.util.Base64;

import static com.team04.midproject.client.admin.controller.AdminViewController.adminModel;

public class AddAdminController {
    @FXML private TextField username;
    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private PasswordField confirmPassword;
    @FXML private Label statusLabel;
    @FXML private ImageView profileImage;

    private String tempBase64Image; // For storing uploaded image
    private AdminService adminService;
    private Admin currentAdmin;

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }

    public void setLoggedInAdmin(Admin admin) {
        this.currentAdmin = admin;
    }

    public void handleAddAdmin(ActionEvent event) {
        try {
            // Field validation (unchanged)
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

            // Create admin object
            Admin newAdmin = new Admin();
            newAdmin.setUsername(username.getText());
            newAdmin.setEmail(email.getText());
            newAdmin.setPassword(password.getText());
            newAdmin.setBase64ImageString(tempBase64Image != null ? tempBase64Image : "");

            // Check for existing admin using JSONService
            if (adminService.adminExists(newAdmin)) {
                showAlert(Alert.AlertType.ERROR, "Error",
                        "Admin with this username/email already exists");
                return;
            }

            // Initialize model if needed
            if (adminModel == null) {
                adminModel = new AdminModel();
            }

            // Original add call (unchanged)
            adminService.addAdmin(adminModel, newAdmin);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Admin added successfully!");

            // Clear form
            username.clear();
            email.clear();
            password.clear();
            confirmPassword.clear();
            tempBase64Image = null;

        } catch (RemoteException e) {
            showAlert(Alert.AlertType.ERROR, "Connection Error",
                    "Server communication failed: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to access admin data: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Unexpected error: " + e.getMessage());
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
                // Handle error (show alert, etc.)
            }
        }
    }

    @FXML
    public void handleCancel(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        } else {
            System.out.println("Status update: " + message);
        }
    }
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}