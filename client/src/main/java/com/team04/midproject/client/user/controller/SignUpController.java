package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Gear;
import model.User;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.Base64;

public class SignUpController {
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField phoneNumber;
    @FXML private TextField address;
    @FXML private TextField email;
    @FXML private TextField password;
    @FXML
    private Label signUpStatus;
    @FXML private PasswordField createPassword;
    @FXML private PasswordField confirmPassword;
    @FXML private ImageView profileImg;
    private String base64ProfileImage; // for storing image

    private Gear selectedGear;
    private String postLoginTarget;
    private UserViewController userController;
    public void setSelectedGear(Gear gear) {
        this.selectedGear = gear;
    }

    @FXML
    public void createUser(ActionEvent event) {
        try {
            // Validate fields
            if (firstName.getText().isEmpty() || lastName.getText().isEmpty() ||
                    phoneNumber.getText().isEmpty() || address.getText().isEmpty() ||
                    email.getText().isEmpty() || createPassword.getText().isEmpty() ||
                    confirmPassword.getText().isEmpty()){
                updateLoginStatus("Please fill in all fields");
                return;
            }

            // Validate phone number
            if (!phoneNumber.getText().matches("\\d+")) {
                updateLoginStatus("Invalid phone number");
                return;
            }
            if (!createPassword.getText().equals(confirmPassword.getText())) {
                updateLoginStatus("Passwords do not match");
                return;
            }
            // Create new user
            User newUser = new User();
            newUser.setFirstName(firstName.getText());
            newUser.setLastName(lastName.getText());
            newUser.setPhoneNumber(Integer.parseInt(phoneNumber.getText()));
            newUser.setHomeAddress(address.getText());
            newUser.setEmail(email.getText());
            newUser.setPassword(createPassword.getText());
            newUser.setProfileImg(base64ProfileImage);
            // Call RMI service
            UserView.userService.signUp(newUser);
            userController.refresh();

            // Close signup window and open login
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/LoginView.fxml"));
            Parent root = loader.load();

            LoginController loginController = loader.getController();
            loginController.setPostLoginTarget(postLoginTarget);
            loginController.setUserController(userController);

            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root));
            loginStage.setTitle("Login");
            loginStage.show();

        } catch (RemoteException e) {
            updateLoginStatus("Signup failed: " + e.getMessage());
        } catch (Exception e) {
            updateLoginStatus("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleProfileImageUpload(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = fileChooser.showOpenDialog(((Node) event.getSource()).getScene().getWindow());

        if (file != null) {
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, "png", baos);
                base64ProfileImage = Base64.getEncoder().encodeToString(baos.toByteArray());

                Image fxImage = new Image(file.toURI().toString());
                profileImg.setImage(fxImage);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void updateLoginStatus(String message) {
        signUpStatus.setText(message);
    }
    public void setTarget(String target){
        postLoginTarget = target;
    }
    public void setUserController(UserViewController userController) {
        this.userController = userController;
    }


    @FXML
    public void userLogin(MouseEvent mouseEvent) throws Exception {
        Stage stage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        stage.close();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/LoginView.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setSelectedGear(selectedGear);
        loginController.setPostLoginTarget(postLoginTarget);
        loginController.setUserController(userController);
        Stage loginStage = new Stage();
        loginStage.setScene(new Scene(root));
        loginStage.setTitle("Login");
        loginStage.show();
    }
}
