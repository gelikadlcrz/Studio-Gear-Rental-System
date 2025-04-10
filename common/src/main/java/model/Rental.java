package model;

import java.io.Serializable;

public class Rental implements Serializable {
    int rentalId;
    String gearId;
    int userId;
    String gearName;
    String pickUpDate;
    String returnDate;
    double rate;
    double totalRate;
    String status;
    String img;

    public Rental(int rentalId, String gearId, int userId, String pickUpDate, String returnDate, double rate, double totalRate, String status, String img, String gearName) {
        this.rentalId = rentalId;
        this.gearId = gearId;
        this.userId = userId;
        this.pickUpDate = pickUpDate;
        this.returnDate = returnDate;
        this.rate = rate;
        this.totalRate = totalRate;
        this.status = status;
        this.img = img;
        this.gearName = gearName;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public String getGearId() {
        return gearId;
    }

    public void setGearId(String gearId) {
        this.gearId = gearId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPickUpDate() {
        return pickUpDate;
    }

    public void setPickUpDate(String pickUpDate) {
        this.pickUpDate = pickUpDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public double getTotalRate() {
        return totalRate;
    }

    public void setTotalRate(double totalRate) {
        this.totalRate = totalRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getGearName() {
        return gearName;
    }

    public void setGearName(String gearName) {
        this.gearName = gearName;
    }
    @Override
    public String toString() {
        return "Rental Details:\n" +
                "Rental ID: " + rentalId + "\n" +
                "Gear ID: " + gearId + "\n" +
                "User ID: " + userId + "\n" +
                "Gear Name: " + gearName + "\n" +
                "Pick-Up Date: " + pickUpDate + "\n" +
                "Return Date: " + returnDate + "\n" +
                "Rate: " + rate + "\n" +
                "Total Rate: " + totalRate + "\n" +
                "Image String: " + (img.length() >= 10 ? img.substring(0, 10) + "..." : img) + "\n" +
                "Status: " + status + "\n";
    }

}
