package com.team04.midproject.client.admin.model;

import model.Admin;
import model.Gear;
import model.Rental;
import model.User;
import service.AdminService;
import service.DataListener;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

// TODO Populate TableView (currently uncommented) with data using adminService (refer to data flow from user-side)
public class AdminModel extends UnicastRemoteObject implements DataListener, Serializable {

    AdminService adminService;
    Admin admin;

    public AdminModel(AdminService adminService) throws RemoteException {
        super();
        this.adminService = adminService;
    }

    public AdminModel() throws RemoteException {

    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Admin getAdmin() {
        return admin;
    }


    public Admin login(String email, String password) throws RemoteException {
        return adminService.login(email, password);
    }


    @Override
    public User getClient() throws RemoteException {
        return null;
    }

    @Override
    public void broadcastCall(User user) throws RemoteException {

    }

    @Override
    public void rentalDataUpdated() throws RemoteException {

    }

    @Override
    public void gearListingDataUpdated() throws RemoteException {

    }

    public static void main(String[] args){
        Registry reg = null;
        try {
            reg = LocateRegistry.getRegistry("localhost", 12345);
            AdminService adminService = (AdminService) reg.lookup("adminservice");

            AdminModel adminModel = new AdminModel();

            ArrayList<Rental> rentals = adminService.fetchRentals();
            ArrayList<Gear> gearListings = adminService.fetchGearListings(adminModel);

            for (Gear gear : gearListings) {
                System.out.println("- " + gear.getGearName());
            }

            System.out.println();

            for (Rental rental: rentals){
                System.out.println("- "+ rental.getGearName());
            }

        } catch (RemoteException | NotBoundException e) {
            throw new RuntimeException(e);
        }

    }
}
