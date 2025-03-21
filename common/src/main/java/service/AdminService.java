package service;

import model.Admin;
import model.Gear;
import model.Rental;

import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

/**
 * Methods responsible for admin client functionalities
 * e.g. - Adding, editing, and deleting a gear listing,
 *      - Marking a gear listing as active,
 *      - Managing user rentals (accepting, cancelling, and marking as finished)
 *      - Admin login
 */
public interface AdminService extends Remote {
    // TODO Methods may use DataListener service for identifying clients and for uniquely identifying sessions

    /**
     * Method used for uploading a new gear listing
     * @param gearToAdd gear object to be added
     * @throws RemoteException
     */
    void addGearListing(Gear gearToAdd) throws RemoteException;

    /**
     * Method used for editing a gear listing
     * @param gearID ID of gear object to be edited
     * @throws RemoteException
     */
    void editGearListing(String gearID) throws RemoteException;

    /**
     * Method used for deleting one or many gear listings
     * @param gearListingIDs list of IDs of the gear objects to be deleted
     * @throws RemoteException
     */
    void deleteGearListings(List<String> gearListingIDs) throws IOException;

    /**
     * Method used for marking a gear listing active for the user
     * @param selectedGear gear to be marked as active
     * @throws RemoteException
     */
    void markAsActive(Gear selectedGear) throws RemoteException, IOException;

    /**
     * Method used for managing rentals made by the user
     * @param selectedRental rental object to be updated
     * @throws RemoteException
     */
    void manageRentalStatus(Rental selectedRental) throws RemoteException;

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

    Admin login(String email, String password) throws RemoteException;

    // void adminLogin(DataListener admin) throws RemoteException;
}
