package com.team04.midproject.client.admin.view;

import com.team04.midproject.client.admin.AdminServiceClient;
import com.team04.midproject.client.admin.controller.AdminViewController;
import com.team04.midproject.client.admin.model.AdminModel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Gear;
import service.AdminService;

import java.io.IOException;
import java.util.Objects;

public class AdminView extends Stage {

    public AdminView(AdminServiceClient adminServiceClient) {
        try {
            AdminService adminService = adminServiceClient.getAdminService();

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/team04/midproject/client/admin/fxml/AdminView.fxml"));

            AdminViewController controller = new AdminViewController();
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
            this.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
