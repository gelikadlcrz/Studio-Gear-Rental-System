package com.team04.midproject.client.user;

import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class UserServiceClient {

    private UserService userService;

    public UserServiceClient() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry("localhost", 12345);
        userService = (UserService) registry.lookup("userservice");
    }

    public UserService getUserService() {
        return userService;
    }
}
