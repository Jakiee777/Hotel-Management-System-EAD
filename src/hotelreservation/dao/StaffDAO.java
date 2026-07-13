package hotelreservation.dao;

import hotelreservation.model.Staff;

import java.sql.SQLException;

public interface StaffDAO {

    Staff findByUsername(String username) throws SQLException;
}
