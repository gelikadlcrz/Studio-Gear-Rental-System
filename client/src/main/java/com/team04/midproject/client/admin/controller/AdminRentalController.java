package com.team04.midproject.client.admin.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import model.Admin;
import model.Rental;
import service.AdminService;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AdminRentalController {

    @FXML
    private Button CancelledButton = new Button();
    @FXML
    private Button CompletedButton = new Button();
    @FXML
    private Button activeButton = new Button();
    @FXML
    private Button pendingButton = new Button();
    @FXML
    private GridPane grid = new GridPane();
    @FXML
    private ScrollPane scrollPane = new ScrollPane();

    AdminService adminService = null;
    Admin loggedInAdmin;

    private ArrayList<Rental> rentals = new ArrayList<>();

    private final String underline = "-fx-background-color: white; " +
            "-fx-border-color: transparent transparent black transparent; " +
            "-fx-border-width: 0 0 2px 0;";
    private final String removeUnderline = "-fx-background-color: white; " +
            "-fx-border-color: transparent transparent transparent transparent; ";

    @FXML
    public void initialize(AdminService adService) {
        adminService = adService;
        loadData();
        displayRentalsByStatus("pending");
    }

    public void setAdminService(AdminService service) {
        this.adminService = service;
    }

    public void setLoggedInAdmin(Admin admin) {
        this.loggedInAdmin = admin;
    }

    private void loadData() {
        try {
            rentals = adminService.fetchRentals();
        } catch (IOException e) {
            showError("Failed to load rental data from server.");
            e.printStackTrace();
        }
    }

    private void displayRentalsByStatus(String status) {
        setUnderline(status);
        grid.getChildren().clear(); // Clear previous items

        List<Rental> filteredRentals = rentals.stream()
                .filter(rental -> rental.getStatus().equalsIgnoreCase(status))
                .toList();

        int column = 0;
        int row = 1;
        try {
            for (Rental rental : filteredRentals) {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminItemRental.fxml"));
                AnchorPane anchorPane = fxmlLoader.load();

                AdminItemRentalController adminItemRentalController = fxmlLoader.getController();
                adminItemRentalController.setData(rental, adminService);

                anchorPane.setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-border-radius: 5px;");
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
            showError("Error loading rental items.");
            e.printStackTrace();
        }
    }

    @FXML
    void displayPending(ActionEvent event) {
        loadData();
        displayRentalsByStatus("pending");

    }

    @FXML
    void displayCompleted(ActionEvent event) {
        loadData();
        displayRentalsByStatus("completed");
    }

    @FXML
    void displayCancelled(ActionEvent event) {
        loadData();
        displayRentalsByStatus("cancelled");
    }

    @FXML
    void displayActive(ActionEvent event) {
        loadData();
        displayRentalsByStatus("active");
    }

    private void setUnderline(String clickedButton) {
        CancelledButton.setStyle(removeUnderline);
        CompletedButton.setStyle(removeUnderline);
        activeButton.setStyle(removeUnderline);
        pendingButton.setStyle(removeUnderline);

        switch (clickedButton) {
            case "pending" -> pendingButton.setStyle(underline);
            case "completed" -> CompletedButton.setStyle(underline);
            case "cancelled" -> CancelledButton.setStyle(underline);
            case "active" -> activeButton.setStyle(underline);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void backToAdminPage(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
            Parent adminView = fxmlLoader.load();
            AdminViewController controller = fxmlLoader.getController();
            controller.initData(loggedInAdmin);
            controller.setAdminService(adminService);

            Scene scene = new Scene(adminView, 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

            // Set up the stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

