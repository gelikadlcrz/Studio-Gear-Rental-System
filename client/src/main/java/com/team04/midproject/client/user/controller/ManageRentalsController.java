package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import model.Gear;
import model.Rental;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ManageRentalsController {

    @FXML
    private Button CancelledButton = new Button();

    @FXML
    private Button CompletedButton = new Button();

    @FXML
    private Button activeButton = new Button();

    @FXML
    private GridPane grid = new GridPane();

    @FXML
    private Button pendingButton = new Button();


    ArrayList<Rental> rentals = new ArrayList<>();
    List<Gear> gears = new ArrayList<>();

    String underline = "-fx-background-color: white; " +
            "-fx-border-color: transparent transparent black transparent; " +
            "-fx-border-width: 0 0 2px 0;";
    String removeUnderline = "-fx-background-color: white; " +
            "-fx-border-color: transparent transparent transparent transparent; ";

    int currUserId ;

    public void loadData() throws RemoteException {
        UserModel userModel = new UserModel();
        rentals = userModel.getRentalRecords();
        gears = userModel.getGearListings();
        currUserId = LoginController.getUserId();
    }

    @FXML
    public void initialize() throws RemoteException {
        loadData();
        displayRentalsByStatus("Pending");
    }

    private void displayRentalsByStatus(String status) {
        setUnderline(status);
        grid.getChildren().clear(); // Clear previous items

        List<Rental> filteredRentals = rentals.stream()
                .filter(rental -> rental.getStatus().equalsIgnoreCase(status))
                .toList();
        String currUserIdString = String.valueOf(currUserId);
        filteredRentals = filteredRentals.stream()
                .filter(rental -> String.valueOf(rental.getUserId()).equalsIgnoreCase(currUserIdString)).
                toList();

        int column = 1;
        int row = 1;
        try {
            for (Rental rental : filteredRentals) {
                FXMLLoader fxmlLoader = new FXMLLoader();
                fxmlLoader.setLocation(getClass().getResource("/com/team04/midproject/client/user/fxml/itemRental.fxml"));
                AnchorPane anchorPane = fxmlLoader.load();

                anchorPane.setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-border-radius: 5px;");

                ItemRentalController itemController = fxmlLoader.getController();
                itemController.setData(rental);

                grid.add(anchorPane, column, row++);
                // Set grid width
                grid.setMinWidth(Region.USE_COMPUTED_SIZE);
                grid.setPrefWidth(Region.USE_COMPUTED_SIZE);
                grid.setMaxWidth(Region.USE_PREF_SIZE);

                // Set grid height
                grid.setMinHeight(Region.USE_COMPUTED_SIZE);
                grid.setPrefHeight(Region.USE_COMPUTED_SIZE);
                grid.setMaxHeight(Region.USE_PREF_SIZE);

                GridPane.setMargin(anchorPane, new Insets(10));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void displayPending() throws RemoteException {
        loadData();
        displayRentalsByStatus("pending");
    }

    public void displayCompleted() throws RemoteException {
        loadData();
        displayRentalsByStatus("completed");
    }

    public void displayCancelled() throws RemoteException {
        loadData();
        displayRentalsByStatus("cancelled");
    }

    public void displayActive() throws RemoteException {
        loadData();
        displayRentalsByStatus("active");
    }

    public void setUnderline(String clickedButton) {
        // Remove underline from all buttons first
        CancelledButton.setStyle(removeUnderline);
        CompletedButton.setStyle(removeUnderline);
        activeButton.setStyle(removeUnderline);
        pendingButton.setStyle(removeUnderline);

        // Apply underline only to the clicked button
        switch (clickedButton) {
            case "pending" -> pendingButton.setStyle(underline);
            case "completed" -> CompletedButton.setStyle(underline);
            case "cancelled" -> CancelledButton.setStyle(underline);
            case "active" -> activeButton.setStyle(underline);
            default -> {
            }
            // No action needed for unknown input
        }
    }
}
