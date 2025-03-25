package com.team04.midproject.client.admin.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import com.team04.midproject.client.admin.view.AdminView;
import com.team04.midproject.client.admin.model.AdminModel;
import service.AdminService;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.util.*;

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
    private AdminService adminService;

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }
    @FXML
    public void initialize() {
        try {
            // Initialize logo image
            if (idLogo != null) {
                Image logoImage = new Image(Objects.requireNonNull(
                        getClass().getResourceAsStream("/user/images/gearRentalTextImg.png")));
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
            // Validate inputs
            if (inputGearName.getText().isEmpty() ||
                    gearTypeChoiceBox.getValue() == null ||
                    inputRatePerDay.getText().isEmpty()) {
                showAlert("Error", "Please fill all required fields");
                return;
            }

            // Create JSON data using Map
            Map<String, Object> gearData = new HashMap<>();
            gearData.put("name", inputGearName.getText());
            gearData.put("type", gearTypeChoiceBox.getValue());
            gearData.put("rate", Double.parseDouble(inputRatePerDay.getText()));
            gearData.put("description", inputGearDescription.getText());
            gearData.put("available", markAsAvailable.isSelected());
            gearData.put("image", imageBase64 != null ? imageBase64 : "");
            gearData.put("isActive", markAsActive.isSelected());

            // Convert to JSON string using Gson
            String gearJson = gson.toJson(gearData);

            // Call the service
            String serverResponse = AdminModel.addGearToServer(gearJson);

            // Handle response
            Platform.runLater(() -> {
                Alert alert = new Alert(serverResponse.startsWith("Success") ?
                        Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
                alert.setTitle("Add Gear");
                alert.setContentText(serverResponse);
                alert.showAndWait();

                if (serverResponse.startsWith("Success")) {
                    clearForm();
                }
            });

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid rate");
        } catch (Exception e) {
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
    private Document createGearDocument() throws ParserConfigurationException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document document = documentBuilder.newDocument();

        try {
            String gearUUID = UUID.randomUUID().toString();
            String gearName = inputGearName.getText();
            String rateText = inputRatePerDay.getText();
            boolean gearAvailability = markAsAvailable.isSelected();
            String gearDescription = inputGearDescription.getText();
            String gearType = gearTypeChoiceBox.getSelectionModel().getSelectedItem();
            boolean isGearActive = markAsActive.isSelected();

            if (gearName.isEmpty() || rateText.isEmpty() || gearDescription.isEmpty() || gearType == null) {
                showAlert("Error", "Please fill in all required fields.");
                return null;
            }

            double gearRate;
            try {
                gearRate = Double.parseDouble(rateText);
                if (gearRate <= 0) {
                    showAlert("Error", "Rate per day must be a positive number.");
                    return null;
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid numeric rate.");
                return null;
            }

            Element root = document.createElement("equipment");
            document.appendChild(root);

            Element gear = document.createElement("gear");
            root.appendChild(gear);
            gear.setAttribute("type", gearType);

            Element id = document.createElement("id");
            id.appendChild(document.createTextNode(gearUUID));

            Element name = document.createElement("name");
            name.appendChild(document.createTextNode(gearName));

            Element rate = document.createElement("rate");
            rate.appendChild(document.createTextNode(String.valueOf(gearRate)));

            Element description = document.createElement("description");
            description.appendChild(document.createTextNode(gearDescription));

            Element available = document.createElement("available");
            available.appendChild(document.createTextNode(String.valueOf(gearAvailability)));

            Element image = document.createElement("image");
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                image.appendChild(document.createTextNode(imageBase64));
            } else {
                image.appendChild(document.createTextNode("null"));
            }

            Element isActive = document.createElement("isactive");
            isActive.appendChild(document.createTextNode(String.valueOf(isGearActive)));

            gear.appendChild(id);
            gear.appendChild(name);
            gear.appendChild(rate);
            gear.appendChild(description);
            gear.appendChild(available);
            gear.appendChild(image);
            gear.appendChild(isActive);

            return document;
        } catch (Exception e) {
            showAlert("Error", "An unexpected error occurred. Please try again.");
            return null;
        }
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