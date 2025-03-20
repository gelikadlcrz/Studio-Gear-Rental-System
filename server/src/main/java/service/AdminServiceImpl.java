package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Admin;
import model.Gear;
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
    JSONService jsonService = new JSONService();
    public AdminServiceImpl() throws RemoteException {

    }

    @Override public String loginAdmin(String username, String password) {
        ObjectMapper objectMapper = new ObjectMapper();
        //📌TODO: Update file name if necessary
        File adminFile = new File("server/src/main/resources/admin.json");

        try {
            List<Map<String, Object>> adminMaps = objectMapper.readValue(adminFile, new TypeReference<>() {});

            for (Map<String, Object> adminMap : adminMaps) {
                Admin admin = jsonService.createAdminFromMap(adminMap);
                if (admin != null && admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
                    return String.valueOf(admin.getAdminID());
                }
            }
            return null; // Admin not found or incorrect credentials
        } catch (IOException ioe) {
            return null; // Return null in case of an error
        }
    }

    /**
     * Fetches gear data from a JSON file and returns it as an ObservableList of Gear objects.
     *
     * @return An ObservableList containing Gear objects.
     * @throws IOException If an I/O error occurs while reading the file.
     */
    @Override public ObservableList<Gear> fetchGearData() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File inputFile = new File("server/src/main/resources/equipment.json"); // Assuming JSON file

        try {
            List<Map<String, Object>> gearMaps = objectMapper.readValue(inputFile, new TypeReference<>() {});
            ObservableList<Gear> gearList = FXCollections.observableArrayList();

            for (Map<String, Object> gearMap : gearMaps) {
                Gear gear = jsonService.createGearFromMap(gearMap);
                if (gear != null) {
                    gearList.add(gear);
                }
            }
            return gearList;

        } catch (IOException ioe) {
            throw new IOException("", ioe);
        }
    }

    // String addGearToServer(Document document);

    // NOTE: kala ko need muna gawin to para magamit sa updateIsActiveStatus(), di pala 🤭
/*
    @Override public void updateGear(Gear gear) throws IOException {
        //📌TODO: Update file name if necessary
        String filePath = "server/src/main/resources/equipment.json";
        File jsonFile = new File(filePath);
        ObjectMapper objectMapper = new ObjectMapper();

        if (!jsonFile.exists() || jsonFile.length() == 0) {
            throw new IOException("JSON file not found or is empty: " + filePath);
        }

        try {
            List<Map<String, Object>> gearList = objectMapper.readValue(jsonFile, new TypeReference<List<Map<String, Object>>>() {});

            String gearIdToUpdate = gear.getGearID(); // Get ID from the Gear object
            System.out.println("Updating gear with ID: " + gearIdToUpdate);

            boolean gearFound = false;
            for (int i = 0; i < gearList.size(); i++) {
                Map<String, Object> existingGear = gearList.get(i);
                String gearId = (String) existingGear.get("id");

                if (gearId.equals(gearIdToUpdate)) {
                    // Update the gear data
                    gearList.set(i, jsonService.createMapFromGear(gear)); // Replace existing gear with updated Gear data as a Map
                    gearFound = true;
                    break;
                }
            }

            if (gearFound) {
                try (FileOutputStream output = new FileOutputStream(filePath)) { // Use filePath here
                    objectMapper.writerWithDefaultPrettyPrinter().writeValue(output, gearList);
                }
                System.out.println("JSON successfully saved.");
            } else {
                System.out.println("Gear with ID " + gearIdToUpdate + " not found.");
            }

        } catch (IOException e) {
            throw new IOException("Error updating gear in JSON", e);
        }
    }
*/
    @Override public void deleteGears(List<String> gearIds) throws IOException {
        //📌TODO: Update file name if necessary
        File inputFile = new File("server/src/main/resources/equipment.json");
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            List<Map<String, Object>> gearList = objectMapper.readValue(inputFile, new TypeReference<>() {});
            List<Map<String, Object>> updatedGearList = new ArrayList<>();
            boolean gearFound = false;

            for (Map<String, Object> gear : gearList) {
                String id = (String) gear.get("id");
                if (!gearIds.contains(id)) {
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

        } catch (IOException ioe) {
            throw new IOException("Error deleting gear from JSON", ioe);
        }
    }

    // ArrayList<Rental> fetchRentalData() throws IOException, ClassNotFoundException;

    // void editRentalStatus(int rentalId, String status) throws IOException, ClassNotFoundException;

    // void sendRentalData(ArrayList<Rental> rentalList) throws IOException;

    @Override public void updateActiveStatus(Gear gear) throws IOException {
        //📌TODO: Update file name if necessary
        String filePath = "server/src/main/resources/equipment.json";
        File jsonFile = new File(filePath);
        ObjectMapper objectMapper = new ObjectMapper();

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
    }
}