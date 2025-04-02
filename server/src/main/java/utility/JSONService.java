package utility;

import com.google.gson.GsonBuilder;
import javafx.scene.image.Image;
import model.Admin;
import model.Gear;
import model.Rental;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.User;

import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class JSONService {

    public static void logActivity(String user, String transaction, String data) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = String.format("[%s] User: %s | Transaction: %s | Data: %s%n", timestamp, user, transaction, data);
        System.out.println(logEntry);
    }

    // Reads JSON file and returns a list of Rental objects
    public ArrayList<Rental> getRentalsFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/rental.json")) {
            Type rentalListType = new TypeToken<List<Rental>>(){}.getType();
            List<Rental> rentals = gson.fromJson(reader, rentalListType);
            logActivity("System", "Get Rentals", "Retrieved " + rentals.size() + " rentals");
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

            logActivity("System", "Get gear listing", "Retrieved " + gearList.size() + " gears");
            return new ArrayList<>(gearList); // Return as ArrayList
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public ArrayList<User> getUsersFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/users.json")) {
            Type gearListType = new TypeToken<List<User>>(){}.getType();
            List<User> userList = gson.fromJson(reader, gearListType);
            logActivity("Admin", "Get users", "Retrieved " + userList.size() + " users");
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
            logActivity(String.valueOf(newRental.getUserId()), "Rental Added", newRental.getGearId());


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void changeRentalStatus(int rentalId, String new_status){
        Gson gson = new Gson();
        List<Rental> rentals = getRentalsFromFile();

        for(Rental rental: rentals){
            if(rental.getRentalId() == rentalId){
                rental.setStatus(new_status);
                logActivity("Admin", "Rental Status Changed", "Rental ID: " + rentalId + ", New Status: " + new_status);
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
            logActivity(newUser.getEmail(), "User Added", newUser.toString());
        } catch (IOException e) {
            System.err.println("Error writing user data: " + e.getMessage());
        }
    }
    public void updateUserInFile(User updatedUser) throws IOException {
        Gson gson = new Gson();
        List<User> users = getUsersFromFile();

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserID() == updatedUser.getUserID()) {
                users.set(i, updatedUser);
                logActivity(updatedUser.getEmail(), "User Updated", "User ID: " + updatedUser);
                break;
            }
        }

        try (FileWriter writer = new FileWriter("server/src/main/resources/users.json")) {
            gson.toJson(users, writer);
        }
    }
    public void deleteUserFromFile(int userId) throws IOException {
        List<User> users = getUsersFromFile();
        users.removeIf(user -> user.getUserID() == userId);

        try (FileWriter writer = new FileWriter("server/src/main/resources/users.json")) {
            new Gson().toJson(users, writer);
            logActivity("Admin", "User Deleted", "User ID: " + userId);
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
            logActivity("Admin", "Adding a gear", "Updated " + gearList.size() + " gear items");
        }
    }
    public void editGearListingToFile(List<Gear> gearList) throws IOException {
        Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .setPrettyPrinting()
                .create();

        try (FileWriter writer = new FileWriter("server/src/main/resources/gear-listings.json")) {
            gson.toJson(gearList, writer);
            if (!gearList.isEmpty()) {
                Gear lastGear = gearList.get(gearList.size() - 1);
                logActivity("Admin", "Gear Listing Edited", "Edited Gear ID: " + lastGear.getGearID() + ", Name: " + lastGear.getGearName());
            } else {
                logActivity("Admin", "Gear Listing Updated", "Empty gear list saved");
            }        }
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
