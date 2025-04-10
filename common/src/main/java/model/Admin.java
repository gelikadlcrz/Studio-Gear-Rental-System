package model;

import javafx.scene.image.Image;

import java.io.Serializable;

public class Admin implements Serializable {
    String username;
    String email;
    String password;
    String base64ImageString;
    transient Image adminImage;

    public Admin() {}

    public Admin(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.base64ImageString = null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getBase64ImageString() {
        return base64ImageString;
    }

    public void setBase64ImageString(String base64ImageString) {
        this.base64ImageString = base64ImageString;
    }

    public Image getAdminImage() {return adminImage;}

    public void setAdminImage(Image adminImage) {this.adminImage = adminImage;}

    @Override
    public String toString() {
        String maskedPassword = "*".repeat(password.length() - 3)
                + password.substring(password.length() - 3);

        return "Admin Details:\n" +
                "Username: " + username + "\n" +
                "Email: " + email + "\n" +
                "Password: " + maskedPassword +
                "Image String: " + (base64ImageString.length() >= 10 ? base64ImageString.substring(0, 10) + "..." : base64ImageString);
    }
}
