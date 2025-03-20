package utility;

import javafx.scene.image.Image;
import model.Admin;
import model.Gear;

import java.util.HashMap;
import java.util.Map;

public class JSONService {

    /**
     * Creates a Gear object from a Map of gear properties.
     *
     * @param gearMap A Map containing gear properties.
     * @return A Gear object, or null if an error occurs.
     */
    public Gear createGearFromMap(Map<String, Object> gearMap) {
        try {
            String type = (String) gearMap.get("type");
            String gearId = (String) gearMap.get("id");
            String gearName = (String) gearMap.get("name");
            String description = (String) gearMap.get("description");
            boolean available = (Boolean) gearMap.get("available");
            double rentalRate = ((Number) gearMap.get("rate")).doubleValue();
            String base64ImageString = (String) gearMap.get("image");
            boolean isActive = (Boolean) gearMap.get("isactive");

            Gear gear = new Gear(gearId, gearName, description, type, available, rentalRate, base64ImageString, isActive);
            Image image = gear.decodeBase64Image(base64ImageString);
            gear.setBase64Image(image);
            System.out.println("Received Gear: " + gear.getGearName());

            return gear;
        } catch (Exception e) {
            e.printStackTrace(); // Handle potential exceptions (e.g., ClassCastException)
            return null;
        }
    }

    /**
     * Creates a Map of gear properties from a Gear object.
     *
     * @param gear The Gear object to convert.
     * @return A Map containing the gear's properties.
     */
    public Map<String, Object> createMapFromGear(Gear gear) {
        Map<String, Object> gearMap = new HashMap<>();
        gearMap.put("type", gear.getType());
        gearMap.put("id", gear.getGearID());
        gearMap.put("name", gear.getGearName());
        gearMap.put("rate", gear.getRentalRate());
        gearMap.put("description", gear.getDescription());
        gearMap.put("available", gear.isAvailable());
        gearMap.put("isactive", gear.isActive());
        gearMap.put("image", gear.getBase64ImageString());
        return gearMap;
    }

    public Admin createAdminFromMap(Map<String, Object> adminMap) {
        try {
            Admin admin = new Admin();
            admin.setAdminID((Integer) adminMap.get("adminID"));
            admin.setUsername((String) adminMap.get("username"));
            admin.setPassword((String) adminMap.get("password"));
            admin.setIsLoggedIn((Boolean) adminMap.get("isLoggedIn"));
            admin.setBase64ImageString((String) adminMap.get("base64ImageString"));

            String base64ImageString = admin.getBase64ImageString();

            if (base64ImageString != null && !base64ImageString.isEmpty()) {
                Image image = Gear.decodeBase64Image(base64ImageString);
                admin.setBase64Image(image);
            }

            return admin;
        } catch (Exception e) {
            return null;
        }
    }
}
