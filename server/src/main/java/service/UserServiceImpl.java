package service;

import model.Gear;
import model.Rental;
import utility.JSONService;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;


public class UserServiceImpl extends UnicastRemoteObject implements UserService, Serializable {
    JSONService service = new JSONService();

    //<userID, UserService>
    HashMap<String, DataListener> users = new HashMap<>();

    public UserServiceImpl() throws RemoteException {

    }

    @Override
    public ArrayList<Gear> getAllGearListings(DataListener listener) throws RemoteException {
        return service.getGearListingsFromFile();
    }

    @Override
    public ArrayList<Rental> getAllRentals(DataListener listener) throws RemoteException {
        return  service.getRentalsFromFile();
    }

    @Override
    public void addRental(DataListener listener, Rental rental) throws RemoteException {
        service.addRentalToFile(rental);

    }

    @Override
    public void changeRentalStatus(DataListener listener, int rentalId, String status) throws RemoteException {
//        int userId = listener.getUser().getUserID();
        service.changeRentalStatus(rentalId, status);
        System.out.println("rental: "+ rentalId);
    }

    @Override
    public void userLogin(DataListener listener, String email, String password) throws RemoteException {

    }

    //broadcasts changes to all users
    @Override
    public void broadcastToAllUsers() throws RemoteException {
        //exceptions

        for(String userID : users.keySet()){
//            users.get(userID).broadcastCall(users.get(userID).getUser());
        }
    }

}
