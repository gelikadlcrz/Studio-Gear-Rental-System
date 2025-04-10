package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Gear;
import model.User;


import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

import static com.team04.midproject.client.user.view.UserView.userModel;

public class LoginController {
    @FXML
    private Label loginStatus;
    @FXML
    private TextField email;
    @FXML
    private PasswordField password;

    private static boolean isLoggedIn;
    private Gear selectedGear;
    private static int userId;
    private static String firstName;
    private static String lastName;
    private static String homeAddress;
    private static int phoneNumber;

    private UserViewController userController;
    private String postLoginTarget;
    private static User authenticatedUser;


    public LoginController() {

    }

    public void setUserController(UserViewController userController) {
        this.userController = userController;
    }

    public void setPostLoginTarget(String target) {
        this.postLoginTarget = target;
    }
    public void setSelectedGear(Gear gear) {
        this.selectedGear = gear;
    }

    public void userLogin(ActionEvent event) throws Exception {
        if (isLoggedIn) {
            if ("userInfo".equals(postLoginTarget)) {
                showUserInformationView(event);
            } else if ("rentals".equals(postLoginTarget)) {
                navigateToRentals(event);
            } else if ("editProfile".equals(postLoginTarget)) {
                navigateToEditProfile(event);
            }
        } else {
            checkLogin(event);
        }
    }

    public void checkLogin(ActionEvent event) throws Exception {
        String userEmail = email.getText().trim();
        String userPassword = password.getText().trim();

        if (userEmail.isEmpty() && userPassword.isEmpty()) {
            updateLoginStatus("Please enter your email and password.");
            return;
        } else if (userEmail.isEmpty()) {
            updateLoginStatus("Please enter your email.");
            return;
        } else if (userPassword.isEmpty()) {
            updateLoginStatus("Please enter your password.");
            return;
        }
        try {
            authenticatedUser = UserView.userService.userLogin(userModel, userEmail, userPassword);
            // Update user details
            userId = authenticatedUser.getUserID();
            firstName = authenticatedUser.getFirstName();
            lastName = authenticatedUser.getLastName();
            homeAddress = authenticatedUser.getHomeAddress();
            phoneNumber = authenticatedUser.getPhoneNumber();
            isLoggedIn = true;
            userController.refresh();
            if ("userInfo".equals(postLoginTarget)) {
                showUserInformationView(event);
            } else if ("rentals".equals(postLoginTarget)) {
                navigateToRentals(event);
            } else if ("editProfile".equals(postLoginTarget)) {
                navigateToEditProfile(event);
            }

        } catch (RemoteException e) {
            updateLoginStatus("Login Failed: Incorrect Credentials");
        } catch (NotBoundException e) {
            updateLoginStatus("Service not found.");
        }
    }
    private void navigateToEditProfile(ActionEvent event) throws IOException {
        Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        loginStage.close();

        userController.showEditUserProfile();
    }

    public static User getAuthenticatedUser() {
        return authenticatedUser;
    }

    public void updateLoginStatus(String message) {
        loginStatus.setText(message);
    }
    public void showUserInformationView(ActionEvent event) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserInformationView.fxml"));
        Parent userInformationView = loader.load();

        UserInformationController userInformationController = loader.getController();
        userInformationController.setSelectedGear(selectedGear);
        userInformationController.setUserId(userId);
        userInformationController.setFirstName(firstName);
        userInformationController.setPhoneNumber(phoneNumber);
        userInformationController.setLastName(lastName);
        userInformationController.setHomeAddress(homeAddress);
        // Load the new window
        Scene scene = new Scene(userInformationView);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("User Information");
        stage.show();

        // Close the current login window
        Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        loginStage.close();
    }
    private void navigateToRentals(ActionEvent event) throws IOException {
        // Close login window
        Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        loginStage.close();

        // Show rentals directly
        userController.showRentals();
    }

    public static int getUserId() {
        return userId;
    }

    public static String getFirstName() {
        return firstName;
    }

    public static String getLastName() {
        return lastName;
    }

    public static String getHomeAddress() {
        return homeAddress;
    }

    public static int getPhoneNumber() {
        return phoneNumber;
    }

    public static boolean isUserLoggedIn() {
        return isLoggedIn;
    }

    public static void setUserId(int userId) {
        LoginController.userId = userId;
    }

    public static void setFirstName(String firstName) {
        LoginController.firstName = firstName;
    }

    public static void setLastName(String lastName) {
        LoginController.lastName = lastName;
    }

    public static void setHomeAddress(String homeAddress) {
        LoginController.homeAddress = homeAddress;
    }

    public static void setPhoneNumber(int phoneNumber) {
        LoginController.phoneNumber = phoneNumber;
    }
    public static void setAuthenticatedUser(User authenticatedUser){
        LoginController.authenticatedUser = authenticatedUser;
    }
    public static void setLoggedIn(boolean loggedIn) {
        isLoggedIn = loggedIn;
    }
}
