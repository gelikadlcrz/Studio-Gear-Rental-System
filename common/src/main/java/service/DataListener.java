package service;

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

    void rentalDataUpdated() throws RemoteException;

    void gearListingDataUpdated() throws RemoteException;

}
