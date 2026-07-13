package hotelreservation.dao.impl;

import hotelreservation.dao.StaffDAO;
import hotelreservation.db.DBConnectionManager;
import hotelreservation.model.Staff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StaffDAOImpl implements StaffDAO {

    @Override
    public Staff findByUsername(String username) throws SQLException {
        String sql = "SELECT staff_id, username, password_hash, full_name, role FROM staff WHERE username = ?";
        Connection conn = DBConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Staff staff = new Staff();
                    staff.setStaffId(rs.getInt("staff_id"));
                    staff.setUsername(rs.getString("username"));
                    staff.setPasswordHash(rs.getString("password_hash"));
                    staff.setFullName(rs.getString("full_name"));
                    staff.setRole(rs.getString("role"));
                    return staff;
                }
            }
        }
        return null;
    }
}
