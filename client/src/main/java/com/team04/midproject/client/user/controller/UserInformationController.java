package com.team04.midproject.client.user.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Gear;
import model.User;


public class UserInformationController {
    private int userId;
    private String firstName;
    private String lastName;
    private String homeAddress;
    private int phoneNumber;

    @FXML
    private Label firstNameLabel;
    @FXML
    private Label lastNameLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label phoneNumberLabel;

    private Gear selectedGear;

    public void setSelectedGear(Gear gear) {
        this.selectedGear = gear;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        if (firstNameLabel != null) {
            firstNameLabel.setText(firstName);
        }
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        if (lastNameLabel != null) {
            lastNameLabel.setText(lastName);
        }
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
        if (addressLabel != null) {
            addressLabel.setText(homeAddress);
        }
    }

    public void setPhoneNumber(int phoneNumber) {
        this.phoneNumber = phoneNumber;
        if (phoneNumberLabel != null) {
            phoneNumberLabel.setText(String.valueOf(phoneNumber));
        }
    }

    public void showSelectDatesView(ActionEvent event) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SelectDatesView.fxml"));
        Parent selectDatesView = loader.load();

        SelectDatesController selectDatesController = loader.getController();
        selectDatesController.setSelectedGear(selectedGear);
        selectDatesController.setUserId(userId);

        Scene scene = new Scene(selectDatesView);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();

        Stage userInfoStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        userInfoStage.close();
    }
}
