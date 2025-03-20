package model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.util.Base64;

public class Gear {

    String gearID;
    String gearName;
    String description;
    String type;
    boolean available;
    double rentalRate;
    String base64ImageString;
    Image base64Image;
    BooleanProperty isSelected = new SimpleBooleanProperty(false);
    BooleanProperty isActive;

    public Gear() {

    }

    /**
     * Constructor for client side loading of gear data
     * @param gearID
     * @param gearName
     * @param description
     * @param type
     * @param available
     * @param rentalRate
     * @param base64ImageString
     * @param isActive
     */
    public Gear(String gearID, String gearName, String description, String type,
                boolean available, double rentalRate, String base64ImageString, boolean isActive) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
        this.base64ImageString = base64ImageString;
        this.isActive = new SimpleBooleanProperty(isActive);
    }



    @Deprecated
    public Gear(String gearID, String gearName, String type, double rentalRate, boolean available, String base64ImageString, boolean isActive) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.type = type;
        this.rentalRate = rentalRate;
        this.available = available;
        this.base64ImageString = base64ImageString;
        this.isActive = new SimpleBooleanProperty(isActive);
    }

    @Deprecated
    public Gear(String gearID, String gearName, String description, String type, boolean available, double rentalRate) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
    }

    public String getGearID() {
        return gearID;
    }

    public void setGearID(String gearID) {
        this.gearID = gearID;
    }

    public String getGearName() {
        return gearName;
    }

    public void setGearName(String gearName) {
        this.gearName = gearName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getRentalRate() {
        return rentalRate;
    }

    public void setRentalRate(double rentalRate) {
        this.rentalRate = rentalRate;
    }

    public String getBase64ImageString() {
        return base64ImageString;
    }

    public void setBase64ImageString(String base64ImageString) {
        this.base64ImageString = base64ImageString;
    }

    public Image getBase64Image() {return base64Image;}

    public void setBase64Image(Image base64Image) {this.base64Image = base64Image;}

    public BooleanProperty selectedProperty() {
        return isSelected;
    }

    public boolean isSelected() {
        return isSelected.get();
    }

    public void setSelected(boolean isSelected) {
        this.isSelected.set(isSelected);
    }

    public BooleanProperty activeProperty() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive.set(active);
    }

    public boolean isActive() {
        return isActive.get();
    }

    public static Image decodeBase64Image(String base64String) {
        if (base64String == null || base64String.isEmpty()) {
            System.err.println("Base64 string is null or empty. Using default image.");
            return new Image("/user/images/null_image.png");
        }
        try {
            byte[] imageBytes = Base64.getDecoder().decode(base64String);
            return new Image(new ByteArrayInputStream(imageBytes));
        } catch (IllegalArgumentException e) {
            System.err.println("Failed to decode Base64 image: " + e.getMessage());
            return new Image("/user/images/null_image.png");
        }
    }

    @Override
    public String toString() {
        return  "\tGear ID: " + gearID + "\n" +
                "\tName: " + gearName + "\n" +
                "\tDescription: " + description + "\n" +
                "\tType: " + type + "\n" +
                "\tAvailable: " + available + "\n" +
                "\tRental Rate (per day): " + rentalRate + "\n" +
                "\tImageString (Base64): " + base64ImageString + "\n" +
                "\tIsActive: " + isActive + "\n";
    }
}
