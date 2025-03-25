package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.model.AdminModel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import model.Rental;
import service.AdminService;


import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;


public class AdminItemRentalController {

    @FXML
    private Button cancelButton;

    @FXML
    private Text endDate;

    @FXML
    private Text gearName;

    @FXML
    private ImageView img;

    @FXML
    private Text rate;

    @FXML
    private Text startDate;

    @FXML
    private Text totalRate;

    @FXML
    private Text statusText;

    @FXML
    private Button acceptButton;

    @FXML
    private Text userIdTextView;

    Rental rental;

    AdminService adminService;
    public void setData(Rental rental, AdminService adminService) {
        this.rental = rental;
        this.adminService = adminService;

        // Default: Enable both buttons
        cancelButton.setDisable(false);
        acceptButton.setDisable(false);

        // Default button styles
        cancelButton.setStyle("-fx-background-color:  #f7584d; -fx-text-fill: white;");
        acceptButton.setStyle("-fx-background-color:  #a1ef77; -fx-text-fill: white;");

        // Handling button logic based on rental status
        if (rental.getStatus().equals("Pending")) {
            cancelButton.setStyle("-fx-background-color:  #f7584d; -fx-text-fill: white;");
            acceptButton.setStyle("-fx-background-color:  #a1ef77; -fx-text-fill: white;");
            cancelButton.setDisable(false);
            acceptButton.setDisable(false);
            // Accept and Cancel remain enabled (default behavior)
        } else if (rental.getStatus().equals("Active")) {
            // Accept should be disabled, Cancel remains enabled
            cancelButton.setStyle("-fx-background-color:  #f7584d; -fx-text-fill: white;");
            acceptButton.setStyle("-fx-background-color:  #a1ef77; -fx-text-fill: white;");
            cancelButton.setDisable(false);
            acceptButton.setDisable(false);
            acceptButton.setText("Completed");
        } else {
            // For "Completed", "Cancelled", and any other statuses, disable both buttons
            acceptButton.setDisable(true);
            acceptButton.setStyle("-fx-background-color: gray; -fx-text-fill: black;");
            cancelButton.setDisable(true);
            cancelButton.setStyle("-fx-background-color: gray; -fx-text-fill: black;");
            acceptButton.setText("Completed");
        }

        // Set text fields
        gearName.setText(rental.getGearName());
        rate.setText(String.valueOf(rental.getRate()));
        startDate.setText(String.valueOf(rental.getPickUpDate()));
        endDate.setText(rental.getReturnDate());
        totalRate.setText(String.valueOf(rental.getTotalRate()));
        statusText.setText(rental.getStatus());
        userIdTextView.setText(String.valueOf(rental.getUserId()));

        // Load image if available
        // Check if the rental image is not null
        if (!rental.getImg().equals("null")) {
            String rentalGearId = rental.getGearId();
            // Get the Base64 encoded image string from the Rental object
            String base64Image = rental.getImg();
            Image rentalImage = decodeBase64Image(base64Image);
            img.setImage(rentalImage);
        } else {
            // Set a default image if missing
            img.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/user/images/null_image.png"))));
        }
    }



    @FXML
    void acceptRentalTransaction(ActionEvent event) throws RemoteException {
        AdminModel adminModel = new AdminModel();

            // for accepting requests
            if (rental.getStatus().equals("Pending")) {

                Platform.runLater(() -> {
                    // Show confirmation popup
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm Request");
                    alert.setHeaderText("Confirm Rental Request");
                    alert.setContentText("Are you sure you want to accept this request?");

                    // Add buttons
                    ButtonType acceptButton = new ButtonType("Confirm");
                    ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                    alert.getButtonTypes().setAll(acceptButton, cancelButton);

                    // Handle button click
                    Optional<ButtonType> result = alert.showAndWait();
                    if (result.isPresent() && result.get() == acceptButton) {
                        try {
                            adminService.manageRentalStatus(rental.getRentalId(), "Active");
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            }else{

                Platform.runLater(() -> {
                    // Show confirmation popup
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Complete Transaction");
                    alert.setHeaderText("Mark as Completed");
                    alert.setContentText("Are you sure you want to mark this transaction as completed?");

                    // Add buttons
                    ButtonType acceptButton = new ButtonType("Confirm");
                    ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                    alert.getButtonTypes().setAll(acceptButton, cancelButton);

                    // Handle button click
                    Optional<ButtonType> result = alert.showAndWait();
                    if (result.isPresent() && result.get() == acceptButton) {
                        try {
                            adminService.manageRentalStatus(rental.getRentalId(), "Completed");
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }

                    }
                });
            }

        System.out.println("Hello");
    }


    @FXML
    void cancelRentalTransaction(ActionEvent event) {

        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Cancellation");
            alert.setHeaderText("Cancel Rental");
            alert.setContentText("Are you sure you want to cancel this request?");

            // Add buttons
            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            // Handle button click
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                AdminModel adminModel = null;
                try {
                    adminModel = new AdminModel();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
                try {
                    adminService.manageRentalStatus(rental.getRentalId(), "Cancelled");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });

    }

    private Image decodeBase64Image(String base64Image) {
        // Check if the base64Image is valid
        if (base64Image == null || base64Image.isEmpty() || base64Image.equals("null")) {
            return null; // or return a default image
        }

        // Decode the Base64 string
        byte[] imageBytes = Base64.getDecoder().decode(base64Image);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
        return new Image(inputStream);
    }



    }


