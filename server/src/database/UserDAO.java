package database;

import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public boolean insert(User user) {
        String sql = "INSERT INTO users (id, name, role) VALUES (?, ?, ?)";
        try {
            Connection conn = DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getRole());
            ps.executeUpdate();
            conn.close();
            return true;
        } catch (Exception e) {
            System.out.println("UserDao insert error: " + e.getMessage());
            return false;
        }
    }

    public User findById(String id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try {
            Connection conn = DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = new User(id, rs.getString("name"), rs.getString("role"));
                conn.close();
                return u;
            }
            conn.close();
        } catch (Exception e) {
            System.out.println("UserDao findById error: " + e.getMessage());
        }
        return null;
    }

    public boolean exists(String id) {
        return findById(id) != null;
    }
}