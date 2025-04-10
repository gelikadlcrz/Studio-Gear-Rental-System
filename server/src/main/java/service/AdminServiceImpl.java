package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.Admin;
import model.Gear;
import model.Rental;
import service.AdminService;
import service.DataListener;
import utility.JSONService;

import java.io.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;



import static utility.JSONService.logActivity;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {
    private static final String ADMIN_FILE_PATH = "server/src/main/resources/admins.json";
    JSONService service = new JSONService();
    public static Admin loggedInAdmin = new Admin();

    public static void setLoggedInAdmin(Admin admin) {
        loggedInAdmin = admin;
    }

    public AdminServiceImpl() throws RemoteException {

    }

    @Override
    public ArrayList<Gear> fetchGearListings(DataListener listener) throws RemoteException {
        return service.getGearListingsFromFile();

    }

    @Override
    public ArrayList<Rental> fetchRentals() throws RemoteException {
        return service.getRentalsFromFile();
    }
    @Override
    public ArrayList<Admin> getAdmins() throws RemoteException {
        return (ArrayList<Admin>) service.getAdminFromFile();
    }
    @Override
    public void addGearListing(DataListener listener, Gear gearToAdd) throws RemoteException {
        try {
            ArrayList<Gear> gearList = service.getGearListingsFromFile();

            String newId = UUID.randomUUID().toString();

            gearToAdd.setGearID(newId);
            gearList.add(gearToAdd);

            service.addGearListingToFile(gearList);
            broadcastToAllUsers(); // Notify all clients about the update
            logActivity(loggedInAdmin.getEmail(), "Add gear", "New " + gearToAdd);

        } catch (Exception e) {
            throw new RemoteException("Failed to add gear listing: " + e.getMessage(), e);
        }
    }
    @Override
    public void editGearListing(DataListener listener, Gear gearToEdit) throws RemoteException {
        try {
            ArrayList<Gear> gearList = service.getGearListingsFromFile();

            if (gearToEdit == null || gearToEdit.getGearID() == null) {
                throw new RemoteException("Invalid gear data: Gear or GearID is null.");
            }

            boolean found = false;

            Gear initGear = new Gear();
            // Iterate through the gear list to find and update the gear item
            for (int i = 0; i < gearList.size(); i++) {
                if (gearList.get(i).getGearID().equals(gearToEdit.getGearID())) {
                    // Update the existing gear entry with new values
                    initGear = gearList.get(i);
                    gearList.set(i, gearToEdit);
                    found = true;
                    break;
                }
            }

            if (!found) {
                throw new RemoteException("Gear with ID " + gearToEdit.getGearID() + " not found.");
            }

            // Save the updated list back to file
            service.editGearListingToFile(gearList);
            logActivity(loggedInAdmin.getEmail(), "Edit Gear Listing", "Initial " + initGear + "\n\nEdited " + gearToEdit);

            broadcastToAllUsers(); // Notify all clients about the update

        } catch (Exception e) {
            throw new RemoteException("Failed to edit gear listing: " + e.getMessage(), e);
        }
    }


    public void deleteGearListings(DataListener listener, Gear gearListing) throws RemoteException {
        File inputFile = new File("server/src/main/resources/gear-listings.json");
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            List<Map<String, Object>> gearList = objectMapper.readValue(inputFile, new TypeReference<>() {});
            List<Map<String, Object>> updatedGearList = new ArrayList<>();
            boolean gearFound = false;

            String gearIdToDelete = gearListing.getGearID();

            for (Map<String, Object> gearMap : gearList) {
                String id = (String) gearMap.get("gearID");

                if (!id.equals(gearIdToDelete)) {
                    updatedGearList.add(gearMap);
                } else {
                    gearFound = true;
                }
            }

            if (gearFound) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(inputFile, updatedGearList);
                logActivity(loggedInAdmin.getEmail(), "Deleted gear listing", "Deleted " + gearListing);
            }

        } catch (Exception e) {
            throw new RemoteException("Failed to delete gear listing.", e);
        }
    }

    @Override
    public void markAsAvailable(DataListener listener, Gear selectedGear) throws RemoteException {

    }

    @Override
    public void markAsActive(DataListener listener, Gear selectedGear) throws RemoteException {
        String filePath = "server/src/main/resources/gear-listings.json";
        File jsonFile = new File(filePath);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            if (!jsonFile.exists() || jsonFile.length() == 0) {
                return;
            }

            List<Map<String, Object>> gearList = objectMapper.readValue(jsonFile, new TypeReference<>() {});
            String gearIdToUpdate = selectedGear.getGearID();
            boolean gearFound = false;
            boolean newStatus = false; // to store updated status for logging

            Gear currGear = new Gear();
            for (Map<String, Object> existingGear : gearList) {
                String gearId = (String) existingGear.get("gearID");

                if (gearId.equals(gearIdToUpdate)) {
                    // Toggle the 'isActive' status

                    boolean currentIsActive = (Boolean) existingGear.get("active");
                    existingGear.put("active", !currentIsActive);
                    newStatus = !currentIsActive;
                    gearFound = true;
                    break;
                }
            }

            if (gearFound) {
                try (FileOutputStream output = new FileOutputStream(filePath)) {
                    objectMapper.writerWithDefaultPrettyPrinter().writeValue(output, gearList);
                    logActivity(loggedInAdmin.getEmail(),"Change Gear Active Status" , "Updated gear " + selectedGear.getGearName() + " status to: " + (newStatus ? "Active" : "Inactive"));
                }
            }
        } catch (RemoteException re) {
            throw new RemoteException("Remote exception occurred while updating gear status.", re);
        } catch (IOException ioe) {
            throw new RemoteException("IO exception occurred while updating gear status.", ioe);
        }
    }

    @Override
    public void manageRentalStatus(int rentalID, String new_stat) throws RemoteException {
        service.changeRentalStatus(rentalID, new_stat, "admin");
    }

    @Override
    public Admin login(String email, String password) throws RemoteException {
        ObjectMapper objectMapper = new ObjectMapper();
        File adminFile = new File("server/src/main/resources/admins.json");

        try {
            Map<String, Object> jsonMap = objectMapper.readValue(adminFile, new TypeReference<>() {});
            List<Map<String, Object>> adminMaps = (List<Map<String, Object>>) jsonMap.get("admins");

            if (adminMaps == null) {
                System.out.println("admins array in JSON is null.");
                return null;
            }

            for (Map<String, Object> adminMap : adminMaps) {
                Admin admin = JSONService.createAdminFromMap(adminMap);

                if (admin != null && admin.getEmail().equals(email) && admin.getPassword().equals(password)) {
//                    System.out.println("Login successful for email: " + email);
//                    System.out.println("Returned admin object: " + admin); // Print the returned Admin object
                    setLoggedInAdmin(admin);
                    logActivity(loggedInAdmin.getEmail(), "Admin logged in", loggedInAdmin.toString());
                    return admin;
                }
            }
            return null; // no matching Admin account matches
        } catch (IOException e) {
            System.err.println("Error reading admins.json: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during login: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void adminLogin(DataListener listener, String email, String password) throws RemoteException {

    }

    @Override
    public void broadcastToAllUsers() throws RemoteException {

    }
    @Override
    public synchronized void addAdmin(DataListener listener, Admin adminToAdd) throws RemoteException {
        // Validate input
        if (adminToAdd == null || adminToAdd.getEmail() == null) {
            throw new RemoteException("Invalid admin data provided");
        }

        try {

            service.addAdminToFile(adminToAdd);

            broadcastToAllUsers();
            logActivity(loggedInAdmin.getEmail(), "New Admin Account Sign Up", "New" + loggedInAdmin.toString());


        } catch (RemoteException e) {
            throw e;
        }  catch (Exception e) {
            throw new RemoteException("Unexpected error adding admin", e);
        }
    }

    public boolean adminExists(Admin checkAdmin) {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(ADMIN_FILE_PATH)) {
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            if (root != null && root.has("admins")) {
                JsonArray adminsArray = root.getAsJsonArray("admins");
                for (JsonElement element : adminsArray) {
                    JsonObject adminObj = element.getAsJsonObject();
                    String existingUsername = adminObj.get("username").getAsString();
                    String existingEmail = adminObj.get("email").getAsString();

                    if (existingUsername.equalsIgnoreCase(checkAdmin.getUsername())) {
                        return true;
                    }

                    if (existingEmail.equalsIgnoreCase(checkAdmin.getEmail())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateAdmin(Admin currentAdmin) throws RemoteException {
        // Debugging output to ensure currentAdmin is correct
        System.out.println("Updating Admin: " + currentAdmin.getUsername() + ", Email: " + currentAdmin.getEmail());

        // Validate input
        if (currentAdmin.getEmail() == null) {
            throw new RemoteException("Invalid admin data provided");
        }

        try {
            System.out.println("Updating admin: " + currentAdmin.getEmail()); // Debugging output

            service.editAdminToFile(currentAdmin);
            broadcastToAllUsers();
            // Log the update activity
            logActivity(loggedInAdmin.getEmail(), "Updated admin", "Updated admin data for: " + currentAdmin.getEmail());

        } catch (RemoteException e) {
            throw e;
        }  catch (Exception e) {
            throw new RemoteException("Unexpected error adding admin", e);
        }
    }
}
