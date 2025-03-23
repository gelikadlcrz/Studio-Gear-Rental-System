package com.team04.midproject.client.admin.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Gear;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

// TODO Transfer admin landing page controller code here
public class AdminViewController {

    public Button editButton;
    @FXML private Button addButton;

    // TODO Convert to ObservableList
    ArrayList<Gear> gearListings;

    public void setGearListings(ArrayList<Gear> gearListings) {
        this.gearListings = gearListings;
    }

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
