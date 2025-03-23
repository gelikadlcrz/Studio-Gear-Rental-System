package com.team04.midproject.client.user;

import com.team04.midproject.client.user.controller.ServerConfigController;
import javafx.application.Application;

public class UserApplication {

    public void run() {
        new Thread(() -> Application.launch(ServerConfigController.class)).start();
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
