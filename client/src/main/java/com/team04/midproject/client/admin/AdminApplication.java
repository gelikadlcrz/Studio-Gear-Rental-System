package com.team04.midproject.client.admin;

import com.team04.midproject.client.admin.controller.AdminLoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import service.AdminService;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Objects;

public class AdminApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminLoginView.fxml")));
            Parent loginView = loader.load();
            AdminLoginController controller = loader.getController();

            Registry registry = LocateRegistry.getRegistry("localhost", 1234); // Use localhost for testing
            AdminService adminService = (AdminService) registry.lookup("adminservice");
            controller.setAdminService(adminService);

            Scene scene = new Scene(loginView);
            primaryStage.setScene(scene); // Use primaryStage here
            primaryStage.setTitle("Admin Login");
            primaryStage.show();

        } catch (IOException | NotBoundException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Admin Login Screen. Please try again later. Error: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace(); // Print the stack trace for debugging
        }
    }

    public static void main(String[] args) {
        launch(args); // This will call the start method
    }
}