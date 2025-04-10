package com.team04.midproject.client.admin.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import model.Admin;
import model.Gear;
import service.AdminService;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Objects;

import static com.team04.midproject.client.admin.controller.AdminViewController.adminModel;

public class EditGearListingController {

    @FXML public TextField inputGearName;
    @FXML public TextField inputRatePerDay;
    @FXML public TextField inputGearDescription;
    @FXML public CheckBox available;
    @FXML public StackPane imageContainer;
    @FXML public Button cancelButton;
    @FXML public Button saveChangesButton;
    @FXML public ImageView idLogo;
    public Text gearTypeText;
    private AdminService adminService;
    private Admin loggedInAdmin;
    private Gear gearToEdit;

    private static String imageBase64;
    private final Gson gson = new GsonBuilder()
            .serializeNulls()
            .setPrettyPrinting()
            .create();

    public void setGearToEdit(Gear gear) {
        this.gearToEdit = gear;
        populateFormWithGearData();
    }

    @FXML
    public void initialize() {
        try {
            if (idLogo != null) {
                Image logoImage = new Image(Objects.requireNonNull(
                        getClass().getResource("/com/team04/midproject/client/admin/images/gearRentalTextImg.png")).toExternalForm());
                idLogo.setImage(logoImage);
            }

            if (cancelButton != null) {
                cancelButton.setOnAction(this::cancelChanges);
            }
            if (saveChangesButton != null) {
                saveChangesButton.setOnAction(this::updateGearListing);
            }
            imageContainer.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1) {
                    openFileChooser();
                }
            });
        } catch (Exception e) {
            System.err.println("Initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setAdminService(AdminService service) {
        this.adminService = service;
    }

    public void setLoggedInAdmin(Admin admin) {
        this.loggedInAdmin = admin;
    }

    private void populateFormWithGearData() {
        if (gearToEdit != null) {
            Platform.runLater(() -> {
                inputGearName.setText(gearToEdit.getGearName());
                inputRatePerDay.setText(String.valueOf(gearToEdit.getRentalRate()));
                inputGearDescription.setText(gearToEdit.getDescription());
                available.setSelected(gearToEdit.isAvailable());

                if (gearToEdit.getImageString() != null && !gearToEdit.getImageString().isEmpty()) {
                    imageBase64 = gearToEdit.getImageString();
                    displayImageFromBase64(gearToEdit.getImageString());
                } else {
                    // Show placeholder if no image exists
                    imageContainer.getChildren().clear();
                    imageContainer.getChildren().add(new Text("Click to upload image"));
                }
            });
        }
    }

    private void displayImageFromBase64(String base64Image) {
        try {
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            Image image = new Image(new ByteArrayInputStream(imageBytes));
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(180);
            imageView.setFitHeight(130);
            imageView.setPreserveRatio(true);
            imageContainer.getChildren().clear();
            imageContainer.getChildren().add(imageView);
        } catch (Exception e) {
            System.err.println("Error displaying image: " + e.getMessage());
        }
    }

    @FXML
    public void updateGearListing(ActionEvent actionEvent) {
        if (gearToEdit == null) {
            showAlert("Error", "No gear selected for editing.");
            return;
        }
        try {
            if (inputGearName.getText().isEmpty() ||
                    inputRatePerDay.getText().isEmpty() ||
                    inputGearDescription.getText().isEmpty()) {
                showAlert("Missing Fields", "Please fill all required fields");
                return;
            }

            double rate;
            try {
                rate = Double.parseDouble(inputRatePerDay.getText());
            } catch (NumberFormatException e) {
                showAlert("Invalid Rate", "Please enter a valid rental rate");
                return;
            }

            gearToEdit.setGearName(inputGearName.getText());
            gearToEdit.setRentalRate(rate);
            gearToEdit.setDescription(inputGearDescription.getText());
            gearToEdit.setAvailable(available.isSelected());

            if (imageBase64 != null && !imageBase64.isEmpty()) {
                gearToEdit.setImageString(imageBase64);
            }

            adminService.editGearListing(adminModel, gearToEdit);
            String jsonResult = gson.toJson(gearToEdit);
            System.out.println("Updated Gear JSON: " + jsonResult);

            // Show success alert and return to AdminView after clicking OK
            showConfirmationAndReturn("Success", "Gear listing updated successfully!", actionEvent);

        } catch (IOException e) {
            showAlert("Error", "Failed to update gear: " + e.getMessage());
        }
    }

    @FXML
    void backToAdminPage(ActionEvent event) {
        try {

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));

            AdminViewController controller = new AdminViewController();
            controller.setAdminService(adminService);
            fxmlLoader.setController(controller);

            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

            // Set up the stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showConfirmationAndReturn(String title, String message, ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                toAdminView(event);
            }
        });
    }
    @FXML
    public void cancelChanges(ActionEvent event) {
        toAdminView(event);
    }

    private void toAdminView(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
            Parent adminView = fxmlLoader.load();
            AdminViewController controller = fxmlLoader.getController();
            controller.initData(loggedInAdmin);
            controller.setAdminService(adminService);

            Scene scene = new Scene(adminView, 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

            // Set up the stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void openFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Gear Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        // Get the current window
        Window window = imageContainer.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(window);

        if (selectedFile != null) {
            try {
                // Display the new image
                Image newImage = new Image(selectedFile.toURI().toString());
                ImageView imageView = new ImageView(newImage);
                imageView.setFitWidth(180);
                imageView.setFitHeight(130);
                imageView.setPreserveRatio(true);

                imageContainer.getChildren().clear();
                imageContainer.getChildren().add(imageView);

                // Convert to Base64 and store
                imageBase64 = encodeFileToBase64(selectedFile);
            } catch (Exception e) {
                showAlert("Error", "Could not load image: " + e.getMessage());
            }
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
