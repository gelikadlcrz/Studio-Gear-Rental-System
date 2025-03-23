package com.team04.midproject.client.user.view;

import com.team04.midproject.client.user.controller.ListingTileController;
import com.team04.midproject.client.user.controller.UserViewController;
import com.team04.midproject.client.user.model.UserModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Gear;
import service.DataListener;
import service.UserService;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.util.ArrayList;
import java.util.Objects;

public class UserView extends Application {

    private static UserService userService;

    public static void setUserService(UserService userService) {
        UserView.userService = userService;
    }

    @Override
    public void start(Stage stage) {
        try {
            if (userService != null) {
                System.out.println("Accessing user service stub...");

                ArrayList<Gear> gearListings = userService.getAllGearListings(new UserModel(userService));

                initializeUI(stage, gearListings);
            } else {
                System.err.println("User service stub could not be accessed.");
            }
        } catch (IOException e) {
            System.err.println("Error loading view: " + e.getMessage());
            e.printStackTrace();
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }
    }

    private void initializeUI(Stage stage, ArrayList<Gear> gearListings) throws IOException, NotBoundException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

        UserViewController controller = fxmlLoader.getController();
        controller.setGearListings(gearListings);

        stage.setTitle("Gear Rental System");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }
}
