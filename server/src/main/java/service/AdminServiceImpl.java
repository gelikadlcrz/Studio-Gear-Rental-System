package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    public AdminServiceImpl() throws RemoteException {

    }

    @Override
    public void addGearListing(Gear gearToAdd) throws RemoteException {

    }

    @Override
    public void editGearListing(String gearID) throws RemoteException {

    }

    /**
     *
     * @param gearListingIDs list of IDs of the gear objects to be deleted
     * @throws RemoteException
     * @throws IOException
     */
    @Override
    public void deleteGearListings(List<String> gearListingIDs) throws IOException {
        File inputFile = new File("data/gear-listings.json");
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            List<Map<String, Object>> gearList = objectMapper.readValue(inputFile, new TypeReference<>() {});
            List<Map<String, Object>> updatedGearList = new ArrayList<>();
            boolean gearFound = false;

            for (Map<String, Object> gear : gearList) {
                String id = (String) gear.get("id");
                if (!gearListingIDs.contains(id)) {
                    updatedGearList.add(gear);
                } else {
                    gearFound = true;
                }
            }

            if (gearFound) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(inputFile, updatedGearList);
                //📌TODO: Message (successful deletion) for logging
            } else {
                //📌TODO: Message (unsuccessful deletion) for logging
            }

        } catch (RemoteException re) {
            if (gearListingIDs.size() == 1) {
                throw new RemoteException("Failed to delete gear from the server.", re);
            } else {
                throw new RemoteException("Failed to delete gears from the server.", re);
            }
        }
    }

    @Override
    public void markAsActive(Gear gear) throws IOException {
        String filePath = "data/gear-listings.json";
        File jsonFile = new File(filePath);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            if (!jsonFile.exists() || jsonFile.length() == 0) {
                throw new IOException("JSON file not found or is empty: " + filePath);
                //📌TODO: Message (JSON File error) for logging
            }

            List<Map<String, Object>> gearList = objectMapper.readValue(jsonFile, new TypeReference<>() {});

            String gearIdToUpdate = gear.getGearID();

            boolean gearFound = false;
            for (int i = 0; i < gearList.size(); i++) {
                Map<String, Object> existingGear = gearList.get(i);
                String gearId = (String) existingGear.get("id");

                if (gearId.equals(gearIdToUpdate)) {
                    // Toggle the isActive status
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
                //📌TODO: Message (successful active status update) for logging
            } else {
                throw new IOException("Error updating active status in JSON file.");
                //📌TODO: Message (unsuccessful active status update) for logging
            }
        } catch (RemoteException re) {
            throw new RemoteException();
        }
    }

    @Override
    public void manageRentalStatus(Rental selectedRental) throws RemoteException {

    }

    @Override
    public ArrayList<Gear> fetchGearListings() throws RemoteException {
        return null;
    }

    @Override
    public ArrayList<Rental> fetchRentals() throws RemoteException {
        return null;
    }

    @Override
    public Admin login(String username, String password) throws RemoteException {
        ObjectMapper objectMapper = new ObjectMapper();
        //📌TODO: Update file name if necessary
        File adminFile = new File("server/src/main/resources/admin.json");

        try {
            List<Map<String, Object>> adminMaps = objectMapper.readValue(adminFile, new TypeReference<>() {});

            for (Map<String, Object> adminMap : adminMaps) {
                Admin admin = JSONService.createAdminFromMap(adminMap);
                if (admin != null && admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
                    return admin;
                }
            }
            return null; // Admin not found or incorrect credentials
        } catch (IOException ioe) {
            return null; // Return null in case of an error
        }
    }
    /*@Override
    public void adminLogin(DataListener admin) throws RemoteException {

    }*/
}
