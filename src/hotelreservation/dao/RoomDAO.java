package hotelreservation.dao;

import hotelreservation.model.Room;

import java.sql.SQLException;
import java.util.List;

public interface RoomDAO {

    void addRoom(Room room) throws SQLException;

    void updateRoom(Room room) throws SQLException;

    void deleteRoom(String roomNumber) throws SQLException;

    Room getRoomByNumber(String roomNumber) throws SQLException;

    List<Room> getAllRooms() throws SQLException;

    List<Room> getAvailableRooms() throws SQLException;

    void updateRoomStatus(String roomNumber, String status) throws SQLException;

    int countTotalRooms() throws SQLException;

    int countAvailableRooms() throws SQLException;
}
