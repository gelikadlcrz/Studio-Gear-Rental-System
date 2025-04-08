package com.team04.midproject.client.admin.controller;

import com.team04.midproject.client.admin.model.AdminModel;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import model.Gear;
import service.AdminService;

import java.io.IOException;

public class SwitchButton extends StackPane {
    private final Rectangle coloredPart = new Rectangle(40, 20, Color.rgb(36, 36, 36));
    private final Button button = new Button();
    private final Circle circle = new Circle(10);
    private final Rectangle background = new Rectangle(40, 20, Color.rgb(102, 102, 120));

    String buttonStyleOff = "-fx-background-color: #e8e8e8; -fx-background-radius: 10;";
    String buttonStyleOn = "-fx-background-color: #e8e8e8; -fx-background-radius: 10;";

    private boolean state; // Current state of the switch
    private final Gear gear; // The associated Gear object
    private final AdminService adminService; // Reference to AdminService for updating the server
    private final Runnable onToggle; // Callback to be called after toggling

    /**
     * Initializes the visual components of the switch button.
     *
     * @param gear the Gear object associated with this switch
     * @param adminService the AdminModel instance to update the gear status
     * @param onToggle the callback to be executed after toggling
     */
    public SwitchButton(Gear gear, AdminService adminService, Runnable onToggle) {
        this.gear = gear;
        this.adminService = adminService;
        this.onToggle = onToggle;
        init(); // Initialize the UI components
        setInitialState(gear.getActive());

        // Set the click event handler
        button.setOnMouseClicked(event -> toggleSwitch(gear));
    }

    /**
     * Initializes the visual components of the switch button.
     */
    private void init() {
        background.setArcWidth(20);
        background.setArcHeight(20);

        getChildren().addAll(background, coloredPart, button);
        setMinSize(40, 20);
        setMaxSize(40, 20);
        coloredPart.setArcHeight(coloredPart.getHeight());
        coloredPart.setArcWidth(coloredPart.getHeight());
        coloredPart.setVisible(false); // Initially hidden

        // Set button properties
        button.setShape(circle);
        button.setStyle(buttonStyleOff);
        button.setMaxSize(15, 15);
        button.setMinSize(15, 15);
        button.setFocusTraversable(false);
        setAlignment(button, Pos.CENTER_LEFT);
    }

    /**
     * Sets the initial state of the switch button.
     *
     * @param initialState the initial state to set (true for on, false for off)
     */
    void setInitialState(boolean initialState) {
        state = initialState;
        if (state) {
            button.setStyle(buttonStyleOn);
            coloredPart.setVisible(true);
            setAlignment(button, Pos.CENTER_RIGHT); // Align to the right
        } else {
            button.setStyle(buttonStyleOff);
            coloredPart.setVisible(false);
            setAlignment(button, Pos.CENTER_LEFT); // Align to the left
        }
    }

    /**
     * Toggles the state of the switch button between on and off.
     */
    private void toggleSwitch(Gear gear) {
        state = !state; // Toggle the state
        setInitialState(state); // Update the visual state
        gear.setActive(state); // Set the new active status
        try {
            adminService.markAsActive(new AdminModel(adminService), gear); // Call the method to update the status on the server
            System.out.println(gear.getGearName() + " active status updated to " + gear.getActive());
        } catch (IOException ioe) {
            AdminViewController.showErrorDialog("IO Error", ioe.getMessage() + " Please try again later.");
        }

        if (onToggle != null) {
            onToggle.run(); // Execute the callback
        }
    }
}
