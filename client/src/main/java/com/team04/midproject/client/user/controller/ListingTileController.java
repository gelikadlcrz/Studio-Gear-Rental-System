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
import java.rmi.RemoteException;
import java.util.ArrayList;

public class ListingTileController {

    public Label gearNameLabel;
    public Label gearPriceLabel;
    public Button detailedViewButton;
    public ImageView gearImage;

    private TilePane landingTilePane;

    ArrayList<Gear> gearListings = new ArrayList<>();

    public ListingTileController() throws NotBoundException, RemoteException {

    }

    public void setGearListings(ArrayList<Gear> gearListings) {
        this.gearListings = gearListings;
    }

    public TilePane getLandingTilePane() {
        return landingTilePane;
    }

    public void setLandingTilePane(TilePane landingTilePane) {
        this.landingTilePane = landingTilePane;
    }

    public void loadListingData() throws IOException, NotBoundException {
        if (gearListings == null || gearListings.isEmpty()) {
            System.err.println("No gear listings to display...");
            return;
        }

        for (Gear gear : gearListings) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/ListingTile.fxml"));
            VBox listingTile = loader.load();

            ListingTileController listingTileController = loader.getController();

            listingTileController.gearNameLabel.setText(gear.getGearName());
            listingTileController.gearPriceLabel.setText("PHP " + gear.getRentalRate() + " /day");

            Image image = gear.decodeBase64Image(gear.getBase64ImageString());
            listingTileController.gearImage.setImage(image);

            landingTilePane.getChildren().add(listingTile);
        }
    }
}
