package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.user.view.UserView;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Admin;
import model.Gear;
import model.Rental;
import service.AdminService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class AdminDashboardViewController {
    // FXML
    @FXML private Label pendingOrderNum;
    @FXML private Label activeOrderNum;
    @FXML private Label compOrderNum;
    @FXML private Label cancelledOrderNum;
    @FXML private Label totalItemNum;
    @FXML private Label inStockNum;
    @FXML private Label noStockNum;
    private AdminService adminService;
    private Admin adminLoggedIn;
    private ArrayList<Rental> rentals;

    @FXML
    public void initialize() {
    }

    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
        if (adminService != null) {
            loadData();
            updateDashboard();
        }
    }

    public void setLoggedInAdmin(Admin admin) {
        this.adminLoggedIn = admin;
    }

//    public void initData(AdminService adminService, Admin admin) {
//        this.adminService = adminService;
//        this.adminLoggedIn = admin;
//        loadData();
//        updateDashboard();
//    }


    private void loadData() {
        try {
            if (adminService != null) {
                rentals = adminService.fetchRentals();
                System.out.println("Rentals loaded");
            } else {
                System.err.println("Admin service is null");
                rentals = new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Error loading rentals: " + e.getMessage());
            e.printStackTrace();
            rentals = new ArrayList<>();
        }
    }

    private void updateDashboard() {
        try {
            if (rentals == null) rentals = new ArrayList<>();
            long pending = rentals.stream().filter(r -> r.getStatus().equalsIgnoreCase("Pending")).count();
            long active = rentals.stream().filter(r -> r.getStatus().equalsIgnoreCase("Active")).count();
            long completed = rentals.stream().filter(r -> r.getStatus().equalsIgnoreCase("Completed")).count();
            long cancelled = rentals.stream().filter(r -> r.getStatus().equalsIgnoreCase("cancelled")).count();

            Platform.runLater(() -> {
                pendingOrderNum.setText(String.valueOf(pending));
                activeOrderNum.setText(String.valueOf(active));
                compOrderNum.setText(String.valueOf(completed));
                cancelledOrderNum.setText(String.valueOf(cancelled));
            });

            ArrayList<Gear> gears = new ArrayList<>();
            if (adminService != null) {// admin service  null check
                gears = adminService.fetchGearListings(null);
                if (gears == null) gears = new ArrayList<>();
            }
            final ArrayList<Gear> finalGears = gears;

            Platform.runLater(() -> {
                long total = finalGears.size();
                long inStock = finalGears.stream().filter(Gear::isAvailable).count();
                long outOfStock = total - inStock;

                totalItemNum.setText(String.valueOf(total));
                inStockNum.setText(String.valueOf(inStock));
                noStockNum.setText(String.valueOf(outOfStock));
            });

        } catch (Exception e) {
            System.err.println("Dashboard data error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void toUserView(ActionEvent event) {
        try {
            UserView userApp = new UserView();
            userApp.start(new Stage());

            Stage adminStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            adminStage.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void backToAdminPage(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
            Parent adminView = fxmlLoader.load();
            AdminViewController controller = fxmlLoader.getController();
            controller.initData(adminLoggedIn);
            controller.setAdminService(adminService);
            Scene scene = new Scene(adminView, 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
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
}