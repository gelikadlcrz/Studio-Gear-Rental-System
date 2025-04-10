package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import com.team04.midproject.client.user.view.UserView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.User;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Base64;


public class UserProfileController {

    @FXML private Label userId;
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField email;
    @FXML private TextField address;
    @FXML private TextField phoneNumber;
    @FXML private Button editProfileButton;
    @FXML private Button saveChangesButton;
    @FXML private Button LogOutButton;
    @FXML private Button delAccButton;
    @FXML private ImageView profileImg;
    @FXML private ImageView editProfileImgButton;
    @FXML private PasswordField confirmPasswordField;
    @FXML private PasswordField newPasswordField;
    private String tempProfileImageBase64 = null;

    private User currentUser;
    private UserViewController userViewController;

    public UserViewController getUserViewController() {
        return userViewController;
    }

    public void setUserViewController(UserViewController userViewController) {
        this.userViewController = userViewController;
    }

    public void initialize() {
        // Initialize with current user data
        currentUser = LoginController.getAuthenticatedUser();
        if(currentUser != null) {
            userId.setText(String.valueOf(currentUser.getUserID()));
            setFieldValues(currentUser);
            setupFieldStyles(false);
            saveChangesButton.setOpacity(0);

            loadProfileImage();

            editProfileImgButton.setOnMouseClicked(event -> handleChangeProfileImage());
        }
    }
    private void loadProfileImage() {
        String base64Image = currentUser.getProfileImg(); // assuming you have this getter
        if (base64Image != null && !base64Image.isEmpty()) {
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            InputStream inputStream = new ByteArrayInputStream(imageBytes);
            profileImg.setImage(new Image(inputStream));
        }
    }
    private void handleChangeProfileImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose New Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(profileImg.getScene().getWindow());
        if (file != null) {
            try {
                byte[] imageBytes = Files.readAllBytes(file.toPath());
                tempProfileImageBase64 = Base64.getEncoder().encodeToString(imageBytes);
                profileImg.setImage(new Image(file.toURI().toString())); // Preview

                // Show the save button
                saveChangesButton.setOpacity(1);
            } catch (IOException e) {
                showAlert("Error", "Failed to load image: " + e.getMessage());
            }
        }
    }



    private void setFieldValues(User user) {
        firstName.setText(user.getFirstName());
        lastName.setText(user.getLastName());
        email.setText(user.getEmail());
        address.setText(user.getHomeAddress());
        phoneNumber.setText(String.valueOf(user.getPhoneNumber()));
    }

    @FXML
    private void handleEditProfile() {
        setupFieldStyles(true);
        makeFieldsEditable(true);
        saveChangesButton.setOpacity(1);
        editProfileButton.setDisable(true);
    }

    @FXML
    private void handleSaveChanges() {
        if (!validateInputs()) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Changes");
        confirmation.setHeaderText("Are you sure you want to save these changes?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                updateUserDetails();
                saveUserToJson();
                updateStaticUserData();
                setupFieldStyles(false);
                makeFieldsEditable(false);
                saveChangesButton.setOpacity(0);
                editProfileButton.setDisable(false);
            }
        });
    }
    @FXML
    private void handleLogout() {

        // Clear login credentials
        LoginController.setAuthenticatedUser(null);
        LoginController.setUserId(0);
        LoginController.setFirstName(null);
        LoginController.setLastName(null);
        LoginController.setHomeAddress(null);
        LoginController.setPhoneNumber(0);
        LoginController.setLoggedIn(false);
        userViewController.refresh();

        // Close the profile window
        Stage stage = (Stage) LogOutButton.getScene().getWindow();
        stage.close();
//
//        // Show login screen
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/LoginView.fxml"));
//            Parent root = loader.load();
//            Stage loginStage = new Stage();
//            loginStage.setScene(new Scene(root));
//            loginStage.show();
//        } catch (IOException e) {
//            showAlert("Error", "Failed to load login screen");
//        }
    }

    @FXML
    private void handleDeleteAccount() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Account");
        confirmation.setHeaderText("Are you sure you want to delete your account?");
        confirmation.setContentText("This action cannot be undone!");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Delete from server
                    UserView.userService.deleteUser(currentUser);

                    // Clear local session
                    handleLogout();

                    // Close profile window
                    Stage stage = (Stage) delAccButton.getScene().getWindow();
                    stage.close();

                    showAlert("Success", "Account deleted successfully");
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete account: " + e.getMessage());
                }
            }
        });
    }
    private boolean validateInputs() {
        // Phone number validation
        if ( !phoneNumber.getText().isEmpty() && !phoneNumber.getText().matches("\\d+" )) {
            showAlert("Invalid Input", "Phone number must contain only numbers");
            return false;
        }
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                showAlert("Password Mismatch", "New password and confirmation do not match");
                return false;
            }
        }
        return true;
    }
    private void updateUserDetails() {
        currentUser.setFirstName(!firstName.getText().isEmpty() ? firstName.getText() : currentUser.getFirstName());
        currentUser.setLastName(!lastName.getText().isEmpty() ? lastName.getText() : currentUser.getLastName());
        currentUser.setEmail(!email.getText().isEmpty() ? email.getText() : currentUser.getEmail());
        currentUser.setHomeAddress(!address.getText().isEmpty() ? address.getText() : currentUser.getHomeAddress());

        try {
            currentUser.setPhoneNumber(!phoneNumber.getText().isEmpty() ?
                    Integer.parseInt(phoneNumber.getText()) : currentUser.getPhoneNumber());
        } catch (NumberFormatException e) {
            showAlert("Invalid Phone Number", "Please enter a valid phone number");
        }

        if (!newPasswordField.getText().isEmpty()) {
            currentUser.setPassword(newPasswordField.getText());
        }

        if (tempProfileImageBase64 != null) {
            currentUser.setProfileImg(tempProfileImageBase64);
            tempProfileImageBase64 = null; // reset after saving
        }
    }
    private void updateStaticUserData() {
        LoginController.setFirstName(currentUser.getFirstName());
        LoginController.setLastName(currentUser.getLastName());
        LoginController.setHomeAddress(currentUser.getHomeAddress());
        LoginController.setPhoneNumber(currentUser.getPhoneNumber());
        LoginController.setAuthenticatedUser(currentUser);
    }
    private void saveUserToJson() {
        try {
            UserView.userService.updateUser(currentUser);
        } catch (Exception e) {
            showAlert("Error", "Failed to save changes: " + e.getMessage());
        }
    }

    private void setupFieldStyles(boolean editMode) {
        if (editMode) {
            setPromptTexts();
            clearFieldStyles();
        } else {
            setFieldTexts();
            applyDefaultStyles();
        }
    }

    private void setPromptTexts() {
        firstName.setPromptText(firstName.getText());
        lastName.setPromptText(lastName.getText());
        email.setPromptText(email.getText());
        address.setPromptText(address.getText());
        phoneNumber.setPromptText(phoneNumber.getText());

        clearFieldTexts();
    }

    private void setFieldTexts() {
        firstName.setText(currentUser.getFirstName());
        lastName.setText(currentUser.getLastName());
        email.setText(currentUser.getEmail());
        address.setText(currentUser.getHomeAddress());
        phoneNumber.setText(String.valueOf(currentUser.getPhoneNumber()));
    }

    private void clearFieldTexts() {
        firstName.clear();
        lastName.clear();
        email.clear();
        address.clear();
        phoneNumber.clear();
    }

    private void clearFieldStyles() {
        firstName.setStyle("");
        lastName.setStyle("");
        email.setStyle("");
        address.setStyle("");
        phoneNumber.setStyle("");
    }

    private void applyDefaultStyles() {
        String borderStyle = "-fx-border-color: white;";
        firstName.setStyle(borderStyle);
        lastName.setStyle(borderStyle);
        email.setStyle(borderStyle);
        address.setStyle(borderStyle);
        phoneNumber.setStyle(borderStyle);
    }

    private void makeFieldsEditable(boolean editable) {
        firstName.setEditable(editable);
        lastName.setEditable(editable);
        email.setEditable(editable);
        address.setEditable(editable);
        phoneNumber.setEditable(editable);
        confirmPasswordField.setEditable(editable);
        newPasswordField.setEditable(editable);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}