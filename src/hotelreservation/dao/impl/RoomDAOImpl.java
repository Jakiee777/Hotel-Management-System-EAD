package hotelreservation.dao.impl;

import hotelreservation.dao.RoomDAO;
import hotelreservation.db.DBConnectionManager;
import hotelreservation.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAOImpl implements RoomDAO {

    @Override
    public void addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getRoomType());
            ps.setBigDecimal(3, room.getPricePerNight());
            ps.setString(4, room.getStatus());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateRoom(Room room) throws SQLException {
        String sql = "UPDATE rooms SET room_type = ?, price_per_night = ?, status = ? WHERE room_number = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomType());
            ps.setBigDecimal(2, room.getPricePerNight());
            ps.setString(3, room.getStatus());
            ps.setString(4, room.getRoomNumber());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteRoom(String roomNumber) throws SQLException {
        String sql = "DELETE FROM rooms WHERE room_number = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.executeUpdate();
        }
    }

    @Override
    public Room getRoomByNumber(String roomNumber) throws SQLException {
        String sql = "SELECT room_number, room_type, price_per_night, status FROM rooms WHERE room_number = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Room> getAllRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT room_number, room_type, price_per_night, status FROM rooms ORDER BY room_number";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        }
        return rooms;
    }

    @Override
    public List<Room> getAvailableRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT room_number, room_type, price_per_night, status FROM rooms "
                + "WHERE status = 'Available' ORDER BY room_number";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        }
        return rooms;
    }

    @Override
    public void updateRoomStatus(String roomNumber, String status) throws SQLException {
        String sql = "UPDATE rooms SET status = ? WHERE room_number = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, roomNumber);
            ps.executeUpdate();
        }
    }

    @Override
    public int countTotalRooms() throws SQLException {
        String sql = "SELECT COUNT(*) FROM rooms";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public int countAvailableRooms() throws SQLException {
        String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'Available'";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(rs.getString("room_type"));
        room.setPricePerNight(rs.getBigDecimal("price_per_night"));
        room.setStatus(rs.getString("status"));
        return room;
    }
}
