package com.team04.midproject.client.user.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.UserService;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Objects;

public class UserView extends Application {

    @Override
    public void start(Stage stage) throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry("localhost", 12345);

        UserService userService = (UserService) registry.lookup("userservice");
        userService.fetchGearListings(); // Gear listings
        try {
            initializeUI(stage);
        } catch (IOException e) {
            e.printStackTrace();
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
}
