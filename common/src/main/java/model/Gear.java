package model;

import com.google.gson.annotations.Expose;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.Base64;

// TODO cleanup, refactored to make image working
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
    @Expose
    boolean active;

    // TODO Find way to implement these fields outside this reference class as it leads to serialization issues on the client side
    transient Image decodedImageString;
    transient BooleanProperty isActive = new SimpleBooleanProperty(true);
    transient BooleanProperty isSelected = new SimpleBooleanProperty(false);

    public Gear() {

    }

    public Gear(String gearID, String gearName, String description, String type, boolean available, double rentalRate, boolean active) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
        this.active = active;
        setIsActive(active);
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

    public String getImageString() {
        return image;
    }

    public void setImageString(String imageString) {
        this.image = imageString;
    }

    public Image getDecodedImageString() {
        return decodeBase64Image(getImageString());
    }

    public void setImage(Image image) {this.decodedImageString = image;}

    public boolean getActive() {
        return active;
    }

    public void setActive(boolean active) {this.active = active;}

    public void setIsActive(boolean active) {
        this.isActive.set(active);
    }

    public BooleanProperty getIsActive() {
        return isActive;
    }

    public boolean isSelected() {return isSelected.get();}

    public void setSelected(boolean selected) {isSelected.set(selected);}

    public BooleanProperty isSelectedProperty() {return isSelected;}

    @Override
    public String toString() {
        return "Gear Details:\n" +
                "Gear ID: " + gearID + "\n" +
                "Name: " + gearName + "\n" +
                "Description: " + description + "\n" +
                "Type: " + type + "\n" +
                "Available: " + available + "\n" +
                "Rental Rate (per day): " + rentalRate + "\n" +
                "Image String: " + (image.length() >= 10 ? image.substring(0, 10) + "..." : image) + "\n" +
                "Active State: " + active;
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
