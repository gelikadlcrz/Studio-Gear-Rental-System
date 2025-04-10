package com.team04.midproject.client.admin.view;

import com.team04.midproject.client.admin.AdminServiceClient;
import com.team04.midproject.client.admin.controller.AdminViewController;
import com.team04.midproject.client.admin.model.AdminModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.AdminService;
import model.Admin;

import java.io.IOException;
import java.util.Objects;

public class AdminView extends Stage {

    private AdminViewController controller;
    public static AdminService adminService = null;
    public static AdminModel adminModel = null;

    public AdminView(AdminServiceClient adminServiceClient, Admin adminLoggedIn) {
        try {
            AdminService adminService = adminServiceClient.getAdminService();

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));

            controller = new AdminViewController();
            controller.setAdminService(adminService);
            fxmlLoader.setController(controller);

            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

            this.setTitle("Gear Rental System (Admin View)");
            this.setScene(scene);
            this.setMinWidth(900);
            this.setMinHeight(600);
            this.setResizable(false);
            this.centerOnScreen();

            controller.initData(adminLoggedIn);
            this.show();

        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }
    public AdminViewController getController() {
        return controller;
    }
}