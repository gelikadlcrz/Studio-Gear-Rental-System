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
}