package model;


import java.io.Serializable;

public class Gear implements Serializable {

    String gearID;
    String gearName;
    String description;
    String type;
    boolean available;
    double rentalRate;

    public Gear() {

    }

    public Gear(String gearID, String gearName, String description, String type, boolean available, double rentalRate) {
        this.gearID = gearID;
        this.gearName = gearName;
        this.description = description;
        this.type = type;
        this.available = available;
        this.rentalRate = rentalRate;
    }

    // Constructor for XML to DOM Parser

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

    @Override
    public String toString() {
        return  "\tGear ID: " + gearID + "\n" +
                "\tName: " + gearName + "\n" +
                "\tDescription: " + description + "\n" +
                "\tType: " + type + "\n" +
                "\tAvailable: " + available + "\n" +
                "\tRental Rate (per day): " + rentalRate + "\n";
    }
}
