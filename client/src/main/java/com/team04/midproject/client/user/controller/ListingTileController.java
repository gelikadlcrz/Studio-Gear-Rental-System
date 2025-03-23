package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import model.Gear;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.util.ArrayList;

public class ListingTileController {

    public Label gearNameLabel;
    public Label gearPriceLabel;
    public Button detailedViewButton;
    public ImageView gearImage;

    private TilePane landingTilePane;

    static ArrayList<Gear> gearListings = new ArrayList<>();
    private boolean isDataLoaded = false;

    public TilePane getLandingTilePane() {
        return landingTilePane;
    }

    public void setLandingTilePane(TilePane landingTilePane) {
        this.landingTilePane = landingTilePane;
    }

    public void loadListingData() throws IOException, NotBoundException {
        if (isDataLoaded) {
            return;
        }

        UserModel userModel = new UserModel();
        gearListings = userModel.getGearListings();

        for (Gear gear : gearListings) {
            // if (gear.isActive()) {
            // }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/ListingTile.fxml"));
            VBox listingTile = loader.load();

            gearNameLabel.setText(gear.getGearName());
            gearPriceLabel.setText("PHP " + gear.getRentalRate() + " /day");

            landingTilePane.getChildren().add(listingTile);

            isDataLoaded = true;
        }
    }
}
