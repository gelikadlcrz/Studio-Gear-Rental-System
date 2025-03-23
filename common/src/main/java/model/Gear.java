package model;

import com.google.gson.annotations.Expose;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Base64;

public class Gear implements Serializable {

    @Expose
    String gearID;
    @Expose
    String gearName;
    @Expose
    String description;
    @Expose
    String type;
    @Expose
    boolean available;
    @Expose
    double rentalRate;
    @Expose
    String image;

    Image base64Image;
    BooleanProperty isActive;
    BooleanProperty isSelected = new SimpleBooleanProperty(false);

    public Gear() {

    }

    public Gear(String gearID, String gearName, String description, String type, boolean available, double rentalRate, String base64ImageString) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
        this.image = base64ImageString;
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
        return image;
    }

    public void setBase64ImageString(String base64ImageString) {
        this.image = base64ImageString;
    }

    public Image getBase64Image() {
        return base64Image;
    }

    public void setBase64Image(Image base64Image) {
        this.base64Image = base64Image;
    }

    public boolean isIsActive() {
        return isActive.get();
    }

    public BooleanProperty isActiveProperty() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive.set(isActive);
    }

    public boolean isIsSelected() {
        return isSelected.get();
    }

    public BooleanProperty isSelectedProperty() {
        return isSelected;
    }

    public void setIsSelected(boolean isSelected) {
        this.isSelected.set(isSelected);
    }

    @Override
    public String toString() {
        return  "\tGear ID: " + gearID + "\n" +
                "\tName: " + gearName + "\n" +
                "\tDescription: " + description + "\n" +
                "\tType: " + type + "\n" +
                "\tAvailable: " + available + "\n" +
                "\tRental Rate (per day): " + rentalRate + "\n" +
                "\tBase64 Image String: " + image.substring(0, 15) + "\n";
    }

    // UTILITY
    public Image decodeBase64Image(String base64String) {
        if (base64String == null || base64String.isEmpty()) {
            System.err.println("Base64 string is null or empty. Using default image.");
            return getDefaultImage();
        }
        try {
            byte[] imageBytes = Base64.getDecoder().decode(base64String);
            return new Image(new ByteArrayInputStream(imageBytes));
        } catch (IllegalArgumentException e) {
            System.err.println("Failed to decode Base64 image: " + e.getMessage());
            return getDefaultImage();
        }
    }

    private static Image getDefaultImage() {
        InputStream input = Gear.class.getResourceAsStream("/com/team04/midproject/client/user/images/null_image.png");

        if (input != null) {
            return new Image(input);
        } else {
            System.err.println("File not found.");
            return null;
        }
    }
}
