package com.team04.midproject.client.user;

import com.team04.midproject.client.user.view.UserView;
import javafx.application.Application;
import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public class UserApplication {

    public void run() throws NotBoundException, RemoteException {
        UserServiceClient userServiceClient = new UserServiceClient();
        UserService userService = userServiceClient.getUserService();

        UserView.setUserService(userService);

        new Thread(() -> Application.launch(UserView.class)).start();
    }

    public static void main(String[] args) {
        UserApplication userApplication;

        try {
            userApplication = new UserApplication();
            userApplication.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
