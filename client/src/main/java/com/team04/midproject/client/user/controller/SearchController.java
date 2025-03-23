package com.team04.midproject.client.user.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class SearchController {
    @FXML
    private TilePane searchTilePane;
    @FXML
    private TextField searchTextField;
    @FXML
    private Stage searchStage;
    @FXML
    private VBox vBoxLanding;
    @FXML
    private VBox listingVBox;
    @FXML
    private ScrollPane scrollPaneLanding;
    @FXML
    private ChoiceBox<String> choiceBoxSort;
    @FXML
    private Label labelProductCount;

    private ListingTileController listingTileController = new ListingTileController();

    public SearchController() throws IOException {
    }


    @FXML
    public void initialize() throws IOException {
        if (searchTextField != null) {
            searchTextField.textProperty().addListener((observable, oldValue, newValue) -> {
                try {
                    updateSearchResults(newValue);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        choiceBoxSort.getItems().addAll("Price: Low to High", "Price: High to Low");

        choiceBoxSort.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                sortSearchResults(newValue);
                sortCategoryResults(newValue);
            }
        });


    }

    public void updateSearchResults(String searchQuery) throws IOException {
        if (searchTilePane == null) {
            System.out.println("searchTilePane is null.");
            return;
        }
        searchTilePane.getChildren().clear();
        ListingTileController listingTileController = new ListingTileController();
        listingTileController.setSearchTilePane(searchTilePane);
        listingTileController.loadSearchData(searchQuery);

        String sortOrder = choiceBoxSort.getValue();
        if (sortOrder != null) {
            sortSearchResults(sortOrder);
        }

        labelProductCount.setText("Showing " + searchTilePane.getChildren().size() + " result/s");
    }

    private void sortSearchResults(String sortOrder) {
        if (searchTilePane == null || searchTilePane.getChildren().isEmpty()) {
            System.out.println("No items to sort.");
            return;
        }

        boolean ascending = sortOrder.equals("Price: Low to High");

        ArrayList<Node> sortedListings = new ArrayList<>(searchTilePane.getChildren());

        sortedListings.sort((a, b) -> {
            ListingTileController controllerA = (ListingTileController) a.getUserData();
            ListingTileController controllerB = (ListingTileController) b.getUserData();

            if (controllerA == null || controllerB == null) return 0;

            double priceA = controllerA.getCurrentGear().getRentalRate();
            double priceB = controllerB.getCurrentGear().getRentalRate();
            return ascending ? Double.compare(priceA, priceB) : Double.compare(priceB, priceA);
        });

        searchTilePane.getChildren().clear();
        searchTilePane.getChildren().addAll(sortedListings);
    }

    private void sortCategoryResults(String sortOrder){
        if (searchTilePane == null || searchTilePane.getChildren().isEmpty()) {
            System.out.println("No items to sort.");
            return;
        }

        boolean ascending = sortOrder.equals("Price: Low to High");
        ArrayList<Node> sortedListings = new ArrayList<>(searchTilePane.getChildren());
        sortedListings.sort((a, b) -> {
            ListingTileController controllerA = (ListingTileController) a.getUserData();
            ListingTileController controllerB = (ListingTileController) b.getUserData();

            if (controllerA == null || controllerB == null) return 0;

            double priceA = controllerA.getCurrentGear().getRentalRate();
            double priceB = controllerB.getCurrentGear().getRentalRate();
            return ascending ? Double.compare(priceA, priceB) : Double.compare(priceB, priceA);
        });
        searchTilePane.getChildren().clear();
        searchTilePane.getChildren().addAll(sortedListings);

    }

    public void categoryResults(String searchQuery) throws IOException {
        if (searchTilePane == null) {
            System.out.println("searchTilePane is null.");
            return;
        }
        ListingTileController listingTileController = new ListingTileController();
        listingTileController.setSearchTilePane(searchTilePane);
        listingTileController.loadCategorySearchData(searchQuery);
        labelProductCount.setText("Showing " + searchTilePane.getChildren().size() + " result/s");
    }

}
