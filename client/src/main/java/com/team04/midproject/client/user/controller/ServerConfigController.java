package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

import static model.LogEntry.logAct;

public class ServerConfigController extends Application {
    @FXML
    private VBox parentContainer;

    Stage stage;

    private void initializeUI() throws IOException {
        this.stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/ServerConfig.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/style.css")).toExternalForm());
        stage.setTitle("Gear Rental System");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void enterServerIp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/EnterServerAddress.fxml"));
            AnchorPane enterIpPane = loader.load();
            parentContainer.getChildren().setAll(enterIpPane);
            logAct("User", "User Connection", "User connected via IP address");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    void setToLocal(ActionEvent event) {
        UserView.setServerAddress("localhost");

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
        logAct("User", "User Connection", "User connected via localhost");

        startUserView();
    }

    private void startUserView() {
        try {
            UserView userView = new UserView();
            Stage userStage = new Stage();
            userView.start(userStage);

            // Close the server config window after opening UserView
            if (this.stage != null) {
                this.stage.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void start(Stage stage) throws Exception {
        initializeUI();
    }
}
