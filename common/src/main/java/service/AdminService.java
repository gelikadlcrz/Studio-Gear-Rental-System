package service;

import model.Admin;
import model.Gear;
import model.Rental;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * Methods responsible for admin client functionalities
 * e.g. - Adding, editing, and deleting a gear listing,
 *      - Marking a gear listing as available,
 *      - Managing user rentals (accepting, cancelling, and marking as finished)
 *      - Admin login
 */
public interface AdminService extends Remote {

    /**
     * Retrieve gear listing data
     * @return ArrayList of gear listings
     * @throws RemoteException
     */
    ArrayList<Gear> fetchGearListings(DataListener listener) throws RemoteException;

    /**
     * Retrieve rental data
     * @return ArrayList of rentals made by the user
     * @throws RemoteException
     */
    ArrayList<Rental> fetchRentals() throws RemoteException;

    /**
     * Method used for uploading a new gear listing
     * @param gearToAdd gear object to be added
     * @throws RemoteException
     */
    void addGearListing(DataListener listener, Gear gearToAdd) throws RemoteException;

    /**
     * Method used for editing a gear listing
     *
     * @param listener
     * @param gearToEdit
     * @throws RemoteException
     */
    void editGearListing(DataListener listener, Gear gearToEdit) throws RemoteException;

    /**
     * Method used for deleting one or many gear listings
     *
     * @param listener
     * @param gearListings list of IDs of the gear objects to be deleted
     * @throws RemoteException
     */
    void deleteGearListings(DataListener listener, Gear gearListings) throws RemoteException;

    /**
     * Method used for marking a gear listing available for the user
     *
     * @param listener
     * @param selectedGear gear to be marked as available/unavailable
     * @throws RemoteException
     */
    void markAsAvailable(DataListener listener, Gear selectedGear) throws RemoteException;

    /**
     * Method used for marking a gear listing active (visible) for the user
     *
     * @param listener
     * @param selectedGear gear to be marked as available/unavailable
     * @throws RemoteException
     */
    void markAsActive(DataListener listener, Gear selectedGear) throws RemoteException;

    /**
     * Method used for managing rentals made by the user
     *
     * @param rentalId rental object to be updated
     * @throws RemoteException
     */
    void manageRentalStatus(int rentalId, String newStatus) throws RemoteException;

    /**
     * Prompt the user to login credentials to access admin dashboard
     *
     * @param email
     * @param password
     * @throws RemoteException
     */
    Admin login(String email, String password) throws RemoteException;

    void adminLogin(DataListener listener, String email, String password) throws RemoteException;

    public void broadcastToAllUsers() throws RemoteException;
    void addAdmin(DataListener listener, Admin adminToAdd) throws RemoteException;
    ArrayList<Admin> getAdmins() throws RemoteException;
    boolean adminExists(Admin checkAdmin) throws RemoteException;

    void updateAdmin(Admin currentAdmin) throws RemoteException;
}

