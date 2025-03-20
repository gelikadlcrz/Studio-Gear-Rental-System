package service;

import model.Gear;
import model.Rental;
import model.User;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * Methods responsible for user client functionalities
 * e.g. - Creating a rental
 *      - Cancelling a rental transaction
 *      - User login
 */
public interface UserService extends Remote {
    // TODO Methods may use DataListener service for identifying clients and for uniquely identifying sessions

    /**
     * Retrieve gear listing data
     * @return ArrayList of gear listings
     * @throws RemoteException
     */
    ArrayList<Gear> fetchGearListings() throws RemoteException;

    /**
     * Retrieve rental data
     * @return ArrayList of rentals made by the user
     * @throws RemoteException
     */
    ArrayList<Rental> fetchRentals() throws RemoteException;

    void addRentalRecord(Rental newRental) throws RemoteException;

    void manageRental(int rentalID, String newStatus) throws RemoteException;

    // User login(String email, String password) throws RemoteException;

    void userLogin(DataListener user) throws RemoteException;
}
