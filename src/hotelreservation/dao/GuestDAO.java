package hotelreservation.dao;

import hotelreservation.model.Guest;

import java.sql.SQLException;
import java.util.List;

public interface GuestDAO {

    void addGuest(Guest guest) throws SQLException;

    void updateGuest(Guest guest) throws SQLException;

    void deleteGuest(int guestId) throws SQLException;

    Guest getGuestById(int guestId) throws SQLException;

    List<Guest> getAllGuests() throws SQLException;
}
