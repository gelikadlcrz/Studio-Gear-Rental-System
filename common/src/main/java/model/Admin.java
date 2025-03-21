package model;

import javafx.scene.image.Image;
import java.io.Serializable;

public class Admin implements Serializable {
    int adminID;
    String username;
    String password;
    boolean isLoggedIn;
    String base64ImageString;
    Image base64Image;

    public Admin() {}

    public Admin(int adminID, String username, String password) {
        this.adminID = adminID;
        this.username = username;
        this.password = password;
    }

    public Admin(int adminID) {
        this.adminID = adminID;
    }

    public int getAdminID() {
        return adminID;
    }

    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean getIsLoggedIn() {
        return isLoggedIn;
    }

    public void setIsLoggedIn(boolean isLoggedIn) { this.isLoggedIn = isLoggedIn; }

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

    public String toString(String adminID, String username, String password, boolean isLoggedIn) {
        String maskedPassword = "*".repeat(password.length() - 3)
                + password.substring(password.length() - 3);

        return "Admin{" +
                "\nAdmin ID: " + adminID +
                "\nUsername: " + username +
                "\nPassword: " + maskedPassword +
                "\nLogged In: " + isLoggedIn +
                "\nAvatar: " + base64ImageString.substring(0, 10) +
                "\n}";
    }
}
