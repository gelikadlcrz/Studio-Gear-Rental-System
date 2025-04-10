package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.model.AdminModel;
import com.team04.midproject.client.user.view.UserView;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Admin;
import model.Gear;
import service.AdminService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

public class AdminViewController {

    // FXML UI components
    @FXML private Button logoButton;
    @FXML private Label adminUsername;
    @FXML private Label adminEmail;
    @FXML private ImageView adminImage;
    @FXML private Button addNewAdminButton;
    @FXML private Button editAdminProfileButton;
    @FXML private Button logoutButton;
    @FXML private TextField searchBarTextField;
    @FXML private Button searchButton;
    @FXML private Button rentalRecordsButton;
    @FXML private TableView<Gear> gearsTable;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button viewDashboardButton;
    @FXML private RadioMenuItem isAvailable;
    @FXML private RadioMenuItem isRented;
    @FXML private CheckMenuItem isActive;
    @FXML private RadioMenuItem audio;
    @FXML private RadioMenuItem backdrops;
    @FXML private RadioMenuItem camera;
    @FXML private RadioMenuItem lighting;
    @FXML private RadioMenuItem monitors;
    @FXML private RadioMenuItem rigs;
    @FXML private TableColumn<Gear, ImageView> imageColumn;
    @FXML private TableColumn<Gear, String> nameColumn;
    @FXML private TableColumn<Gear, String> categoryColumn;
    @FXML private TableColumn<Gear, Double> rentalRateColumn;
    @FXML private TableColumn<Gear, String> statusColumn;
    @FXML private TableColumn<Gear, SwitchButton> activeColumn;

    public static AdminService adminService;
    public static AdminModel adminModel;

    private Admin adminLoggedIn;
    ArrayList<Gear> gearListings;
    private Admin currentAdmin;

    public AdminViewController() throws RemoteException {}

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }

    public void initData(Admin admin) {
        this.adminLoggedIn = admin;

        if (adminLoggedIn != null) {
            adminUsername.setText(adminLoggedIn.getUsername());
            adminEmail.setText(adminLoggedIn.getEmail());

            adminImage.setPreserveRatio(true);
            adminImage.setSmooth(true);
            adminImage.setCache(true);
            if (adminLoggedIn.getBase64ImageString() != null && !adminLoggedIn.getBase64ImageString().isEmpty()) {
                try {
                    byte[] imageData = Base64.getDecoder().decode(adminLoggedIn.getBase64ImageString());
                    Image profileImage = new Image(new ByteArrayInputStream(imageData));
                    adminImage.setImage(profileImage);
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid Base64 image data: " + e.getMessage());
                    loadDefaultImage();
                }
            }
            // Fallback to transient image if base64 not available
            else if (adminLoggedIn.getAdminImage() != null) {
                adminImage.setImage(adminLoggedIn.getAdminImage());
            }
            // Load default image if no image is set
            else {
                loadDefaultImage();
            }
        }

        initialize();
    }
    private void loadDefaultImage() {
        try {
            Image defaultProfile = new Image(Objects.requireNonNull(
                    getClass().getResource("/com/team04/midproject/client/admin/images/default_profile.png")).toExternalForm());
            adminImage.setImage(defaultProfile);
        } catch (Exception e) {
            System.err.println("Error loading default profile image: " + e.getMessage());
        }
    }
    @FXML
    public void initialize() {
        gearsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        try {

            if (adminService != null) {
                AdminModel adminModel = new AdminModel(adminService);
                gearListings = adminService.fetchGearListings(adminModel);
                System.out.println(gearListings);

                populateGears(gearListings);
            } else {
                System.err.println("Admin service error");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        logoButton.setOnAction(this::toUserView);
        addNewAdminButton.setOnAction(this::addNewAdmin);
        editAdminProfileButton.setOnAction(this::editAdminProfile);
        logoutButton.setOnAction(this::logoutAdmin);
        addButton.setOnAction(this::addGearListing);
        editButton.setOnAction(this::editGearListing);
        viewDashboardButton.setOnAction(this::toAdminDashboard);
        deleteButton.setOnAction(this::deleteGearListing);
        rentalRecordsButton.setOnAction(this::toRentalRecords);
        searchButton.setOnAction(event -> filterGears());
        searchBarTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                filterGears();
            }
        });

        audio.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(audio));
        backdrops.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(backdrops));
        camera.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(camera));
        lighting.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(lighting));
        monitors.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(monitors));
        rigs.selectedProperty().addListener((observable, oldValue, newValue) -> handleCategorySelection(rigs));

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
     * Populates the gear table with the provided list of gears.
     *
     * @param gearListings the list of gears to display in the table
     */
    @SuppressWarnings("unused")
    private void populateGears(ArrayList<Gear> gearListings) {
        ObservableList<Gear> observableGearListings = FXCollections.observableList(gearListings);
        gearsTable.setItems(observableGearListings);

        if (observableGearListings.isEmpty()) {
            return;
        }

        // TODO Fix image column

        // Image Column (Gear Image)
        imageColumn.setCellValueFactory(param -> new SimpleObjectProperty<>(new ImageView(param.getValue().getDecodedImageString())));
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
            switchButton.setInitialState(gear.getActive());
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


    private void toUserView(ActionEvent event) {
        try {
            UserView userApp = new UserView();
            userApp.start(new Stage());

            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void toAdminDashboard(ActionEvent event){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminDashboardView.fxml"));
            Parent dashboard = loader.load();
            AdminDashboardViewController dashboardViewController = loader.getController();
            dashboardViewController.setLoggedInAdmin(adminLoggedIn);
            dashboardViewController.setAdminService(adminService);
            Scene scene = new Scene(dashboard);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Admin Dashboard");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Dashboard. Please try again later.");
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    private void handleCategorySelection(RadioMenuItem selectedItem) {
        if (selectedItem.isSelected()) {
            audio.setSelected(selectedItem != audio);
            backdrops.setSelected(selectedItem != backdrops);
            camera.setSelected(selectedItem != camera);
            lighting.setSelected(selectedItem != lighting);
            monitors.setSelected(selectedItem != monitors);
            rigs.setSelected(selectedItem != rigs);
        }
        filterGears();
    }



    @FXML
    private void addNewAdmin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/team04/midproject/client/admin/fxml/AddAdmin.fxml"));  // Make sure path matches your FXML

            Parent root = loader.load();

            // Get the controller instance
            AddAdminController controller = loader.getController();

            // Inject dependencies through setter methods
            controller.setLoggedInAdmin(adminLoggedIn);
            controller.setAdminService(adminService);

            // Debug output
            System.out.println("Opening Add Admin window with:");
            System.out.println("AdminService: " + this.adminService);
            System.out.println("CurrentAdmin: " + this.adminLoggedIn);

            Stage stage = new Stage();
            stage.setTitle("Add New Admin");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to open Add Admin window: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void editAdminProfile(ActionEvent event) {
        try {
            // Load the FXML for the Edit Admin view
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/team04/midproject/client/admin/fxml/EditAdmin.fxml"));

            Parent root = loader.load();

            // Get the controller instance for the EditAdminController
            EditAdminController controller = loader.getController();

            // Pass the logged-in admin to the controller
            controller.setLoggedInAdmin(adminLoggedIn);  // Pass the currently logged-in admin
            controller.setAdminService(adminService);    // Pass the AdminService instance

            // Debug output for tracking
            System.out.println("Opening Edit Admin window with:");
            System.out.println("AdminService: " + this.adminService);
            System.out.println("CurrentAdmin: " + this.adminLoggedIn);

            // Create a new stage for the Edit Admin view
            Stage stage = new Stage();
            stage.setTitle("Edit Admin Profile");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to open Edit Admin window: " + e.getMessage());
        }
    }


    private void logoutAdmin(ActionEvent event) {
        if (confirmLogout(adminLoggedIn)) {
            adminLoggedIn = null;

            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();

            toUserView(event);
        }
    }

    private boolean confirmLogout(Admin adminLoggedIn) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText( adminLoggedIn.getUsername() +", are you sure you want to logout?");
        alert.setContentText("If yes, wou will be redirected back to the homepage.");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void addGearListing(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AddEquipment.fxml"));
            Parent rentals = loader.load();
            AddGearListingController addController = loader.getController();
            addController.setLoggedInAdmin(adminLoggedIn);
            addController.setAdminService(adminService);

            // Set up the scene
            Scene scene = new Scene(rentals);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Add Equipment");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Add Equipment Screen. Please try again later.");
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    private void editGearListing(ActionEvent event) {
        Gear selectedGear = gearsTable.getSelectionModel().getSelectedItem();

        if (selectedGear == null) {
            showErrorDialog("Empty Selection", "No item selected for editing.\n[Select a row]");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/EditEquipment.fxml"));
            Parent editGear = loader.load();
            EditGearListingController editController = loader.getController();
            editController.setLoggedInAdmin(adminLoggedIn);
            editController.setAdminService(adminService);
            editController.setGearToEdit(selectedGear); // Pass the selected gear

            // Open the new edit window
            Scene scene = new Scene(editGear);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Edit Equipment");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the admin window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load EditEquipment.fxml", e);
        }
    }



    /**
     * Deletes the selected gears from the table and the server.
     *
     * @param event the action event triggered by the button click
     */
    @FXML
    void deleteGearListing(ActionEvent event) {
        Gear selectedGear = gearsTable.getSelectionModel().getSelectedItem();

        if (selectedGear == null) {
            showErrorDialog("Empty Selection", "No item selected for deletion.\n[Select a row]");
            return;
        }

        boolean confirm = confirmDeletion();

        if (!confirm) {
            return;
        }

        try {
            adminService.deleteGearListings(new AdminModel(adminService), selectedGear);
            gearsTable.getItems().remove(selectedGear);
        } catch (IOException ioe) {
            showErrorDialog("IO Error", ioe.getMessage() + " Please try again later.");
            ioe.printStackTrace();
        }
    }

    /**
     * Displays a confirmation dialog for gear deletion.
     *
     * @return true if the deletion is confirmed, false otherwise
     */
    private boolean confirmDeletion() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete this gear?");
        alert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    @FXML
    void toRentalRecords(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminManageRentals.fxml"));
            Parent rentals = loader.load();
            AdminRentalController rentalController = loader.getController();
            rentalController.setLoggedInAdmin(adminLoggedIn);
            rentalController.setAdminService(adminService);

            // Set up the scene
            Scene scene = new Scene(rentals);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Admin Manage Rentals");
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Close the current window
            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Manage Rentals Screen. Please try again later.");
            alert.showAndWait();
            e.printStackTrace();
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

        for (Gear gear : gearListings) {
            boolean matches = !availableSelected || gear.isAvailable();

            // Filter by Availability (either available or rented)
            if (rentedSelected && gear.isAvailable()) {
                matches = false;
            }

            // Filter by Active Status
            if (activeSelected && !gear.getActive()) {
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
