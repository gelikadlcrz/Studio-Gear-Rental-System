package service;

import model.Gear;
import model.Rental;
import model.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

public class UserServiceImpl extends UnicastRemoteObject implements UserService {

    public UserServiceImpl() throws RemoteException {

    }

    @Override
    public ArrayList<Gear> fetchGearListings() throws RemoteException {
        return null;
    }

    @Override
    public ArrayList<Rental> fetchRentals() throws RemoteException {
        return null;
    }

    @Override
    public void addRentalRecord(Rental newRental) throws RemoteException {

    }

    @Override
    public void manageRental(int rentalID, String newStatus) throws RemoteException {

    }

    @Override
    public void userLogin(DataListener user) throws RemoteException {

    }

    /*@Override
    public User login(String username, String password) throws RemoteException {
        return null;
    }*/
}
