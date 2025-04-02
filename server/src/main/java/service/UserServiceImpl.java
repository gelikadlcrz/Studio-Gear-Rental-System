package service;

import com.google.gson.Gson;
import model.Gear;
import model.Rental;
import model.User;
import utility.JSONService;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;


public class UserServiceImpl extends UnicastRemoteObject implements UserService, Serializable {
    JSONService service = new JSONService();

    //<userID, UserService>
    HashMap<Integer, DataListener> users = new HashMap<>(); //change to integer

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
    public User userLogin(DataListener listener, String email, String password) throws RemoteException {
        ArrayList<User> users = service.getUsersFromFile();
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                this.users.put(user.getUserID(), listener);
                JSONService.logActivity(user.getEmail(), "User logged in", user.getFirstName());
                return user;
            }
        }
        throw new RemoteException("Invalid email or password"); //will add custom exception
    }
    public void signUp(User newUser) throws RemoteException {
        JSONService jsonService = new JSONService();
        ArrayList<User> users = jsonService.getUsersFromFile();

        // Check for existing email
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(newUser.getEmail())) {
                throw new RemoteException("Email already registered"); //will add custom exception
            }
        }

        // Generate new user ID
        int newUserId = users.isEmpty() ? 1 : users.get(users.size()-1).getUserID() + 1;
        newUser.setUserID(newUserId);

        users.add(newUser);
        service.addUserToFile(newUser);
        JSONService.logActivity(newUser.getEmail(), "New account signed up", newUser.getFirstName());
    }

    @Override
    public void updateUser(User updatedUser) throws RemoteException {
        try {
            service.updateUserInFile(updatedUser);
        } catch (IOException e) {
            throw new RemoteException("Failed to update user data", e);
        }
    }

    @Override
    public void deleteUser(int userId) throws RemoteException {
        try {
            service.deleteUserFromFile(userId);
            JSONService.logActivity("User","delete", "user");
        } catch (IOException e) {
            throw new RemoteException("Failed to delete user data", e);
        }
    }

    //broadcasts changes to all users
    @Override
    public void broadcastToAllUsers() throws RemoteException {
        //exceptions
//
//        for(String userID : users.keySet()){
//        }
    }

}
