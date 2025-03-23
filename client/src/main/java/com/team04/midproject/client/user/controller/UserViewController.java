package com.team04.midproject.client.user.controller;

import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.TilePane;
import model.Gear;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * RENAMED FROM UserController to UserViewController
 */
// TODO Transfer UserController code here and use this as controller instead (not necessary)
public class UserViewController {

    @FXML
    private TilePane landingTilePane;

    private ArrayList<Gear> gearListings;

    public void setGearListings(ArrayList<Gear> gearListings) {
        this.gearListings = gearListings;
        loadData();
    }

    @FXML
    public void initialize() {

    }

    private void loadData() {
        try {
            ListingTileController listingTileController = new ListingTileController();
            listingTileController.setLandingTilePane(landingTilePane);
//            listingTileController.setGearListings(gearListings);
            listingTileController.loadListingData();
        } catch (IOException e) {
            System.out.println("Unable to load gear listings...");
            e.printStackTrace();
        }
    }

    public void showSearchResult(ActionEvent actionEvent) {
    }

    public void showRentals(ActionEvent actionEvent) {
    }

    public void handleCategoryClick(MouseEvent mouseEvent) {

    }
}
