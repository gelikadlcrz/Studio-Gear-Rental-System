package com.team04.midproject.client.user.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import model.Gear;

import java.io.ByteArrayInputStream;
import java.util.Base64;


public class GearDetailedViewController {

    @FXML
    private ImageView gearImage;

    @FXML
    private Label gearNameLabel;

    @FXML
    private Label gearTypeLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label rentalRateLabel;

    private Gear selectedGear;

    public void setSelectedGear(Gear gear) {
        this.selectedGear = gear;
        updateUI();
    }

    /**
     * Load gear details
     */
    private void updateUI() {
        if (selectedGear != null) {
            gearNameLabel.setText(selectedGear.getGearName());
            gearTypeLabel.setText(selectedGear.getType());
            descriptionLabel.setText(selectedGear.getDescription());
            rentalRateLabel.setText(String.valueOf(selectedGear.getRentalRate()));

            // Decode and set the image
            Image image = decodeBase64Image(selectedGear.getImageString());
            gearImage.setImage(image);
        }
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



    /**
     *
     * @throws Exception
     */
    public void showLoginView() throws Exception {
        if (LoginController.isUserLoggedIn()) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserInformationView.fxml"));
            Parent userInformationView = loader.load();

            UserInformationController userInformationController = loader.getController();
            userInformationController.setSelectedGear(selectedGear);

            userInformationController.setUserId(LoginController.getUserId());
            userInformationController.setFirstName(LoginController.getFirstName());
            userInformationController.setLastName(LoginController.getLastName());
            userInformationController.setHomeAddress(LoginController.getHomeAddress());
            userInformationController.setPhoneNumber(LoginController.getPhoneNumber());

            Scene scene = new Scene(userInformationView);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("User Information");
            stage.show();
        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SignUpView.fxml"));
            Parent signUpView = loader.load();

            SignUpController signUpController = loader.getController();
            signUpController.setSelectedGear(selectedGear);
            signUpController.setTarget("userInfo");
            Stage signUpStage = new Stage();
            signUpStage.setScene(new Scene(signUpView));
            signUpStage.setTitle("Sign Up");
            signUpStage.show();
        }
    }
}