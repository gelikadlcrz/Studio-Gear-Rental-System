package com.team04.midproject.client.user.model;

import com.team04.midproject.client.user.controller.LoginController;
import com.team04.midproject.client.user.view.UserView;
import model.Gear;
import model.Rental;
import model.User;
import service.DataListener;
import service.UserService;

import java.io.Serializable;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

import java.util.ArrayList;


// TODO Implement DataListener interface, connect to server that is implementing UserService interface
public class UserModel extends UnicastRemoteObject implements DataListener, Serializable {
    UserModel userModel = UserView.userModel;

    UserService userService = UserView.userService;
    User user;

    public UserModel(UserModel userModel, UserService userService) throws RemoteException {
        super();
        this.userService = userService;
        this.userModel = userModel;

    }

    public UserModel() throws RemoteException{
    }


    @Override
    public User getUser() throws RemoteException {
        return null;
    }

    @Override
    public void broadcastCall(User user) throws RemoteException {

    }

    public ArrayList<Rental> getRentalRecords() throws RemoteException {
        return userService.getAllRentals(userModel);
    }

    public ArrayList<Gear> getGearListings() throws RemoteException {
        return userService.getAllGearListings(userModel);
    }

    public void addRentalRecord(Rental rental){
        try {
            userService.addRental(userModel, rental);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public void changeRentalStatus(Rental rental, String status){
        try {
            userService.changeRentalStatus(userModel, rental.getRentalId() , status);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }




//testing
    public static void main(String[] args){
        Registry reg = null;
        try {
            reg = LocateRegistry.getRegistry("LocalHost", 1234);
            UserService userService = (UserService) reg.lookup("userservice");

            UserModel userModel = new UserModel();
            ArrayList<Rental> rentals = userService.getAllRentals(userModel);

            for (Rental rental: rentals){
                System.out.println("- "+ rental.getGearName());
            }

        } catch (RemoteException e) {
            throw new RuntimeException(e);
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }

    }
}
