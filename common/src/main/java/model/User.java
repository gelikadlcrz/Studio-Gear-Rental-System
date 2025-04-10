package model;

import java.io.Serializable;

public class User implements Serializable {

    int userID;
    String firstName;
    String lastName;
    String email;
    String password;
    String homeAddress;
    int phoneNumber;
    String profileImg;


    public User() {

    }

    public User(int userID, String firstName, String lastName, String email,
                String password, String homeAddress, int phoneNumber) {
        this.userID = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.homeAddress = homeAddress;
        this.phoneNumber = phoneNumber;
        this.profileImg = null;

    }

    public User(int userID) {
        this.userID = userID;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(int phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getProfileImg() {
        return profileImg;
    }

    public void setProfileImg(String profileImg) {
        this.profileImg = profileImg;
    }

    @Override
    public String toString() {
        return "User Details:\n" +
                "User ID: " + userID + "\n" +
                "First Name: " + firstName + "\n" +
                "Last Name: " + lastName + "\n" +
                "Email: " + email + "\n" +
                "Home Address: " + homeAddress + "\n" +
                "Phone Number: " + phoneNumber +
                "Image String: " + (profileImg.length() >= 10 ? profileImg.substring(0, 10) + "..." : profileImg) + "\n";

    }

}

