package hotelreservation.dao.impl;

import hotelreservation.dao.GuestDAO;
import hotelreservation.db.DBConnectionManager;
import hotelreservation.model.Guest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GuestDAOImpl implements GuestDAO {

    @Override
    public void addGuest(Guest guest) throws SQLException {
        String sql = "INSERT INTO guests (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    guest.setGuestId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public void updateGuest(Guest guest) throws SQLException {
        String sql = "UPDATE guests SET first_name = ?, last_name = ?, email = ?, phone = ? WHERE guest_id = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.setInt(5, guest.getGuestId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteGuest(int guestId) throws SQLException {
        String sql = "DELETE FROM guests WHERE guest_id = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ps.executeUpdate();
        }
    }

    @Override
    public Guest getGuestById(int guestId) throws SQLException {
        String sql = "SELECT guest_id, first_name, last_name, email, phone FROM guests WHERE guest_id = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Guest> getAllGuests() throws SQLException {
        List<Guest> guests = new ArrayList<>();
        String sql = "SELECT guest_id, first_name, last_name, email, phone FROM guests ORDER BY last_name, first_name";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                guests.add(mapRow(rs));
            }
        }
        return guests;
    }

    private Guest mapRow(ResultSet rs) throws SQLException {
        Guest guest = new Guest();
        guest.setGuestId(rs.getInt("guest_id"));
        guest.setFirstName(rs.getString("first_name"));
        guest.setLastName(rs.getString("last_name"));
        guest.setEmail(rs.getString("email"));
        guest.setPhone(rs.getString("phone"));
        return guest;
    }
}
