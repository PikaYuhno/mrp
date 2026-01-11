package at.muaz.mrp.repository;


import at.muaz.mrp.domain.User;
import java.sql.*;


public class UserRepository implements IUserRepository{
    private final Database db;


    public UserRepository(Database db){ this.db = db; }


    public boolean create(User u) {
        String sql = """
INSERT INTO users (username, password_hash)
VALUES (?, crypt(?, gen_salt('bf')))
""";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false; // duplicate username, etc.
        }
    }


    public boolean verify(String username, String password){
        String sql = "SELECT password_hash = crypt(?, password_hash) FROM users WHERE username = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, password);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getBoolean(1); }
        } catch (SQLException ignored) {}
        return false;
    }


    public User profile(String username){
        String sql = """
SELECT username, email, display_name,
(SELECT COUNT(*) FROM ratings r WHERE r.username = u.username) AS total_ratings
FROM users u WHERE username = ?
""";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setDisplayName(rs.getString("display_name"));
                u.setTotalRatings(rs.getInt("total_ratings"));
                return u;
            }
        } catch (SQLException e) { return null; }
    }


    public boolean update(String username, User updatedUser) {
        StringBuilder sql = new StringBuilder("UPDATE users SET ");
        boolean hasUpdates = false;

        if (updatedUser.getEmail() != null) {
            sql.append("email = ?, ");
            hasUpdates = true;
        }
        if (updatedUser.getDisplayName() != null) {
            sql.append("display_name = ?, ");
            hasUpdates = true;
        }

        if (!hasUpdates) {
            return false; // No fields to update
        }

        // Remove the trailing comma and space
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE username = ?");

        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (updatedUser.getEmail() != null) {
                ps.setString(paramIndex++, updatedUser.getEmail());
            }
            if (updatedUser.getDisplayName() != null) {
                ps.setString(paramIndex++, updatedUser.getDisplayName());
            }

            ps.setString(paramIndex, username);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}