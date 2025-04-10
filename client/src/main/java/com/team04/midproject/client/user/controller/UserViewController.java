package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.admin.controller.AdminLoginController;
import com.team04.midproject.client.admin.view.AdminView;
import com.team04.midproject.client.user.view.UserView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.User;
import service.AdminService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.rmi.NotBoundException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Base64;
import java.util.Objects;

public class UserViewController {

    @FXML
    private ScrollPane scrollPaneLanding = new ScrollPane();

    @FXML
    private VBox vBoxLanding;

    @FXML
    private TextField searchTextField;

    @FXML
    private ImageView canonBannerImage;

    @FXML
    private ImageView lightingBannerImage;

    @FXML
    private StackPane bannerStackPane;

    @FXML
    private VBox mainContainer;

    @FXML
    private TilePane landingTilePane;

    @FXML
    private ImageView logoImageView;

    @FXML
    public Button cartButton;

    @FXML
    private ImageView refreshButton;

    @FXML
    private VBox audioCategory;

    @FXML
    private VBox cameraCategory;

    @FXML
    private VBox lightingCategory;

    @FXML
    private VBox rigsCategory;

    @FXML
    private VBox backdropsCategory;

    @FXML
    private VBox monitorsCategory;

    @FXML
    private Button adminButton;

    public ImageView footerLogoImage;

    @FXML
    private ImageView userProfile;

    @FXML
    public void initialize() throws IOException {
        autoSwitch();
        setupDragGesture();
        homeButtonClick();
        ListingTileController listingTileController = new ListingTileController();
        listingTileController.setLandingTilePane(landingTilePane);
        listingTileController.loadListingData();
        categoryOnClick();
        adminButton.setOnAction(this::toAdminLogin);

        if (LoginController.isUserLoggedIn()) {
            User loggedInUser = LoginController.getAuthenticatedUser();
            String base64Image = loggedInUser.getProfileImg();

            if (base64Image != null && !base64Image.isEmpty()) {
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                InputStream imageStream = new ByteArrayInputStream(imageBytes);
                Image image = new Image(imageStream);
                userProfile.setImage(image);
            }
        }

    }

    private int currentIndex = 0;
    private Timeline timeline;
    private double startX;

    private void autoSwitch() {
        canonBannerImage.setVisible(false);
        timeline = new Timeline(new KeyFrame(Duration.seconds(4), event -> switchImage()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void switchImage() {
        if (currentIndex == 0) {
            lightingBannerImage.setVisible(false);
            canonBannerImage.setVisible(true);
            currentIndex = 1;
        } else {
            lightingBannerImage.setVisible(true);
            canonBannerImage.setVisible(false);
            currentIndex = 0;
        }
    }

    private void setupDragGesture() {
        bannerStackPane.setOnMousePressed(event -> startX = event.getSceneX());
        bannerStackPane.setOnMouseDragged(event -> {
            double deltaX = event.getSceneX() - startX;
            if (Math.abs(deltaX) > 120) {
                switchImage();
                startX = event.getSceneX();
            }
        });
    }

    public void homeButtonClick() {
        logoImageView.setOnMousePressed(event -> {
            try {
                Parent home = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/user/fxml/UserView.fxml")));
                mainContainer.getChildren().clear();
                mainContainer.getChildren().setAll(home);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
    public void refresh(){
        try {
            Parent home = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/user/fxml/UserView.fxml")));
            mainContainer.getChildren().clear();
            mainContainer.getChildren().setAll(home);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void categoryOnClick() throws IOException {
        audioCategory.setOnMousePressed(mouseEvent -> showCategoryResults("audio"));
        lightingCategory.setOnMousePressed(mouseEvent -> showCategoryResults("lighting"));
        cameraCategory.setOnMousePressed(mouseEvent -> showCategoryResults("camera"));
        rigsCategory.setOnMousePressed(mouseEvent -> showCategoryResults("rigs"));
        backdropsCategory.setOnMousePressed(mouseEvent -> showCategoryResults("backdrops"));
        monitorsCategory.setOnMousePressed(mouseEvent -> showCategoryResults("monitors"));

        canonBannerImage.setOnMousePressed(mouseEvent -> showCategoryResults("Canon"));
        lightingBannerImage.setOnMousePressed(mouseEvent -> showCategoryResults("Aputure"));
    }

    private void showCategoryResults(String category) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SearchPage.fxml"));
            Parent searchView = loader.load();
            vBoxLanding.getChildren().setAll(searchView);
            SearchController searchController = loader.getController();
            searchController.categoryResults(category);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    public void showSearchResult() throws IOException {
        String searchQuery = searchTextField.getText().trim();
        if (searchQuery.isEmpty()) return;

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SearchPage.fxml"));
        Parent searchView = loader.load();
        vBoxLanding.getChildren().setAll(searchView);

        SearchController searchController = loader.getController();
        searchController.updateSearchResults(searchQuery);
    }

    public void showRentals() throws IOException {
        if (LoginController.isUserLoggedIn()) {
            Parent manageRentalsView = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/user/fxml/ManageRentals.fxml")));
            vBoxLanding.getChildren().setAll(manageRentalsView);

            ManageRentalsController manageRentalsController = new ManageRentalsController();
            manageRentalsController.displayPending();
            disableScrollBars();

        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SignUpView.fxml"));
            Parent signUpView = loader.load();

            SignUpController signUpController = loader.getController();
            signUpController.setTarget("rentals");
            signUpController.setUserController(this);
            Stage signUpStage = new Stage();
            signUpStage.setScene(new Scene(signUpView));
            signUpStage.setTitle("Sign Up");
            signUpStage.show();
        }
    }

    public void showEditUserProfile() throws IOException {
        if (LoginController.isUserLoggedIn()) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/UserProfileView.fxml"));
            Parent editUserProfile = loader.load();
            UserProfileController userProfileController = loader.getController();
            userProfileController.setUserViewController(this);
            Stage userProfileStage = new Stage();
            userProfileStage.setScene(new Scene(editUserProfile));
            userProfileStage.setTitle("User Profile");
            userProfileStage.show();
        } else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/user/fxml/SignUpView.fxml"));
            Parent signUpView = loader.load();

            SignUpController signUpController = loader.getController();
            signUpController.setTarget("editProfile");
            signUpController.setUserController(this);

            Stage signUpStage = new Stage();
            signUpStage.setScene(new Scene(signUpView));
            signUpStage.setTitle("Sign Up");
            signUpStage.show();
        }
    }

    private void disableScrollBars() {
        scrollPaneLanding.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPaneLanding.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }

    private void toAdminLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminLoginView.fxml")));
            Parent loginView = loader.load();
            AdminLoginController controller = loader.getController();

            Registry registry = LocateRegistry.getRegistry(UserView.getServerAddress(), 1234);
            AdminService adminService = (AdminService) registry.lookup("adminservice");
            controller.setAdminService(adminService);

            Scene scene = new Scene(loginView);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Admin Login");
            stage.show();

            Stage loginStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            loginStage.close();
        } catch (IOException | NotBoundException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Admin Login Screen. Please try again later.");
            alert.showAndWait();
        }
    }

    public void handleCategoryClick(javafx.scene.input.MouseEvent mouseEvent) {
        // Get clicked category from the event source
        String category = ((VBox) mouseEvent.getSource()).getId();

        // Display the category results
        showCategoryResults(category);
    }
}