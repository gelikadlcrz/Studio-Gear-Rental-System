package utility;

import model.Gear;
import model.Rental;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.User;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JSONService {

    // Reads JSON file and returns a list of Rental objects
    public ArrayList<Rental> getRentalsFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/rental.json")) {
            Type rentalListType = new TypeToken<List<Rental>>(){}.getType();
            List<Rental> rentals = gson.fromJson(reader, rentalListType);
            return new ArrayList<>(rentals);
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public ArrayList<Gear> getGearListingsFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader("server/src/main/resources/gear-listings.json")) {
            Type gearListType = new TypeToken<List<Gear>>(){}.getType();
            List<Gear> gearList = gson.fromJson(reader, gearListType);
            return new ArrayList<>(gearList);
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
            return new ArrayList<>(userList);
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
            return new ArrayList<>();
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

            System.out.println("\nGear Names:");
            for (Gear gear : gearListing){
                System.out.println("- " + gear.getGearName()+"\n"+
                                "-  " + gear.getGearID() +"\n" +
                                "-  " + gear.getType()+"\n" +
                                "-  " + gear.getRentalRate() +"\n" +
                                "-  " + gear.getDescription()+"\n" );
            }

            for (User user: users){
                System.out.println(user.getEmail());
                System.out.println(user.toString());
            }

        }
    }
}
