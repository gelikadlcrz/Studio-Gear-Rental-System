package service;

import model.Admin;
import model.Gear;
import model.Rental;
import utility.JSONService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {
    JSONService service = new JSONService();

    public AdminServiceImpl() throws RemoteException {

    }

    @Override
    public ArrayList<Gear> fetchGearListings(DataListener listener) throws RemoteException {
        return service.getGearListingsFromFile();
    }

    @Override
    public ArrayList<Rental> fetchRentals(DataListener listener) throws RemoteException {
        return service.getRentalsFromFile();
    }

    @Override
    public void addGearListing(DataListener listener, Gear gearToAdd) throws RemoteException {

    }

    @Override
    public void editGearListing(DataListener listener, String gearID) throws RemoteException {

    }

    @Override
    public void deleteGearListings(DataListener listener, List<Gear> gearListingIDs) throws RemoteException {

    }

    @Override
    public void markAsAvailable(DataListener listener, Gear selectedGear) throws RemoteException {

    }

    @Override
    public void manageRentalStatus(DataListener listener, Rental selectedRental) throws RemoteException {

    }

    @Override
    public Admin login(String email, String password) throws RemoteException {
        return null;
    }

    @Override
    public void adminLogin(DataListener listener, String email, String password) throws RemoteException {

    }

    @Override
    public void broadcastToAllUsers() throws RemoteException {

    }
}
