package hotelreservation.dao.impl;

import hotelreservation.dao.ReservationDAO;
import hotelreservation.db.DBConnectionManager;
import hotelreservation.model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAOImpl implements ReservationDAO {

    @Override
    public void createBooking(Reservation reservation) throws SQLException {
        String insertSql = "INSERT INTO reservations "
                + "(guest_id, room_number, check_in_date, check_out_date, total_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String updateRoomSql = "UPDATE rooms SET status = 'Booked' WHERE room_number = ?";

        Connection conn = DBConnectionManager.getInstance().getConnection();
        boolean originalAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, reservation.getGuestId());
                insertStmt.setString(2, reservation.getRoomNumber());
                insertStmt.setDate(3, java.sql.Date.valueOf(reservation.getCheckInDate()));
                insertStmt.setDate(4, java.sql.Date.valueOf(reservation.getCheckOutDate()));
                insertStmt.setBigDecimal(5, reservation.getTotalAmount());
                insertStmt.setString(6, reservation.getStatus() == null ? "Active" : reservation.getStatus());
                insertStmt.executeUpdate();

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        reservation.setReservationId(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateRoomSql)) {
                updateStmt.setString(1, reservation.getRoomNumber());
                updateStmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
    }

    @Override
    public void updateReservation(Reservation reservation) throws SQLException {
        String sql = "UPDATE reservations SET check_in_date = ?, check_out_date = ?, total_amount = ?, status = ? "
                + "WHERE reservation_id = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(reservation.getCheckInDate()));
            ps.setDate(2, java.sql.Date.valueOf(reservation.getCheckOutDate()));
            ps.setBigDecimal(3, reservation.getTotalAmount());
            ps.setString(4, reservation.getStatus());
            ps.setInt(5, reservation.getReservationId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteReservation(int reservationId) throws SQLException {
        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT r.reservation_id, r.guest_id, r.room_number, r.check_in_date, r.check_out_date, "
                + "r.total_amount, r.status, CONCAT(g.first_name, ' ', g.last_name) AS guest_name, rm.room_type "
                + "FROM reservations r "
                + "INNER JOIN guests g ON r.guest_id = g.guest_id "
                + "INNER JOIN rooms rm ON r.room_number = rm.room_number "
                + "ORDER BY r.reservation_id DESC";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reservation res = new Reservation();
                res.setReservationId(rs.getInt("reservation_id"));
                res.setGuestId(rs.getInt("guest_id"));
                res.setRoomNumber(rs.getString("room_number"));
                res.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
                res.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
                res.setTotalAmount(rs.getBigDecimal("total_amount"));
                res.setStatus(rs.getString("status"));
                res.setGuestName(rs.getString("guest_name"));
                res.setRoomType(rs.getString("room_type"));
                list.add(res);
            }
        }
        return list;
    }

    @Override
    public int countActiveReservations() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status = 'Active'";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
