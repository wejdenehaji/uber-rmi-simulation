package database;

import model.Ride;

import java.sql.*;
import java.util.ArrayList;


public class RideDAO {


    public boolean insert(Ride ride) {
        String sql = "INSERT INTO rides "
                + "(ride_id, passenger_id, passenger_name, from_location, to_location, "
                + " price, min_price, status, driver_name) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ride.getRideId());
            ps.setString(2, ride.getPassengerId());
            ps.setString(3, ride.getPassengerName());
            ps.setString(4, ride.getFrom());
            ps.setString(5, ride.getTo());
            ps.setDouble(6, ride.getPrice());
            ps.setDouble(7, ride.getMinPrice());
            ps.setString(8, ride.getStatus());
            ps.setString(9, ride.getDriverName());
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("[DAO] insert error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(String rideId, String status, String driverName) {
        String sql = "UPDATE rides SET status = ?, driver_name = ? WHERE ride_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, driverName);
            ps.setString(3, rideId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("[DAO] updateStatus error: " + e.getMessage());
            return false;
        }
    }


    public boolean updatePrice(String rideId, double newPrice) {
        String sql = "UPDATE rides SET price = ? WHERE ride_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newPrice);
            ps.setString(2, rideId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("[DAO] updatePrice error: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Ride> getAllRides() {
        String sql = "SELECT * FROM rides ORDER BY ride_id DESC";
        ArrayList<Ride> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(buildRide(rs));

        } catch (Exception e) {
            System.err.println("[DAO] getAllRides error: " + e.getMessage());
        }
        return list;
    }

    public ArrayList<Ride> getRidesByPassenger(String passengerId) {
        String sql = "SELECT * FROM rides WHERE passenger_id = ? ORDER BY ride_id DESC";
        ArrayList<Ride> list = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(buildRide(rs));
            }

        } catch (Exception e) {
            System.err.println("[DAO] getRidesByPassenger error: " + e.getMessage());
        }
        return list;
    }

    private Ride buildRide(ResultSet rs) throws SQLException {
        Ride r = new Ride(
                rs.getString("ride_id"),
                rs.getString("passenger_id"),
                rs.getString("passenger_name"),
                rs.getString("from_location"),
                rs.getString("to_location"),
                rs.getDouble("price"),
                rs.getDouble("min_price")
        );
        r.setStatus(rs.getString("status"));
        r.setDriverName(rs.getString("driver_name"));
        return r;
    }
}