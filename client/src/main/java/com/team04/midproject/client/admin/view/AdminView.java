package com.team04.midproject.client.admin.view;

import com.team04.midproject.client.admin.controller.AdminViewController;
import com.team04.midproject.client.admin.model.AdminModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Gear;
import service.AdminService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class AdminView extends Stage {

    private static AdminService adminService;

    public static void setAdminService(AdminService adminService) {
        AdminView.adminService = adminService;
    }

    public AdminView() {
        try {
            if (adminService != null) {
                System.out.println("Accessing admin service stub...");

                ArrayList<Gear> gearListings = adminService.fetchGearListings(new AdminModel(adminService));
                System.out.println("Gear listings received: ");
                System.out.println(gearListings);

                initializeUI(gearListings);
            } else {
                System.err.println("Admin service stub could not be accessed.");
            }
        } catch (IOException e) {
            System.err.println("Error loading view: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initializeUI(ArrayList<Gear> gearListings) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

        AdminViewController controller = fxmlLoader.getController();
        controller.setGearListings(gearListings);

        this.setTitle("Gear Rental System (Admin View)");
        this.setScene(scene);
        this.setMinWidth(900);
        this.setMinHeight(600);
        this.setResizable(false);
        this.centerOnScreen();
        this.show();
    }
}
