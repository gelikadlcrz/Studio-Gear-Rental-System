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
   public ArrayList<Gear> getAllGearListings(DataListener listener) throws RemoteException;
    public ArrayList<Rental> getAllRentals(DataListener listener) throws RemoteException;
    public void addRental(DataListener listener, Rental rental) throws RemoteException;
    public void changeRentalStatus(DataListener listener, int rentalId, String status) throws RemoteException;
    public User userLogin(DataListener listener, String email, String password) throws RemoteException;
    public void broadcastToAllUsers() throws RemoteException;
    public void signUp(User newUser) throws RemoteException;
    public void updateUser(User updatedUser) throws RemoteException;
    public void deleteUser(int userId) throws RemoteException;

}
