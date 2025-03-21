package model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.util.Base64;

public class Gear implements Serializable {

    String gearID;
    String gearName;
    String description;
    String type;
    boolean available;
    double rentalRate;
    String base64ImageString;
    Image base64Image;
    BooleanProperty isActive;

    BooleanProperty isSelected = new SimpleBooleanProperty(false);

    public Gear(String gearID, String gearName, String description, String type, boolean available,
                double rentalRate, String base64ImageString, BooleanProperty isActive) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
        this.base64ImageString = base64ImageString;
        this.isActive = isActive;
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

    public Image getBase64Image() {
        return base64Image;
    }

    public void setBase64Image(Image base64Image) {
        this.base64Image = base64Image;
    }

    public boolean getIsActive() {
        return isActive.get();
    }

    public BooleanProperty getActiveProperty() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive.set(isActive);
    }

    public boolean getIsSelected() {
        return isSelected.get();
    }

    public BooleanProperty getSelectedProperty() {
        return isSelected;
    }

    public void setIsSelected(boolean isSelected) {
        this.isSelected.set(isSelected);
    }

    @Override
    public String toString() {
        return "Gear{" +
                "gearID='" + gearID + '\'' +
                ", gearName='" + gearName + '\'' +
                ", description='" + description + '\'' +
                ", type='" + type + '\'' +
                ", available=" + available +
                ", rentalRate=" + rentalRate +
                ", image=" + base64ImageString.substring(0, 10) + // Display first 10 characters of the base64 img string only
                ", isActive=" + isActive +
                '}';
    }
}
