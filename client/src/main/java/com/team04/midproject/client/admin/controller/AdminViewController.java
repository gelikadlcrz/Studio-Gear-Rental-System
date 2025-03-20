package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import model.Gear;
import service.AdminService;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller class for managing the admin interface of the application.
 * Handles user interactions and manages the display of gear data.
 */
public class AdminController {

    // FXML UI components
    @FXML private Button logoButton;
    @FXML private StackPane mainPane;
    @FXML private ImageView adminImage;
    @FXML private TextField searchBarTextField;
    @FXML private Button searchButton;
    @FXML private Button rentalRecordsButton;
    @FXML private TableView<Gear> gearsTable;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private RadioMenuItem isAvailable;
    @FXML private RadioMenuItem isRented;
    @FXML private CheckMenuItem isActive;
    @FXML private RadioMenuItem audio;
    @FXML private RadioMenuItem backdrops;
    @FXML private RadioMenuItem camera;
    @FXML private RadioMenuItem lighting;
    @FXML private RadioMenuItem monitors;
    @FXML private RadioMenuItem rigs;
    @FXML private TableColumn<Gear, Boolean> checkColumn;
    @FXML private TableColumn<Gear, ImageView> imageColumn;
    @FXML private TableColumn<Gear, String> nameColumn;
    @FXML private TableColumn<Gear, String> categoryColumn;
    @FXML private TableColumn<Gear, Double> rentalRateColumn;
    @FXML private TableColumn<Gear, String> statusColumn;
    @FXML private TableColumn<Gear, SwitchButton> activeColumn;

    private ObservableList<Gear> gearList;
    public final AdminService adminService = new AdminService();

    /**
     * Initializes the controller and populates the gear table with data.
     * Sets up event handlers for UI components.
     */
    @SuppressWarnings("unused")
    @FXML public void initialize() {
        try {
            gearsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
            gearList = adminService.fetchGearData();
            populateGears(gearList);
        } catch (IOException | ClassNotFoundException e) {
            showErrorDialog("Error", "Failed to fetch gear data from server.");
        }
        //📌TODO: Remove comment tag when connecting UserView.fxml
        // logoButton.setOnAction(this::toUserView);
        rentalRecordsButton.setOnAction(this::toRentalRecords);
        addButton.setOnAction(this::addGear);
        deleteButton.setOnAction(this::deleteGear);
        editButton.setOnAction(this::editGear);
        searchButton.setOnAction(event -> filterGears());
        searchBarTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                filterGears();
            }
        });
        audio.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                backdrops.setSelected(false);
                camera.setSelected(false);
                lighting.setSelected(false);
                monitors.setSelected(false);
                rigs.setSelected(false);
            }
            filterGears();
        });

        backdrops.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                audio.setSelected(false);
                camera.setSelected(false);
                lighting.setSelected(false);
                monitors.setSelected(false);
                rigs.setSelected(false);
            }
            filterGears();
        });

        camera.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                audio.setSelected(false);
                backdrops.setSelected(false);
                lighting.setSelected(false);
                monitors.setSelected(false);
                rigs.setSelected(false);
            }
            filterGears();
        });

        lighting.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                audio.setSelected(false);
                backdrops.setSelected(false);
                camera.setSelected(false);
                monitors.setSelected(false);
                rigs.setSelected(false);
            }
            filterGears();
        });

        monitors.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                audio.setSelected(false);
                backdrops.setSelected(false);
                camera.setSelected(false);
                lighting.setSelected(false);
                rigs.setSelected(false);
            }
            filterGears();
        });

        rigs.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                audio.setSelected(false);
                backdrops.setSelected(false);
                camera.setSelected(false);
                lighting.setSelected(false);
                monitors.setSelected(false);
            }
            filterGears();
        });

        isAvailable.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                isRented.setSelected(false);
            }
            filterGears();
        });

        isRented.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                isAvailable.setSelected(false);
            }
            filterGears();
        });

        isActive.selectedProperty().addListener((observable, oldValue, newValue) -> filterGears());
    }

    /**
     * Navigates to the user view when the logo button is clicked.
     *
     * @param event the action event triggered by the button click
     */
    //📌TODO: Remove comment tag when connecting UserView.fxml
    /*private void toUserView(ActionEvent event) {
        try{
            UserView userApp = new UserView();
            userApp.start(new Stage());

            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }*/

    /**
     * Populates the gear table with the provided list of gears.
     *
     * @param gearList the list of gears to display in the table
     */
    @SuppressWarnings("unused")
    private void populateGears(ObservableList<Gear> gearList) {
        gearsTable.setItems(gearList);
        if (gearList == null || gearList.isEmpty()) {
            return;
        }

        // Check Column (Checkbox)
        checkColumn.setCellValueFactory(param -> param.getValue().selectedProperty());
        checkColumn.setCellFactory(param -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(item);
                    checkBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
                        Gear gear = getTableView().getItems().get(getIndex());
                        gear.setSelected(newValue);
                    });
                    setGraphic(checkBox);
                    setAlignment(Pos.CENTER); // Align checkbox to center of cell
                }
            }
        });

        // Image Column (Gear Image)
        imageColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(new ImageView(param.getValue().getBase64Image())));
        imageColumn.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(ImageView item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    // Set the size of the ImageView
                    item.setFitWidth(50);
                    item.setFitHeight(50);
                    item.setPreserveRatio(true);
                    item.setSmooth(true);
                    item.setCache(true);
                    // Center the image within the cell
                    StackPane stackPane = new StackPane(item);
                    setGraphic(stackPane);
                }
            }
        });

        activeColumn.setCellValueFactory(param -> {
            Gear gear = param.getValue();
            SwitchButton switchButton = new SwitchButton(gear, adminService, this::filterGears);
            switchButton.setInitialState(gear.isActive());
            return new SimpleObjectProperty<>(switchButton);
        });

        activeColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(SwitchButton switchButton, boolean empty) {
                super.updateItem(switchButton, empty);
                if (empty || switchButton == null) {
                    setGraphic(null);
                } else {
                    setGraphic(switchButton);
                }
            }
        });

        // Name Column
        nameColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue().getGearName()));

        // Category Column
        categoryColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue().getType()));

        // Rental Rate Column
        rentalRateColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue().getRentalRate()));

        // Status Column
        statusColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue().isAvailable() ? "AVAILABLE" : "RENTED"));
    }

    /**
     * Navigates to the rental records view when the rental records button is clicked.
     *
     * @param event the action event triggered by the button click
     */
    @FXML void toRentalRecords(ActionEvent event) {
        try {
            Parent rentals = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/admin/fxml/AdminManageRentals.fxml")));
            Scene scene = new Scene(rentals);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Admin Manage Rentals");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current login window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException ioe) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Manage Rentals Screen. Please try again later.");
            alert.showAndWait();
        }
    }

    /**
     * Opens a dialog to add new gear when the add button is clicked.
     *
     * @param event the action event triggered by the button click
     */
    @FXML void addGear(ActionEvent event) {
        try {
            Parent addGear = FXMLLoader.load(getClass().getResource("/admin/fxml/AddEquipment.fxml"));
            Scene scene = new Scene(addGear);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Add Equipment");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current login window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException ioe) {
            ioe.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Add Equipment Screen. Please try again later.");
            alert.showAndWait();
            ioe.printStackTrace();
        }
    }

    /**
     * Opens a dialog to edit the selected gear when the edit button is clicked.
     *
     * @param event the action event triggered by the button click
     */
    @FXML public void editGear(ActionEvent event) {
        // Print the selected item for debugging
        Gear selectedGear = gearsTable.getSelectionModel().getSelectedItem();
        System.out.println("Selected Gear: " + selectedGear); // Debugging line

        if (selectedGear != null) {
            try {
                FXMLLoader edit = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/admin/fxml/EditEquipment.fxml")));
                Parent editGear = edit.load();

                EditEquipmentController editController = edit.getController();
                editController.setGearDetails(selectedGear);
                Scene scene = new Scene(editGear);
                Stage stage = new Stage();
                stage.setScene(scene);
                stage.setTitle("Edit Equipment");
                stage.setResizable(false);
                stage.centerOnScreen();
                stage.show();

                // Close the current login window
                Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                adminStage.close();
            } catch (IOException ioe) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Cannot display Add Equipment Screen. Please try again later.");
                alert.showAndWait();
                ioe.printStackTrace();
            }
            try {
                FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/admin/fxml/EditEquipment.fxml")));
                Parent overlay = loader.load();

                EditEquipmentController editController = loader.getController();
                editController.setGearDetails(selectedGear);

                mainPane.getChildren().setAll(overlay);
            } catch (IOException ioe) {
                showErrorDialog("Error Loading Overlay", "Could not load the overlay. Please try again later.");
            }
        } else {
            showErrorDialog("No Selection", "Please select a gear to edit.");
        }
    }

    /**
     * Filters the displayed gears based on the selected criteria and search text.
     */
    @FXML public void filterGears() {
        ObservableList<Gear> filteredList = FXCollections.observableArrayList();

        boolean availableSelected = isAvailable.isSelected();
        boolean rentedSelected = isRented.isSelected();
        boolean activeSelected = isActive.isSelected();
        String searchText = searchBarTextField.getText().toLowerCase().trim(); // Get the search text

        String selectedCategory = null;
        if (audio.isSelected()) {
            selectedCategory = "Audio";
        } else if (backdrops.isSelected()) {
            selectedCategory = "Backdrops";
        } else if (camera.isSelected()) {
            selectedCategory = "Camera";
        } else if (lighting.isSelected()) {
            selectedCategory = "Lighting";
        } else if (monitors.isSelected()) {
            selectedCategory = "Monitors";
        } else if (rigs.isSelected()) {
            selectedCategory = "Rigs";
        }

        for (Gear gear : gearList) {
            boolean matches = !availableSelected || gear.isAvailable();

            // Filter by Availability (either available or rented)
            if (rentedSelected && gear.isAvailable()) {
                matches = false;
            }

            // Filter by Active Status
            if (activeSelected && !gear.isActive()) {
                matches = false;
            }

            // Filter by Category
            if (selectedCategory != null && !gear.getType().equalsIgnoreCase(selectedCategory)) {
                matches = false;
            }

            // Filter by search text (gear name must contain the search text)
            if (!searchText.isEmpty() && !gear.getGearName().toLowerCase().contains(searchText)) {
                matches = false;
            }

            // If all conditions are satisfied, add the gear to the filtered list
            if (matches) {
                filteredList.add(gear);
            }
        }

        gearsTable.setItems(filteredList);
    }

    /**
     * Deletes the selected gears from the table and the server.
     *
     * @param event the action event triggered by the button click
     */
    @FXML void deleteGear(ActionEvent event) {
        ObservableList<Gear> itemsToDelete = FXCollections.observableArrayList();
        List<String> gearIds = new ArrayList<>();

        for (Gear gear : gearsTable.getItems()) {
            if (gear.isSelected()) {
                itemsToDelete.add(gear);
                gearIds.add(gear.getGearID());
            }
        }

        if (itemsToDelete.isEmpty()) {
            showErrorDialog("Empty Selection", "No items selected for deletion.\n[Use checkbox/es]");
            return;
        }

        boolean confirm = confirmDeletion(itemsToDelete.size());
        if (!confirm) {
            return;
        }

        try {
            adminService.deleteGears(gearIds);
        } catch (IOException e) {
            showErrorDialog("Error", "Failed to delete gear(s) from server. Please try again later.");
            return;
        }

        gearsTable.getItems().removeAll(itemsToDelete);
    }

    /**
     * Displays a confirmation dialog for gear deletion.
     *
     * @param numberOfItems the number of items to be deleted
     * @return true if the deletion is confirmed, false otherwise
     */
    private boolean confirmDeletion(int numberOfItems) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        if (numberOfItems == 1) {
            alert.setHeaderText("Are you sure you want to delete this gear?");
        } else {
            alert.setHeaderText("Are you sure you want to delete " + numberOfItems + " gears?");
        }
        alert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Displays an error dialog with the specified title and message.
     *
     * @param title the title of the error dialog
     * @param message the message to display in the dialog
     */
    protected static void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

/**
 * Custom switch button control for toggling states.
 */
class SwitchButton extends StackPane {
    private final Rectangle coloredPart = new Rectangle(40, 20, Color.rgb(36, 36, 36));
    private final Button button = new Button();
    private final Circle circle = new Circle(10);
    private final Rectangle background = new Rectangle(40, 20, Color.rgb(102, 102, 120));

    String buttonStyleOff = "-fx-background-color: #e8e8e8; -fx-background-radius: 10;";
    String buttonStyleOn = "-fx-background-color: #e8e8e8; -fx-background-radius: 10;";

    private boolean state; // Current state of the switch
    private final Gear gear; // The associated Gear object
    private final AdminService adminService; // Reference to AdminService for updating the server
    private final Runnable onToggle; // Callback to be called after toggling

    /**
     * Initializes the visual components of the switch button.
     *
     * @param gear the Gear object associated with this switch
     * @param adminService the AdminService instance to update the gear status
     * @param onToggle the callback to be executed after toggling
     */
    public SwitchButton(Gear gear, AdminService adminService, Runnable onToggle) {
        this.gear = gear;
        this.adminService = adminService;
        this.onToggle = onToggle;
        init(); // Initialize the UI components
        setInitialState(gear.isActive());

        // Set the click event handler
        button.setOnMouseClicked(event -> toggleSwitch());
    }

    /**
     * Initializes the visual components of the switch button.
     */
    private void init() {
        background.setArcWidth(20);
        background.setArcHeight(20);

        getChildren().addAll(background, coloredPart, button);
        setMinSize(40, 20);
        setMaxSize(40, 20);
        coloredPart.setArcHeight(coloredPart.getHeight());
        coloredPart.setArcWidth(coloredPart.getHeight());
        coloredPart.setVisible(false); // Initially hidden

        // Set button properties
        button.setShape(circle);
        button.setStyle(buttonStyleOff);
        button.setMaxSize(15, 15);
        button.setMinSize(15, 15);
        button.setFocusTraversable(false);
        setAlignment(button, Pos.CENTER_LEFT);
    }

    /**
     * Sets the initial state of the switch button.
     *
     * @param initialState the initial state to set (true for on, false for off)
     */
    void setInitialState(boolean initialState) {
        state = initialState;
        if (state) {
            button.setStyle(buttonStyleOn);
            coloredPart.setVisible(true);
            setAlignment(button, Pos.CENTER_RIGHT); // Align to the right
        } else {
            button.setStyle(buttonStyleOff);
            coloredPart.setVisible(false);
            setAlignment(button, Pos.CENTER_LEFT); // Align to the left
        }
    }

    /**
     * Toggles the state of the switch button between on and off.
     */
    private void toggleSwitch() {
        state = !state; // Toggle the state
        setInitialState(state); // Update the visual state
        gear.setActive(state); // Set the new active status
        try {
            adminService.updateActiveStatus(gear); // Call the method to update the status on the server
        } catch (IOException ioe) {
            AdminController.showErrorDialog("IO Error", ioe.getMessage() + " Please try again later.");
        }

        if (onToggle != null) {
            onToggle.run(); // Execute the callback
        }
    }
}
