package com.team04.midproject.client.user.model;

import model.Gear;
import model.Rental;

import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

public class UserModel {

    Registry registry = LocateRegistry.getRegistry("localhost", 12345);
    UserService userService = (UserService) registry.lookup("userservice");

    ArrayList<Gear> gearListings = new ArrayList<>();
    ArrayList<Rental> rentalRecords = new ArrayList<>();

    public UserModel() throws RemoteException, NotBoundException {

    }

    public void getGearListings() throws RemoteException {
        ArrayList<Gear> gears = userService.fetchGearListings();

        gearListings.addAll(gears); // Collection.addAll() instead of for-each loop
    }

    public void getRentals() throws RemoteException {
        ArrayList<Rental> rentals = userService.fetchRentals();

        rentalRecords.addAll(rentals);
    }
}
