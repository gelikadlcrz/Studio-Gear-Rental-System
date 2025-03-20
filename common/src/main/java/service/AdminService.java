package service;

import javafx.collections.ObservableList;
import model.Gear;
import model.Rental;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Methods responsible for admin client functionalities
 * e.g. - Adding, editing, and deleting a gear listing,
 *      - Marking a gear listing as available,
 *      - Managing user rentals (accepting, cancelling, and marking as finished)
 *      - Admin login
 */
public interface AdminService {

    String loginAdmin(String username, String password);

    ObservableList<Gear> fetchGearData() throws IOException, ClassNotFoundException;

    // String addGear(Document document);

    // void updateGear(Gear currentGear) throws IOException;

    void deleteGears(List<String> gearIds) throws IOException;

    // ArrayList<Rental> fetchRentalData() throws IOException, ClassNotFoundException;

    // void editRentalStatus(int rentalId, String status) throws IOException, ClassNotFoundException;

    // void sendRentalData(ArrayList<Rental> rentalList) throws IOException;

    void updateActiveStatus(Gear gear) throws IOException;
}
