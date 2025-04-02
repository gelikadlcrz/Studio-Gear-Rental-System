package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.Gear;
import model.User;

import java.rmi.RemoteException;

public class SignUpController {
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField phoneNumber;
    @FXML private TextField address;
    @FXML private TextField email;
    @FXML private TextField password;
    @FXML
    private Label signUpStatus;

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
                    email.getText().isEmpty() || password.getText().isEmpty()) {
                updateLoginStatus("Please fill in all fields");
                return;
            }

            // Validate phone number
            if (!phoneNumber.getText().matches("\\d+")) {
                updateLoginStatus("Invalid phone number");
                return;
            }

            // Create new user
            User newUser = new User();
            newUser.setFirstName(firstName.getText());
            newUser.setLastName(lastName.getText());
            newUser.setPhoneNumber(Integer.parseInt(phoneNumber.getText()));
            newUser.setHomeAddress(address.getText());
            newUser.setEmail(email.getText());
            newUser.setPassword(password.getText());

            // Call RMI service
            UserView.userService.signUp(newUser);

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
