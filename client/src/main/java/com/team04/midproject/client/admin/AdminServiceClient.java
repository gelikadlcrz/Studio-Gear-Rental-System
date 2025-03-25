package com.team04.midproject.client.admin;

import model.Admin;
import service.AdminService;
import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AdminServiceClient {

    public static AdminService adminService;

    public AdminServiceClient() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry("localhost", 1234);
        adminService = (AdminService) registry.lookup("adminservice");
    }

    public AdminService getAdminService() {
        return adminService;
    }
}
