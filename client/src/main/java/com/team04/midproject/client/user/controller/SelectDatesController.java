package com.team04.midproject.client.user.controller;

import com.team04.midproject.client.user.model.UserModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.Gear;
import model.Rental;
import model.User;


import java.io.IOException;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SelectDatesController {

    @FXML
    private DatePicker rentalStartDate;

    @FXML
    private DatePicker rentalDueDate;

    private String gearId;
    private String gearName;
    private double rentalRate;
    private LocalDate selectedStartDate;
    private LocalDate selectedDropOffDate;
    private LocalDate hoveredDropOffDate;

    private List<Rental> blockedRentals;
    private Gear selectedGear;
    private int userId;
    private String img;

    UserModel userModel = new UserModel();

    public SelectDatesController() throws RemoteException {
    }

    public void setSelectedGear(Gear gear) {
        this.selectedGear = gear;
        this.gearId = selectedGear.getGearID();
        this.gearName = selectedGear.getGearName();
        this.rentalRate = selectedGear.getRentalRate();
        this.img = selectedGear.getImage();

        // Initialize blockedRentals here after gearId is set
        ArrayList<Rental> rentals;
        try {
            rentals = userModel.getRentalRecords();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        blockedRentals = rentals.stream()
                .filter(rental -> rental.getGearId().equals(gearId) && !rental.getStatus().equalsIgnoreCase("Cancelled"))
                .collect(Collectors.toList());

        // Initialize date pickers after setting blocked dates
        initializeDatePickers();
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    private void initializeDatePickers() {
        rentalStartDate.setDayCellFactory(getStartDateCellFactory(LocalDate.now()));
        rentalStartDate.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate != null) {
                selectedStartDate = newDate;
                selectedDropOffDate = null;
                rentalDueDate.setValue(null);
                rentalDueDate.setDayCellFactory(getDropOffDateCellFactory());
            }
        });
        rentalDueDate.setDayCellFactory(getDropOffDateCellFactory());
    }

    private Callback<DatePicker, DateCell> getStartDateCellFactory(LocalDate minDate) {
        return datePicker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(minDate) || isDateBlocked(date));
            }
        };
    }

    private Callback<DatePicker, DateCell> getDropOffDateCellFactory() {
        return datePicker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                boolean isDisabled = empty || selectedStartDate == null
                        || date.isBefore(selectedStartDate.plusDays(1))
                        || isDateBlocked(date);
                setDisable(isDisabled);

                if (selectedStartDate != null) {
                    if (date.equals(selectedStartDate)) {
                        setStyle("-fx-background-color: #ffcc00; -fx-text-fill: black;");
                    } else if (selectedDropOffDate != null
                            && !date.isBefore(selectedStartDate)
                            && !date.isAfter(selectedDropOffDate)) {
                        setStyle("-fx-background-color: #66ccff; -fx-text-fill: white;");
                    } else if (hoveredDropOffDate != null
                            && !date.isBefore(selectedStartDate)
                            && !date.isAfter(hoveredDropOffDate)) {
                        setStyle("-fx-background-color: #99ddff; -fx-text-fill: black;");
                    }
                }

                setOnMouseClicked(event -> {
                    if (!isDisabled) {
                        selectedDropOffDate = date;
                        rentalDueDate.setValue(date);
                        hoveredDropOffDate = date;
                        // Do NOT reset the cell factory here to prevent recursion
                    }
                });
            }
        };
    }

    private boolean isDateBlocked(LocalDate date) {
        return blockedRentals.stream().anyMatch(rental -> {
            LocalDate rentalStart = LocalDate.parse(rental.getPickUpDate());
            LocalDate rentalEnd = LocalDate.parse(rental.getReturnDate());
            return !date.isBefore(rentalStart) && !date.isAfter(rentalEnd);
        });
    }

    @FXML
    private void confirmBooking(ActionEvent event) throws IOException, ClassNotFoundException {
        LocalDate startDateValue = rentalStartDate.getValue();
        LocalDate dueDateValue = rentalDueDate.getValue();

        if (startDateValue == null || dueDateValue == null) {
            showAlert("Error", "Please select both pick-up and drop-off dates.");
            return;
        }

        if (startDateValue.isAfter(dueDateValue)) {
            showAlert("Error", "Pick-up date must be before drop-off date.");
            return;
        }

        // Check for overlapping rentals
        boolean isOverlapping = blockedRentals.stream().anyMatch(rental -> {
            LocalDate existingStart = LocalDate.parse(rental.getPickUpDate());
            LocalDate existingEnd = LocalDate.parse(rental.getReturnDate());
            return !startDateValue.isAfter(existingEnd) && !dueDateValue.isBefore(existingStart);
        });

        if (isOverlapping) {
            showAlert("Error", "Selected dates overlap with an existing rental.");
            return;
        }

        double totalRate = startDateValue.until(dueDateValue).getDays() * rentalRate;

        Rental newRental = new Rental(
                generateRentalId(), gearId, userId,
                startDateValue.toString(), dueDateValue.toString(),
                rentalRate, totalRate, "Pending", img, gearName
        );
        userModel.addRentalRecord(newRental);
        showAlert("Success", "Rental created successfully!");
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();
    }

    private int generateRentalId() {
        return (int) System.currentTimeMillis();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }}

