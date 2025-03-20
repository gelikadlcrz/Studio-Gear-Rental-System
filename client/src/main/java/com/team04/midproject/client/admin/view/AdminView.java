package com.team04.midproject.client.admin.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.Socket;
import java.util.Objects;

// TODO Transfer admin landing page view code here
public class AdminView extends Application {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 1234;

    @Override public void start(Stage stage) throws IOException {
        // commented out for testing purposes
/*
        // Validate server connection before loading page
        if (!checkServerConnection()) {
            showConnectionErrorAlert();
            return;
        }
*/

        FXMLLoader fxmlLoader = new FXMLLoader(AdminView.class.getResource("/admin/fxml/AdminView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
        stage.setTitle("Gear Rental System (Admin View)");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

/*    private boolean checkServerConnection() {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT)) {
            System.out.println("Successfully connected to server.");
            return true;
        } catch (IOException e) {
            System.out.println("Could not connect to the server.");
            return false;
        }
    }

    *//**
     * Error alert if server is not running and this application is initialized.
     *//*
    private void showConnectionErrorAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Connection Error");
            alert.setContentText("Could not connect to the server.");
            alert.showAndWait();
            Platform.exit(); // Exit the application
        });
    }
    */
}
