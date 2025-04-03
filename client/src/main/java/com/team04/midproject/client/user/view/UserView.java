package com.team04.midproject.client.user.view;

import com.team04.midproject.client.user.model.UserModel;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import model.Rental;
import service.UserService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Objects;

// TODO Transfer user landing page code here
public class UserView extends Application {

        public static String SERVER_ADDRESS = "LocalHost";
        private static final int SERVER_PORT = 1234;
        private Stage primaryStage;
        public static UserService userService = null;
        public static UserModel userModel = null;

    public static void setServerAddress(String address) {
            SERVER_ADDRESS = address;

    }

    public static String getServerAddress() {
        return SERVER_ADDRESS;
    }

    @Override
        public void start(Stage stage) throws IOException {


            try {
                loadDataFromServer();
                this.primaryStage = stage;
            } catch (Exception e) {
                e.printStackTrace();
                showConnectionErrorAlert(e);
                return;
            }

            initializeUI(stage);
        }

    private void loadDataFromServer() {
        try {
            System.out.println("Attempting to connect to RMI registry...");

            Registry reg = LocateRegistry.getRegistry(SERVER_ADDRESS, 1234); // lowercase "localhost"
            System.out.println("RMI registry located successfully.");

            userService = (UserService) reg.lookup("userservice");
            System.out.println("UserService successfully looked up.");

            userModel = new UserModel();
            System.out.println("UserModel initialized.");

            ArrayList<Rental> rentals = userService.getAllRentals(userModel);
            System.out.println("Fetched rentals from server: " + rentals.size());

            for (Rental rental : rentals) {
                System.out.println("- " + rental.getGearName());
            }

        } catch (RemoteException e) {
            System.err.println("RemoteException: " + e.getMessage());
            e.printStackTrace();
            showConnectionErrorAlert(e);
        } catch (NotBoundException e) {
            System.err.println("NotBoundException: " + e.getMessage());
            e.printStackTrace();
            showConnectionErrorAlert(e);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            showConnectionErrorAlert(e);
        }
    }



    private void initializeUI(Stage stage) throws IOException {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserView.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/style.css")).toExternalForm());
            stage.setTitle("Gear Rental System");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.show();
        }


        /**
         * Shows an error alert and exits the application if the server is unreachable.
         */
        private void showConnectionErrorAlert(Exception e) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Connection Error");
                alert.setContentText("Could not connect to the server.");
                alert.showAndWait();
                Platform.exit(); // Exit the application
            });
        }

        // Refreshing functionalities
        private static UserView instance;

        public UserView() {
            instance = this;
        }

        public static UserView getInstance() {
            return instance;
        }

        public void refreshData() {
            try {
                Platform.runLater(() -> {
                    try {
                        Stage currentStage = primaryStage;

                        currentStage.close();

                        UserView refreshedUserApp = new UserView();
                        Stage refreshedStage = new Stage();
                        refreshedUserApp.start(refreshedStage);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
}
