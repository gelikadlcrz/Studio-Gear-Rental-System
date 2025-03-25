package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import com.team04.midproject.client.user.view.UserView;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.User;


public class EditUserProfileController {

    @FXML private Label userId;
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField email;
    @FXML private TextField address;
    @FXML private TextField phoneNumber;
    @FXML private Button editProfileButton;
    @FXML private Button saveChangesButton;

    private User currentUser;
    private UserModel userModel;


    public void initialize() {
        // Initialize with current user data
        currentUser = LoginController.getAuthenticatedUser();
        if(currentUser != null) {
            userId.setText(String.valueOf(currentUser.getUserID()));
            setFieldValues(currentUser);
            setupFieldStyles(false);
            saveChangesButton.setOpacity(0);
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
    private boolean validateInputs() {
        // Phone number validation
        if ( !phoneNumber.getText().isEmpty() && !phoneNumber.getText().matches("\\d+" )) {
            showAlert("Invalid Input", "Phone number must contain only numbers");
            return false;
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
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}