package com.team04.midproject.client.user.view;

import com.team04.midproject.client.user.model.UserModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.DataListener;
import service.UserService;

import java.io.IOException;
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

                System.out.println(userService.getAllGearListings(new UserModel(userService))); // test
                initializeUI(stage);
            } else {
                System.err.println("User service stub could not be accessed.");
            }
        } catch (IOException e) {
            System.err.println("Error loading view: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initializeUI(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
        stage.setTitle("Gear Rental System");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }
}
