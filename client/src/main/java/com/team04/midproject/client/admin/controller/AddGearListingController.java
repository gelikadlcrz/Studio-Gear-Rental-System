package com.team04.midproject.client.admin.controller;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Admin;
import model.Gear;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import com.team04.midproject.client.admin.view.AdminView;
import com.team04.midproject.client.admin.model.AdminModel;
import service.AdminService;
import service.DataListener;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.rmi.RemoteException;
import java.util.*;

import static com.team04.midproject.client.admin.controller.AdminViewController.adminModel;

public class AddGearListingController {

    @FXML public Button addEquipmentButton;
    @FXML private Button cancelButton;
    @FXML public TextField inputRatePerDay;
    @FXML public CheckBox markAsAvailable;
    @FXML public TextField inputGearDescription;
    @FXML public CheckBox markAsActive;
    @FXML private ChoiceBox<String> gearTypeChoiceBox;
    @FXML private TextField inputGearName;
    @FXML private StackPane imageContainer;
    @FXML private ImageView idLogo;
    private static String imageBase64;
    private final Gson gson = new GsonBuilder().create();
    private AdminService adminService = AdminViewController.adminService;
    private DataListener DataListener;


    @FXML
    public void initialize() {
        try {
            // Initialize logo image
            if (idLogo != null) {
                Image logoImage = new Image(Objects.requireNonNull(
                        getClass().getResource("/com/team04/midproject/client/admin/images/gearRentalTextImg.png")).toExternalForm());
                idLogo.setImage(logoImage);
            }

            // Set up ChoiceBox click handler
            if (gearTypeChoiceBox != null) {
                gearTypeChoiceBox.setOnMouseClicked(this::populateGearTypeChoices);
            }

            // Initialize buttons
            if (cancelButton != null) {
                cancelButton.setOnAction(this::toAdminView);
            }
            if (addEquipmentButton != null) {
                addEquipmentButton.setOnAction(this::addGearListing);
            }

        } catch (Exception e) {
            System.err.println("Initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public void populateGearTypeChoices(MouseEvent mouseEvent) {
        if (gearTypeChoiceBox.getItems().isEmpty()) {
            ObservableList<String> gearTypes = FXCollections.observableArrayList(
                    "camera", "audio", "lighting", "rigs", "backdrops", "monitors"
            );
            gearTypeChoiceBox.setItems(gearTypes);

            // Optional: Show the dropdown immediately
            Platform.runLater(() -> gearTypeChoiceBox.show());
        }
    }

    public void addGearListing(ActionEvent actionEvent) {
        try {
            // Validate required fields
            if (inputGearName.getText().isEmpty() ||
                    gearTypeChoiceBox.getValue() == null ||
                    inputRatePerDay.getText().isEmpty() ||
                    inputGearDescription.getText().isEmpty()) {

                showAlert("Missing Fields", "Please fill all required fields");
                return;
            }

            // Validate rate format
            double rate;
            try {
                rate = Double.parseDouble(inputRatePerDay.getText());
            } catch (NumberFormatException e) {
                showAlert("Invalid Rate", "Please enter a valid rental rate");
                return;
            }

            // Create new Gear object
            Gear newGear = new Gear();
            newGear.setGearName(inputGearName.getText());
            newGear.setType(gearTypeChoiceBox.getValue());
            newGear.setRentalRate(rate);
            newGear.setDescription(inputGearDescription.getText());
//            newGear.setAvailable(markAsAvailable.isSelected());
//            newGear.setActive(markAsActive.isSelected());
            newGear.setImageString(imageBase64);

            // Call service
           adminService.addGearListing(adminModel, newGear);

            // Clear form and show success
            clearForm();
            showAlert("Success", "Gear listing added successfully!");

            // Return to admin view
            toAdminView(actionEvent);

        } catch (RemoteException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to add gear: " + e.getMessage());
        }
    }

    private void clearForm() {
        inputGearName.clear();
        inputRatePerDay.clear();
        inputGearDescription.clear();
        gearTypeChoiceBox.getSelectionModel().clearSelection();
        markAsAvailable.setSelected(false);
        markAsActive.setSelected(false);
        imageContainer.getChildren().clear();
        imageBase64 = null;
    }

    private void toAdminView(ActionEvent event) {
        try {
            // Load the AdminView FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
            Parent root = loader.load();

            // Get the current stage
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Set up the AdminViewController
            AdminViewController controller = loader.getController();
            controller.setAdminService(adminService); // Make sure you have adminService available

            // Create new scene and show
            Scene scene = new Scene(root);
            currentStage.setScene(scene);
            currentStage.show();

        } catch (IOException e) {
            showAlert("Error", "Unable to load the Admin View: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            Platform.runLater(() -> {
                ImageView imageView = createImageView(file);
                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(imageView);

                try {
                    imageBase64 = encodeFileToBase64(file);
                    System.out.println("Base64 string: " + imageBase64.substring(0, 255));
                } catch (IOException e) {
                    System.err.println("Error converting image to Base64: " + e.getMessage());
                    imageBase64 = null;
                }
            });
        }
    }

    private String encodeFileToBase64(File file) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        byte[] bytes = new byte[(int) file.length()];
        fileInputStream.read(bytes);
        fileInputStream.close();
        return Base64.getEncoder().encodeToString(bytes);
    }

    private ImageView createImageView(File file) {
        Image image = new Image(file.toURI().toString());
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(180);
        imageView.setFitHeight(130);
        imageView.setPreserveRatio(true);
        return imageView;
    }
}