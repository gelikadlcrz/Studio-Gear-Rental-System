package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.InetAddress;
import java.util.Objects;

public class EnterServerAddressController {

    @FXML
    private AnchorPane ParentPane;

    @FXML
    private VBox enterIp;

    @FXML
    private TextField ipAddressTextField;

    @FXML
    void backToSelection(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/ServerConfig.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/style.css")).toExternalForm());
        stage.setTitle("Gear Rental System");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        Stage currentStage = (Stage) ParentPane.getScene().getWindow();
        currentStage.close();
    }

    @FXML
    void setToRemote(ActionEvent event) {
        String ipAddress = ipAddressTextField.getText().trim();

        if (ipAddress.isEmpty()) {
            showErrorDialog("Error", "Please enter an IP address.");
            return;
        }

        // Check if the IP is reachable
        if (!isServerReachable(ipAddress)) {
            showErrorDialog("Connection Failed", "The server is unreachable. Please check the IP address.");
            return;
        }

        // Set server address
        UserView.setServerAddress(ipAddress);

        // Close the current window before opening a new one
        Stage currentStage = (Stage) ParentPane.getScene().getWindow();
        currentStage.close();

        // Start UserView
        try {
            UserView userView = new UserView();
            Stage userStage = new Stage();
            userView.start(userStage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isServerReachable(String ipAddress) {
        try {
            InetAddress address = InetAddress.getByName(ipAddress);
            return address.isReachable(2000); // Timeout: 2 seconds
        } catch (IOException e) {
            return false;
        }
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
