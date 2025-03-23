package com.team04.midproject.client.admin.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

// TODO Transfer admin landing page controller code here
public class AdminViewController {

    public Button editButton;
    @FXML
    private Button addButton;

    @FXML
    public void initialize() {
        addButton.setOnAction(this::addGearListing);
        editButton.setOnAction(this::editGearListing);
    }

    private void addGearListing(ActionEvent event) {
        try {
            Parent addGear = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/AddEquipment.fxml")));
            Scene scene = new Scene(addGear);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Add Equipment");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current login window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void editGearListing(ActionEvent event) {

        // SELECTED GEAR FUNCTIONALITY HERE

        try {
            Parent editGear = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/EditEquipment.fxml")));
            Scene scene = new Scene(editGear);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Edit Equipment");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current login window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
