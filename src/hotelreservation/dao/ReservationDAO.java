package hotelreservation.dao;

import hotelreservation.model.Reservation;

import java.sql.SQLException;
import java.util.List;

public interface ReservationDAO {

    void createBooking(Reservation reservation) throws SQLException;

    void updateReservation(Reservation reservation) throws SQLException;

    void deleteReservation(int reservationId) throws SQLException;

    List<Reservation> getAllReservations() throws SQLException;

    int countActiveReservations() throws SQLException;
}
