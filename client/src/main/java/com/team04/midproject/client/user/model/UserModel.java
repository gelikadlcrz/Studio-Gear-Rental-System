package com.team04.midproject.client.user.model;

import model.Gear;
import model.Rental;

import service.UserService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

// TODO Implement DataListener interface, connect to server that is implementing UserService interface
public class UserModel {

    Registry registry = LocateRegistry.getRegistry("localhost", 12345);
    UserService userService = (UserService) registry.lookup("userservice");

    ArrayList<Gear> gearListings = new ArrayList<>();

    public UserModel() throws RemoteException, NotBoundException {

    }

    public void getGearListings() throws RemoteException {
        ArrayList<Gear> gears = userService.fetchGearListings();

        for (Gear gear : gears) {
            gearListings.add(gear);
        }
    }
}
