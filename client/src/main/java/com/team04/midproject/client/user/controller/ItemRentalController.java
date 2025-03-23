package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import com.team04.midproject.client.user.view.UserView;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import model.Gear;
import model.Rental;


import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

public class ItemRentalController {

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

    Rental rental;
    Gear gear;

    public void setData(Rental rental) {
        this.rental = rental;
        gearName.setText(rental.getGearName());
        rate.setText(String.valueOf(rental.getRate()));
        startDate.setText(String.valueOf(rental.getPickUpDate()));
        endDate.setText(rental.getReturnDate());
        totalRate.setText(String.valueOf(rental.getTotalRate()));
        statusText.setText(rental.getStatus());

        // Check if the rental image is not null
        if (!rental.getImg().equals("null")) {
            String rentalGearId = rental.getGearId();
                // Get the Base64 encoded image string from the Rental object
                String base64Image = rental.getImg(); // Assuming this is the image data as a string
                Image rentalImage = decodeBase64Image(base64Image);
                img.setImage(rentalImage);
        } else {
            // Set a default image if missing
//            img.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("client/src/main/resources/user/images/null_image.png"))));
        }

        // Disable the cancel button if the rental request is already accepted
        if (!rental.getStatus().equals("Pending")) {
            cancelButton.setStyle("-fx-background-color: gray; -fx-text-fill: black;");
            cancelButton.setDisable(true);
        }
    }

    public void cancelRentalTransaction() throws IOException, ClassNotFoundException {

        UserModel userModel = new UserModel();

        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Cancellation");
            alert.setHeaderText("Cancel Rental");
            alert.setContentText("Are you sure you want to withdraw this request?");

            // Add buttons
            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            // Handle button click
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                rental.setStatus( "Cancelled");
                userModel.changeRentalStatus(rental,"Cancelled");
            }
        });

        //refreshes ui
        ManageRentalsController manageRentalController = new ManageRentalsController();
        manageRentalController.displayPending();
    }

    // Method to decode a Base64 string into an Image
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