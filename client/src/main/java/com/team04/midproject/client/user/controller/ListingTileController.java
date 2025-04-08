package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Gear;



import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ListingTileController {

    @FXML
    private Label gearNameLabel;
    @FXML
    private Label gearPriceLabel;
    @FXML
    private ImageView gearImage;

    private TilePane landingTilePane;

    private TilePane searchTilePane;

    @FXML
    private Button detailedViewButton;

    private Gear currentGear;

    public ListingTileController() throws IOException {
    }

    public void setLandingTilePane(TilePane landingTilePane) {
        this.landingTilePane = landingTilePane;
    }

    public void setSearchTilePane(TilePane searchTilePane) {
        this.searchTilePane = searchTilePane;
    }

    List<Gear> gears = new ArrayList<>();
    private boolean isDataLoaded = false;


    public Gear getCurrentGear() {
        return currentGear;
    }

    public void loadListingData() throws IOException {
        if (isDataLoaded) {
            return;
        }

        UserModel userModel = new UserModel();
        gears = userModel.getGearListings();

        for (Gear gear : gears) {
            if (gear.getActive()) {
                FXMLLoader fxmlLoader = new FXMLLoader();
                fxmlLoader.setLocation(getClass().getResource("/com/team04/midproject/client/user/fxml/ListingTile.fxml"));
                VBox listingTile = fxmlLoader.load();
                ListingTileController controller = fxmlLoader.getController();

                controller.gearNameLabel.setText(gear.getGearName());
                controller.gearPriceLabel.setText("PHP " + gear.getRentalRate() + " /day");

                Image image = gear.decodeBase64Image(gear.getImageString());
                controller.gearImage.setImage(image);

                controller.currentGear = gear;

                controller.detailedViewButton.setOnAction(event -> {
                    try {
                        controller.showGearDetails(event);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                landingTilePane.getChildren().add(listingTile);
            }
        }

        isDataLoaded = true;
    }



    public void loadSearchData(String searchQuery) throws IOException {
        if (isDataLoaded) {
            return;
        }

        UserModel userModel = new UserModel();
        gears = userModel.getGearListings();

        List<Gear> searchGears = gears.stream()
                .filter(gear -> gear.getGearName().toLowerCase().contains(searchQuery))
                .toList();

        for (Gear gear : searchGears) {
            if (gear.getActive()) {
                FXMLLoader fxmlLoader = new FXMLLoader();
                fxmlLoader.setLocation(getClass().getResource("/com/team04/midproject/client/user/fxml/ListingTile.fxml"));
                VBox listingTile = fxmlLoader.load();
                ListingTileController controller = fxmlLoader.getController();

                controller.gearNameLabel.setText(gear.getGearName());
                controller.gearPriceLabel.setText("PHP " + gear.getRentalRate() + " per day");

                Image image = gear.decodeBase64Image(gear.getImageString());
                controller.gearImage.setImage(image);

                controller.currentGear = gear;
                controller.detailedViewButton.setOnAction(event -> {
                    try {
                        controller.showGearDetails(event);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                controller.detailedViewButton.setOnAction(event -> controller.showGearDetails(event));
                listingTile.setUserData(controller);
                searchTilePane.getChildren().add(listingTile);
            }
        }
        isDataLoaded = true;
    }




    public void loadCategorySearchData(String searchQuery) throws IOException {
        if (searchTilePane == null) {
            System.out.println("searchTilePane is null.");
            return;
        }

        searchTilePane.getChildren().clear();

        UserModel userModel = new UserModel();
        gears = userModel.getGearListings();
        List<Gear> searchGears = gears.stream()
                .filter(gear -> gear.getType().equalsIgnoreCase(searchQuery))
                .toList();
        for (Gear gear : searchGears) {
            if (gear.getActive()) {
                FXMLLoader fxmlLoader = new FXMLLoader();
                fxmlLoader.setLocation(getClass().getResource("/com/team04/midproject/client/user/fxml/ListingTile.fxml"));
                VBox listingTile = fxmlLoader.load();
                ListingTileController controller = fxmlLoader.getController();

                controller.gearNameLabel.setText(gear.getGearName());
                controller.gearPriceLabel.setText("PHP " + gear.getRentalRate() + " per day");

                Image image = gear.decodeBase64Image(gear.getImageString());
                controller.gearImage.setImage(image);

                controller.currentGear = gear;
                controller.detailedViewButton.setOnAction(event -> controller.showGearDetails(event));
                listingTile.setUserData(controller);
                controller.detailedViewButton.setOnAction(event -> {
                    try {
                        controller.showGearDetails(event);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                searchTilePane.getChildren().add(listingTile);
            }
        }
    }

    private void showGearDetails(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/GearDetailedView.fxml"));
            Parent detailedView = loader.load();

            GearDetailedViewController detailedViewController = loader.getController();
            detailedViewController.setSelectedGear(currentGear);

            Stage stage = new Stage();
            stage.setMaxHeight(560);
            stage.setMaxWidth(860);
            stage.setScene(new Scene(detailedView));
            stage.setTitle(currentGear.getGearName());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
