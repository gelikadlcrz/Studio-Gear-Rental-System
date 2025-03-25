package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import model.Admin;
import model.Gear;
import model.Rental;
import utility.JSONService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {
    JSONService service = new JSONService();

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
    public void addGearListing(DataListener listener, Gear gearToAdd) throws RemoteException {

    }

    @Override
    public void editGearListing(DataListener listener, String gearID) throws RemoteException {

    }

    @Override
    public void deleteGearListings(DataListener listener, List<Gear> gearListingIDs) throws RemoteException {
        File inputFile = new File("data/gear-listings.json");
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            List<Map<String, Object>> gearList = objectMapper.readValue(inputFile, new TypeReference<>() {});
            List<Map<String, Object>> updatedGearList = new ArrayList<>();
            boolean gearFound = false;

            for (Map<String, Object> gear : gearList) {
                String id = (String) gear.get("id");

                boolean found = gearListingIDs.stream().anyMatch(gearItem -> gearItem.getGearID().equals(id));
                if (!found) {
                    updatedGearList.add(gear);
                } else {
                    gearFound = true;
                }
            }

            if (gearFound) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(inputFile, updatedGearList);
                if (gearListingIDs.size() == 1) {
                    onSuccess("Gear listing deleted successfully.");
                } else {
                    onSuccess("Gear listings deleted successfully.");
                }
            } else {
                onFailure("No gear listings were found for deletion.");
            }

        } catch (Exception e) {
            if (gearListingIDs.size() == 1) {
                throw new RemoteException("Failed to delete gear listing.", e);
            } else {
                throw new RemoteException("Failed to delete gear listings.", e);
            }
        }
    }

    @Override
    public void markAsAvailable(DataListener listener, Gear selectedGear) throws RemoteException {

    }

    @Override
    public void markAsActive(DataListener listener, Gear selectedGear) throws RemoteException {
        String filePath = "data/gear-listings.json";
        File jsonFile = new File(filePath);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            if (!jsonFile.exists() || jsonFile.length() == 0) {
                onFailure("JSON file not found or is empty: " + filePath);
                return; // Exit the method if the file is missing or empty
            }

            List<Map<String, Object>> gearList = objectMapper.readValue(jsonFile, new TypeReference<>() {});
            String gearIdToUpdate = selectedGear.getGearID();
            boolean gearFound = false;

            for (int i = 0; i < gearList.size(); i++) {
                Map<String, Object> existingGear = gearList.get(i);
                String gearId = (String) existingGear.get("id");

                if (gearId.equals(gearIdToUpdate)) {
                    // Toggle the 'isActive' status
                    boolean currentIsActive = (Boolean) existingGear.get("isactive");
                    existingGear.put("isactive", !currentIsActive);
                    gearFound = true;
                    break;
                }
            }

            if (gearFound) {
                try (FileOutputStream output = new FileOutputStream(filePath)) {
                    objectMapper.writerWithDefaultPrettyPrinter().writeValue(output, gearList);
                }
                onSuccess("Gear active status updated successfully.");
            } else {
                onFailure("Gear not found in the JSON file.");
            }

        } catch (RemoteException re) {
            throw new RemoteException("Remote exception occurred while updating gear status.", re);
        } catch (IOException e) {
            onFailure("Error processing the JSON file: " + e.getMessage());
        }
    }

    @Override
    public void manageRentalStatus(int rentalID, String new_stat) throws RemoteException {
        service.changeRentalStatus(rentalID, new_stat);
    }

    @Override
    public Admin login(String email, String password) throws RemoteException {
        ObjectMapper objectMapper = new ObjectMapper();
        //📌TODO: Update file name if necessary
        File adminFile = new File("data/admins.json");

        try {
            List<Map<String, Object>> adminMaps = objectMapper.readValue(adminFile, new TypeReference<>() {});

            for (Map<String, Object> adminMap : adminMaps) {
                Admin admin = JSONService.createAdminFromMap(adminMap);
                if (admin != null && admin.getEmail().equals(email) && admin.getPassword().equals(password)) {
                    return admin;
                }
            }
            return null; // Admin not found or incorrect credentials
        } catch (Exception e) {
            return null; // Return null in case of an error
        }
    }

    @Override
    public void adminLogin(DataListener listener, String email, String password) throws RemoteException {

    }

    @Override
    public void broadcastToAllUsers() throws RemoteException {

    }

    //could move to adminController
    void onSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    void onFailure(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Failure");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
