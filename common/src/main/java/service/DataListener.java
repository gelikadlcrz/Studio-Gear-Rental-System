package service;

import model.Admin;
import model.User;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Used when for event occurrences
 * e.g. - A rental has been made
 *      - A rental has been accepted, cancelled, or marked as finished by the admin
 *      - A gear listing has been added, edited, or deleted
 *      - A gear listing has been marked available/unavailable
 */
public interface DataListener extends Remote {
    /* TODO This should be used by the client whenever they do any data changes
    *   1. Instantiate the implementing class of this method (DataListenerImpl)
    *   2. Edit the constructor of DataListenerImpl to assign a user/admin
    *   3. User/Admin services methods will be modified to require DataListener parameters?
    *       - This allows to identify which session or user/admin currently did something */

    void rentalDataUpdated() throws RemoteException;

    void gearListingDataUpdated() throws RemoteException;

    // Method to be called by server when user clients login
    void userLogin(User user) throws RemoteException;

    // Method to be called by server when admin clients login
    void adminLogin(Admin admin) throws RemoteException;

}
