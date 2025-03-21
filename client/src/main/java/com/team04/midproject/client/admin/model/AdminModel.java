package com.team04.midproject.client.admin.model;

import model.Admin;
import model.Gear;
import model.Rental;
import service.AdminService;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public class AdminModel {

    Registry registry = LocateRegistry.getRegistry("localhost", 12345);
    AdminService adminService = (AdminService) registry.lookup("adminservice");

    ArrayList<Gear> gearListings = new ArrayList<>();
    ArrayList<Rental> rentalRecords = new ArrayList<>();

    public AdminModel() throws RemoteException, NotBoundException {}

    public void getGearListings() throws RemoteException {
        ArrayList<Gear> gears = adminService.fetchGearListings();

        gearListings.addAll(gears); // Collection.addAll() instead of for-each loop
    }

    public void getRentals() throws RemoteException {
        ArrayList<Rental> rentals = adminService.fetchRentals();

        rentalRecords.addAll(rentals);
    }

    public void addGearListing(Gear gearToAdd) throws RemoteException, NotBoundException {
        adminService.addGearListing(gearToAdd);
    }

    public void editGearListing(String gearID) throws RemoteException, NotBoundException {
        adminService.editGearListing(gearID);
    }

    public void deleteGearListings(List<String> gearListingIDs) throws IOException {
        adminService.deleteGearListings(gearListingIDs);
    }

    public ArrayList<Gear> fetchGearListings() throws RemoteException {
        return adminService.fetchGearListings();
    }

    public void markAsActive(Gear selectedGear) throws IOException {
        adminService.markAsActive(selectedGear);
    }

    public Admin login(String username, String password) throws RemoteException {
        return adminService.login(username, password);
    }
}
