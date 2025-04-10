package utility;

import com.google.gson.*;
import javafx.scene.image.Image;
import model.Admin;
import model.Gear;
import model.Rental;
import model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import service.AdminServiceImpl;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class JSONService {
    private static final String ADMIN_FILE_PATH = "server/src/main/resources/admins.json";
    public static void logActivity(String user, String transaction, String data) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntryText = String.format("[%s] User: %s | Transaction: %s | Data: %s%n", timestamp, user, transaction, data);
        System.out.println(logEntryText);

        LogEntry logEntry = new LogEntry(timestamp, user, transaction, data);
        writeLogToFile(logEntry);
    }
    private static void writeLogToFile(LogEntry newLog) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        List<LogEntry> logs = new ArrayList<>();

        String path = "server/src/main/resources/logs.json";

        try (FileReader reader = new FileReader(path)) {
            Type logListType = new TypeToken<List<LogEntry>>(){}.getType();
            logs = gson.fromJson(reader, logListType);
            if (logs == null) {
                logs = new ArrayList<>();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        logs.add(newLog);

        try (FileWriter writer = new FileWriter(path)) {
            gson.toJson(logs, writer);
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
        }
    }



    // Reads JSON file and returns a list of Rental objects
    public ArrayList<Rental> getRentalsFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/rental.json")) {
            Type rentalListType = new TypeToken<List<Rental>>(){}.getType();
            List<Rental> rentals = gson.fromJson(reader, rentalListType);
            logActivity("System", "Get rentals", "Retrieved " + rentals.size() + " rentals");
            return new ArrayList<>(rentals);
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public ArrayList<Gear> getGearListingsFromFile() {
        Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .create();

        try (FileReader reader = new FileReader("server/src/main/resources/gear-listings.json")) {
            Type gearListType = new TypeToken<List<Gear>>(){}.getType();
            List<Gear> gearList = gson.fromJson(reader, gearListType);
            if (gearList == null) {
                gearList = new ArrayList<>();
            }

            logActivity("System", "Get gear listings", "Retrieved " + gearList.size() + " gears");
            return new ArrayList<>(gearList); // Return as ArrayList
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    public List<Admin> getAdminFromFile() {
        Gson gson = new Gson();
        List<Admin> admins = new ArrayList<>();

        try (FileReader reader = new FileReader(ADMIN_FILE_PATH)) {
            Type adminListType = new TypeToken<List<Admin>>() {}.getType();
            admins = gson.fromJson(reader, adminListType);
            if (admins == null) {
                admins = new ArrayList<>();
            }
            logActivity("System", "Get admins", "Retrieved " + admins.size() + " admins");

        } catch (IOException e) {
            System.err.println("Error reading admin data: " + e.getMessage());
        } catch (JsonSyntaxException e) {
            System.err.println("Invalid JSON format in admin file: " + e.getMessage());
        }

        return admins;
    }


    public boolean addAdminToFile(Admin newAdmin) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // Read the existing JSON file
        JsonObject root = new JsonObject();
        try (FileReader reader = new FileReader(ADMIN_FILE_PATH)) {
            root = gson.fromJson(reader, JsonObject.class);
        } catch (IOException e) {
            System.err.println("Error reading admin data: " + e.getMessage());
        }

        // Get the existing admins array or create a new one if it doesn't exist
        JsonArray adminsArray;
        if (root != null && root.has("admins")) {
            adminsArray = root.getAsJsonArray("admins");

            // Check if admin with same username or email already exists
            for (JsonElement element : adminsArray) {
                JsonObject adminObj = element.getAsJsonObject();
                String existingUsername = adminObj.get("username").getAsString();
                String existingEmail = adminObj.get("email").getAsString();

                if (existingUsername.equalsIgnoreCase(newAdmin.getUsername())) {
                    System.err.println("Admin with this username already exists");
                    return false;
                }

                if (existingEmail.equalsIgnoreCase(newAdmin.getEmail())) {
                    System.err.println("Admin with this email already exists");
                    return false;
                }
            }
        } else {
            root = new JsonObject();
            adminsArray = new JsonArray();
        }

        // Convert the new admin to JsonElement and add to the array
        JsonElement newAdminJson = gson.toJsonTree(newAdmin);
        adminsArray.add(newAdminJson);

        // Update the root object with the modified array
        root.add("admins", adminsArray);

        // Write back to file
        try (FileWriter writer = new FileWriter(ADMIN_FILE_PATH)) {
            gson.toJson(root, writer);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing admin data: " + e.getMessage());
            return false;
        }
    }

    public void editAdminToFile(Admin editAdmin) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // Read the existing JSON file
        JsonObject root = new JsonObject();
        try (FileReader reader = new FileReader(ADMIN_FILE_PATH)) {
            root = gson.fromJson(reader, JsonObject.class);
        } catch (IOException e) {
            System.err.println("Error reading admin data: " + e.getMessage());
            return;
        }

        // Get the existing admins array or create a new one if it doesn't exist
        JsonArray adminsArray;
        if (root != null && root.has("admins")) {
            adminsArray = root.getAsJsonArray("admins");

            // Check if the admin with the same email or username exists
            boolean adminFound = false;
            for (JsonElement element : adminsArray) {
                JsonObject adminObj = element.getAsJsonObject();
                String existingEmail = adminObj.get("email").getAsString();

                if (existingEmail.equalsIgnoreCase(editAdmin.getEmail())) {
                    // Update the admin details
                    adminObj.addProperty("username", editAdmin.getUsername());
                    adminObj.addProperty("email", editAdmin.getEmail());
                    adminObj.addProperty("password", editAdmin.getPassword());

                    // If the image is provided, update the base64 image string
                    if (editAdmin.getBase64ImageString() != null) {
                        adminObj.addProperty("base64ImageString", editAdmin.getBase64ImageString());
                    }

                    // Set the flag to true to indicate the admin was found and updated
                    adminFound = true;
                    break;
                }
            }

            // If the admin was not found, return false
            if (!adminFound) {
                System.err.println("Admin with email " + editAdmin.getEmail() + " not found.");
                return;
            }
        } else {
            root = new JsonObject();
            adminsArray = new JsonArray();
        }

        // Update the root object with the modified array
        root.add("admins", adminsArray);

        // Write the updated JSON to the file
        try (FileWriter writer = new FileWriter(ADMIN_FILE_PATH)) {
            gson.toJson(root, writer);
        } catch (IOException e) {
            System.err.println("Error writing admin data: " + e.getMessage());
        }
    }

    public ArrayList<User> getUsersFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/users.json")) {
            Type gearListType = new TypeToken<List<User>>(){}.getType();
            List<User> userList = gson.fromJson(reader, gearListType);
            logActivity("System", "Get users", "Retrieved " + userList.size() + " users");
            return new ArrayList<>(userList);
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void addRentalToFile(Rental newRental){
        Gson gson = new Gson();
        List<Rental> rentals = getRentalsFromFile();
        rentals.add(newRental); // Add new rental

        try (FileWriter writer = new FileWriter("server/src/main/resources/rental.json")) {
            gson.toJson(rentals, writer); // Write updated list to file
            System.out.println("Rental saved successfully!");
            logActivity(String.valueOf(newRental.getUserId()), "Add Rental", "New " + newRental);


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void changeRentalStatus(int rentalId, String new_status, String userType){
        Gson gson = new Gson();
        List<Rental> rentals = getRentalsFromFile();

        for(Rental rental: rentals){
            if(rental.getRentalId() == rentalId){
                rental.setStatus(new_status);
                if(userType.equals("user")){
                    logActivity(String.valueOf(rental.getUserId()), "Change Rental Status", "Rental ID: " + rentalId + ", New Status: " + new_status);
                }else if(userType.equals("admin")){
                    logActivity(AdminServiceImpl.loggedInAdmin.getEmail(), "Change Rental Status", "Rental ID: " + rentalId + ", New Status: " + new_status);

                }
            }
        }

        try (FileWriter writer = new FileWriter("server/src/main/resources/rental.json")) {
            gson.toJson(rentals, writer); // Write updated list to file
            System.out.println("Rental saved successfully!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void addUserToFile(User newUser) {
        Gson gson = new Gson();
        List<User> users = getUsersFromFile();
        users.add(newUser);

        try (FileWriter writer = new FileWriter("server/src/main/resources/users.json")) {
            gson.toJson(users, writer);
            JSONService.logActivity(newUser.getEmail(), "New User Account Sign Up", "New" + newUser);
        } catch (IOException e) {
            System.err.println("Error writing user data: " + e.getMessage());
        }
    }
    public void updateUserInFile(User updatedUser) throws IOException {
        Gson gson = new Gson();
        List<User> users = getUsersFromFile();

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserID() == updatedUser.getUserID()) {
                User initUser = users.get(i);
                users.set(i, updatedUser);
                logActivity(updatedUser.getEmail(), "Update User Information", "Initial " + initUser + "\n\nUpdated " + updatedUser);
                break;
            }
        }

        try (FileWriter writer = new FileWriter("server/src/main/resources/users.json")) {
            gson.toJson(users, writer);
        }
    }
    public void deleteUserFromFile(User userToDelete) throws IOException {
        List<User> users = getUsersFromFile();
        users.removeIf(user -> user.getUserID() == userToDelete.getUserID());
        JSONService.logActivity(userToDelete.getEmail(),"Delete User Account", "Deleted " + userToDelete);
        try (FileWriter writer = new FileWriter("server/src/main/resources/users.json")) {
            new Gson().toJson(users, writer);
        }
    }


    public static Admin createAdminFromMap(Map<String, Object> adminMap) {
        if (adminMap == null) {
            return null; // Handle null map
        }

        try {
            Admin admin = new Admin();

            Object usernameObj = adminMap.get("username");
            Object emailObj = adminMap.get("email");
            Object passwordObj = adminMap.get("password");
            Object base64ImageStringObj = adminMap.get("base64ImageString");

            admin.setUsername(usernameObj instanceof String ? (String) usernameObj : null);
            admin.setEmail(emailObj instanceof String ? (String) emailObj : null);
            admin.setPassword(passwordObj instanceof String ? (String) passwordObj : null);
            admin.setBase64ImageString(base64ImageStringObj instanceof String ? (String) base64ImageStringObj : null);

            String base64ImageString = admin.getBase64ImageString();

            if (base64ImageString != null && !base64ImageString.isEmpty()) {
                try {
                    byte[] imageBytes = Base64.getDecoder().decode(base64ImageString);
                    Image image = new Image(new ByteArrayInputStream(imageBytes));
                    admin.setAdminImage(image);
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid Base64 image string: " + e.getMessage());
                    admin.setAdminImage(null);
                } catch (Exception imageException) {
                    System.err.println("Error creating image: "+imageException.getMessage());
                    admin.setAdminImage(null);
                }
            }

            return admin;
        } catch (Exception e) {
            System.err.println("Error creating Admin from map: " + e.getMessage());
            return null;
        }
    }
    public void addGearListingToFile(List<Gear> gearList) throws IOException {
        Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .setPrettyPrinting()
                .create();

        try (FileWriter writer = new FileWriter("server/src/main/resources/gear-listings.json")) {
            gson.toJson(gearList, writer);
        }
    }
    public void editGearListingToFile(List<Gear> gearList) throws IOException {
        Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .setPrettyPrinting()
                .create();

        try (FileWriter writer = new FileWriter("server/src/main/resources/gear-listings.json")) {
            gson.toJson(gearList, writer);
        }
    }


    // for debugging
    public static void main(String[] args) {
        JSONService service = new JSONService();
        ArrayList<Rental> rentals = service.getRentalsFromFile();
        ArrayList<Gear> gearListing = service.getGearListingsFromFile();
        ArrayList<User> users = service.getUsersFromFile();

        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
        } else {
            System.out.println("Rental Gear Names:");
            for (Rental rental : rentals) {
                System.out.println("- " + rental.getGearName());
            }

            System.out.println("\nGear listings:");
            for (Gear gear : gearListing){
                System.out.println(gear);
            }

            for (User user: users){
                System.out.println(user.getEmail());
                System.out.println(user.toString());
            }

        }
    }
}
