package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.application.Platform;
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


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class LoginController {
    @FXML
    private Label loginStatus;
    @FXML
    private TextField email;
    @FXML
    private PasswordField password;

    private static final String SERVER_ADDRESS = UserView.SERVER_ADDRESS;
    private static final int SERVER_PORT = 5678;

    private static boolean isLoggedIn = true; //change this
    private Gear selectedGear;
    private static int userId = 2; //for testing
    private static String firstName;
    private static String lastName;
    private static String homeAddress;
    private static String phoneNumber;

    private UserController userController;
    private String postLoginTarget = "userInfo"; // Default target


    public LoginController() {
    }

    public void setUserController(UserController userController) {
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
            showUserInformationView(event);
        } else {
            checkLogin(event);
        }
    }
    /**
     * Handles login by verifying credentials with the AuthServer.
     */
    public void checkLogin(ActionEvent event) throws Exception {
        String userEmail = email.getText().trim();
        String userPassword = password.getText().trim();

        if (userEmail.isEmpty() && userPassword.isEmpty()) {
            loginStatus.setText("Please enter your email and password.");
            return;
        } else if (userEmail.isEmpty()) {
            loginStatus.setText("Please enter your email.");
            return;
        } else if (userPassword.isEmpty()) {
            loginStatus.setText("Please enter your password.");
            return;
        }

        if (authenticateWithServer(userEmail, userPassword)) {
            loginStatus.setText("Login successful!");
            isLoggedIn = true;

            // Determine where to redirect after login
            if ("rentals".equals(postLoginTarget)) {
                // Close the login window
                Stage currentStage = (Stage) email.getScene().getWindow();
                currentStage.close();

                // Trigger showRentals() in UserController
                if (userController != null) {
                    Platform.runLater(() -> {
                        try {
                            userController.showRentals(); // Directly show rentals
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
                }
            } else {
                showUserInformationView(event);
            }
        } else {
            loginStatus.setText("Incorrect email or password.");
        }
    }

    /**
     * Authenticates user credentials by communicating with the AuthServer.
     */
    private boolean authenticateWithServer(String email, String password) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Send credentials to AuthServer (each on a separate line)
            out.println(email);
            out.println(password);

            // Receive response from AuthServer
            String response = in.readLine();

            if ("SUCCESS".equalsIgnoreCase(response)) {
                userId = Integer.parseInt(in.readLine());
                firstName = in.readLine();
                lastName = in.readLine();
                homeAddress = in.readLine();
                phoneNumber = in.readLine();
                System.out.println("User logged in with ID: " + userId);
                System.out.println("First Name: " + firstName);

                return true;
            }

            return false;

        } catch (IOException e) {
            loginStatus.setText("Server error. Please try again later.");
            return false;
        }
    }

    public void showUserInformationView(ActionEvent event) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/user/fxml/UserInformationView.fxml"));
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

    public static String getPhoneNumber() {
        return phoneNumber;
    }

    public static boolean isUserLoggedIn() {
        return isLoggedIn;
    }
}
