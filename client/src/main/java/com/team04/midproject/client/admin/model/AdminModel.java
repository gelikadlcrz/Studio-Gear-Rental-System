package com.team04.midproject.client.admin.model;

import model.Gear;
import model.Rental;
import service.AdminService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

public class AdminModel {

    Registry registry = LocateRegistry.getRegistry("localhost", 12345);
    AdminService adminService = (AdminService) registry.lookup("adminservice");

    ArrayList<Gear> gearListings = new ArrayList<>();
    ArrayList<Rental> rentalRecords = new ArrayList<>();

    public AdminModel() throws RemoteException, NotBoundException {
    }

    public void getGearListings() throws RemoteException {
        ArrayList<Gear> gears = adminService.fetchGearListings();

        gearListings.addAll(gears); // Collection.addAll() instead of for-each loop
    }

    public void getRentals() throws RemoteException {
        ArrayList<Rental> rentals = adminService.fetchRentals();

        rentalRecords.addAll(rentals);
    }

    private void addGearListing() {

    }
}
