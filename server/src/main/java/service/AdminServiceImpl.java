package service;

import model.Admin;
import model.Gear;
import model.Rental;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {

    public AdminServiceImpl() throws RemoteException {

    }

    @Override
    public void addGearListing(Gear gearToAdd) throws RemoteException {

    }

    @Override
    public void editGearListing(String gearID) throws RemoteException {

    }

    /**
     *
     * @param gearListingIDs list of IDs of the gear objects to be deleted
     * @throws RemoteException
     */
    @Override
    public void deleteGearListings(List<String> gearListingIDs) throws RemoteException {

    }

    @Override
    public void markAsAvailable(Gear selectedGear) throws RemoteException {

    }

    @Override
    public void manageRentalStatus(Rental selectedRental) throws RemoteException {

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
    public Admin login(String email, String password) throws RemoteException {
        return null;
    }
}
