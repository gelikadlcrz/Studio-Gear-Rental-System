package com.team04.midproject.client.user.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.rmi.NotBoundException;

/**
 * RENAMED FROM UserController to UserViewController
 */
public class UserViewController {

    @FXML
    private TilePane landingTilePane;

    @FXML
    public void initialize() {
        ListingTileController listingTileController = new ListingTileController();
        listingTileController.setLandingTilePane(landingTilePane);

/*        try {
            listingTileController.loadListingData();
        } catch (IOException | NotBoundException e) {
            System.out.println("Unable to load gear listings...");
            e.printStackTrace();
        }*/
    }

    public void showSearchResult(ActionEvent actionEvent) {
    }

    public void showRentals(ActionEvent actionEvent) {
    }

    public void handleCategoryClick(MouseEvent mouseEvent) {

    }
}
