package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Favorite;

import java.sql.*;
import java.util.*;

public class FavoriteRepository implements IFavoriteRepository{
    private final Database db;

    public FavoriteRepository(Database db) {
        this.db = db;
    }

    public boolean insert(Favorite favorite) {
        String sql = """
                INSERT INTO favorites (username, media_id)
                VALUES (?, ?)
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, favorite.getUsername());
            ps.setObject(2, favorite.getMediaId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false; // already exists, etc.
        }
    }

    public boolean delete(String username, UUID mediaId) {
        String sql = "DELETE FROM favorites WHERE username = ? AND media_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setObject(2, mediaId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean exists(String username, UUID mediaId) {
        String sql = "SELECT 1 FROM favorites WHERE username = ? AND media_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setObject(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Favorite> findByUsername(String username) {
        String sql = "SELECT username, media_id FROM favorites WHERE username = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                List<Favorite> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Favorite> findByMediaId(UUID mediaId) {
        String sql = "SELECT username, media_id FROM favorites WHERE media_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Favorite> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Favorite map(ResultSet rs) throws SQLException {
        Favorite f = new Favorite();
        f.setUsername(rs.getString("username"));
        f.setMediaId((UUID) rs.getObject("media_id"));
        return f;
    }
}