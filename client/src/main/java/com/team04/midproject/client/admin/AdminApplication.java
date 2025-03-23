package com.team04.midproject.client.admin;

import com.team04.midproject.client.admin.view.AdminView;
import com.team04.midproject.client.user.UserApplication;
import com.team04.midproject.client.user.UserServiceClient;
import com.team04.midproject.client.user.view.UserView;
import javafx.application.Application;
import service.AdminService;
import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public class AdminApplication {

    public void run() throws NotBoundException, RemoteException {
        AdminServiceClient adminServiceClient = new AdminServiceClient();
        AdminService adminService = adminServiceClient.getAdminService();

        AdminView.setAdminService(adminService);

        new Thread(() -> Application.launch(AdminView.class)).start();
    }

    public static void main(String[] args) {
        AdminApplication adminApplication;

        try {
            adminApplication = new AdminApplication();
            adminApplication.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
