package com.team04.midproject.client.user.model;

import com.team04.midproject.client.user.UserServiceClient;
import model.*;
import service.DataListener;
import service.UserService;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

import java.util.ArrayList;


// TODO Implement DataListener interface, connect to server that is implementing UserService interface
public class UserModel extends UnicastRemoteObject implements DataListener, Serializable {

    UserModel userModel;

    UserService userService;

    User user;

    public UserModel(UserService userService) throws RemoteException {
        super();
        this.userService = userService;
    }

    public UserModel() throws RemoteException, NotBoundException {

    }

    @Override
    public User getClient() throws RemoteException {
        return null;
    }

    @Override
    public void broadcastCall(User user) throws RemoteException {

    }

    public ArrayList<Rental> getRentalRecords() throws RemoteException {
        return userService.getAllRentals(this);
    }

    public ArrayList<Gear> getGearListings() throws RemoteException {
        return userService.getAllGearListings(this);
    }

    public void addRentalRecord(Rental rental){
        try {
            userService.addRental(userModel, rental);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public void changeRentalStatus(String status){
        try {
            userService.changeRentalStatus(userModel, status);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void rentalDataUpdated() throws RemoteException {

    }

    @Override
    public void gearListingDataUpdated() throws RemoteException {

    }


//testing
    public static void main(String[] args) {

        try {
            UserServiceClient userServiceClient = new UserServiceClient();
            UserService userService = userServiceClient.getUserService();

            UserModel userModel = new UserModel(userService);

            ArrayList<Rental> rentals = userModel.getRentalRecords();
            ArrayList<Gear> gearListings = userModel.getGearListings();

            for (Rental rental: rentals){
                System.out.println("- "+ rental.getGearName());
            }

            System.out.println();

            for (Gear gear : gearListings) {
                System.out.println("- " + gear);
            }

        } catch (RemoteException | NotBoundException e) {
            throw new RuntimeException(e);
        }

    }
}
