package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.model.AdminModel;
import com.team04.midproject.client.user.view.UserView;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import model.Admin;
import model.Gear;
import service.AdminService;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// TODO Transfer admin landing page controller code here
public class AdminViewController {

    // FXML UI components
    @FXML private Button logoButton;
    @FXML private StackPane mainPane;
    @FXML private ImageView adminImage;
    @FXML private TextField searchBarTextField;
    @FXML private Button searchButton;
    @FXML private Button adminProfileButton;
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
    // ❓alisin na ba active status ng gear? wala sa gear-listings eh + could remove na yung SwitchButton class if yes

    private AdminService adminService;

    // TODO Convert to ObservableList
    ArrayList<Gear> gearListings;

    public final AdminModel adminModel = new AdminModel();
    private Admin adminLoggedIn = adminModel.getAdmin();

    public AdminViewController() throws RemoteException {}

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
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

        // TODO

/*        adminImage.setPreserveRatio(true);
        adminImage.setSmooth(true);
        adminImage.setCache(true);
        adminImage.setImage(adminLoggedIn.getAdminImage());*/

        logoButton.setOnAction(this::toUserView);
        adminProfileButton.setOnAction(this::displayAdminProfile);
        addButton.setOnAction(this::addGearListing);
        editButton.setOnAction(this::editGearListing);
        deleteButton.setOnAction(this::deleteGearListing);
        rentalRecordsButton.setOnAction(this::toRentalRecords);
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
     * Populates the gear table with the provided list of gears.
     *
     * @param gearListings the list of gears to display in the table
     */
    @SuppressWarnings("unused")
    private void populateGears(ArrayList<Gear> gearListings) {
        ObservableList<Gear> observableGearListings = FXCollections.observableList(gearListings);
        gearsTable.setItems(observableGearListings);

        if (observableGearListings == null || observableGearListings.isEmpty()) {
            return;
        }

        // Check Column (Checkbox)
        checkColumn.setCellValueFactory(param -> param.getValue().isSelectedProperty());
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

        // TODO Fix image column and active column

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

    // Display not tested yet, X&Y to be adjusted
    private void displayAdminProfile(ActionEvent event) {
        Label usernameLabel = new Label(adminLoggedIn.getUsername());
        Label emailLabel = new Label(adminLoggedIn.getEmail());
        usernameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        emailLabel.setStyle("-fx-font-size: 14px;");

        ImageView profileImageView = new ImageView(adminLoggedIn.getAdminImage());
        profileImageView.setFitHeight(50);
        profileImageView.setFitWidth(50);

        // Create buttons
        Button addNewAdminButton = createButtonWithImage("add_admin.png");
        Button editAdminProfileButton = createButtonWithImage("edit_admin_profile.png");
        Button logoutButton = createButtonWithImage("logout.png");

        // Layouts for the profile and buttons
        HBox buttonHBox = new HBox(10, addNewAdminButton, editAdminProfileButton, logoutButton);
        buttonHBox.setAlignment(Pos.CENTER_RIGHT);
        buttonHBox.setPadding(new Insets(10));

        VBox userInfoVBox = new VBox(5, emailLabel, usernameLabel);
        userInfoVBox.setAlignment(Pos.TOP_RIGHT);
        userInfoVBox.setPadding(new Insets(10));

        HBox profileHBox = new HBox(10, profileImageView, userInfoVBox);
        profileHBox.setAlignment(Pos.CENTER_LEFT);
        profileHBox.setPadding(new Insets(10));

        VBox adminProfileVBox = new VBox(10, profileHBox, buttonHBox);
        adminProfileVBox.setStyle("-fx-background-color: #c8c8c8; -fx-padding: 10; -fx-border-radius: 10;");
        adminProfileVBox.setPrefWidth(300);

        StackPane stackPane = new StackPane();
        stackPane.getChildren().add(adminProfileVBox);

        Scene adminProfileScene = new Scene(stackPane, 320, 250);
        Stage adminProfileStage = new Stage();
        adminProfileStage.setScene(adminProfileScene);

        adminProfileStage.show();

        Node sourceNode = (Node) event.getSource();
        Window parentWindow = sourceNode.getScene().getWindow();

        adminProfileStage.setX(parentWindow.getX() + parentWindow.getWidth() / 2 - adminProfileStage.getWidth() / 2);
        adminProfileStage.setY(parentWindow.getY() - adminProfileStage.getHeight() - 10);

        logoutButton.setOnAction(e -> {
            if (confirmLogout(adminLoggedIn)) {
                adminLoggedIn = null;
                toUserView(event);
                adminProfileStage.close();
            }
        });

        addNewAdminButton.setOnAction(e -> {
            // Action for adding a new admin
        });

        editAdminProfileButton.setOnAction(e -> {
            // Action for editing the profile
        });
    }

    private Button createButtonWithImage(String imagePath) {
        Image image = new Image(imagePath);
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(40);
        imageView.setFitWidth(40);
        Button button = new Button();
        button.setGraphic(imageView);
        return button;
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
            Parent addGear = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/AddEquipment.fxml")));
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void editGearListing(ActionEvent event) {

        // SELECTED GEAR FUNCTIONALITY HERE

        try {
            Parent editGear = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/EditEquipment.fxml")));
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Deletes the selected gears from the table and the server.
     *
     * @param event the action event triggered by the button click
     */
    @FXML void deleteGearListing(ActionEvent event) {
        ObservableList<Gear> itemsToDelete = FXCollections.observableArrayList();
        List<Gear> gearIds = new ArrayList<>();

        for (Gear gear : gearsTable.getItems()) {
            if (gear.isSelected()) {
                itemsToDelete.add(gear);
                gearIds.add(gear);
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
            adminService.deleteGearListings(new AdminModel(adminService), gearIds); // idk what listener to pass here
        } catch (IOException ioe) {
            showErrorDialog("IO Error", ioe.getMessage() + " Please try again later.");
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

    @FXML
    void toRentalRecords(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminManageRentals.fxml"));
            Parent rentals = loader.load();

            // Get the controller from the loader
            AdminRentalController rentalController = loader.getController();

            // Pass necessary data
            rentalController.initialize(adminService);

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
