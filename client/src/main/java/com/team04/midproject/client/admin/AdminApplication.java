package com.team04.midproject.client.admin;

import com.team04.midproject.client.admin.view.AdminView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public class AdminApplication extends Application {

    private static boolean isApplicationLaunched = false;

    public void run() throws NotBoundException, RemoteException {
        AdminServiceClient adminServiceClient = new AdminServiceClient();

        if (isApplicationLaunched) { // Launching from AdminLoginController
            Platform.runLater(() -> {
                AdminView adminView = new AdminView(adminServiceClient);
                adminView.show();
            });
        } else {
            isApplicationLaunched = true;

            if (Platform.isFxApplicationThread()) {
                AdminView adminView = new AdminView(adminServiceClient);
                adminView.show();
            } else {
                launch();
            }
        }
    }

    public static void main(String[] args) {
        AdminApplication adminApplication = new AdminApplication();

        try {
            adminApplication.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void start(Stage stage) throws NotBoundException, RemoteException {
        AdminView adminView = new AdminView(new AdminServiceClient());
        adminView.show();
    }
}
