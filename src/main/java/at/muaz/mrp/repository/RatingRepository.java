package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Rating;

import java.sql.*;
import java.util.*;

public class RatingRepository implements IRatingRepository{
    private final Database db;

    public RatingRepository(Database db) {
        this.db = db;
    }

    public UUID insert(Rating rating) {
        String sql = """
                INSERT INTO ratings (media_id, username, stars, comment, confirmed)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, rating.getMediaId());
            ps.setString(2, rating.getUsername());
            ps.setInt(3, rating.getStars());
            ps.setString(4, rating.getComment());
            ps.setBoolean(5, rating.isConfirmed());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return (UUID) rs.getObject("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Rating findById(UUID id) {
        String sql = "SELECT id, media_id, username, stars, comment, timestamp, confirmed FROM ratings WHERE id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Rating findByUserAndMedia(String username, UUID mediaId) {
        String sql = "SELECT id, media_id, username, stars, comment, timestamp, confirmed FROM ratings WHERE username = ? AND media_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setObject(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Rating rating) {
        String sql = """
                UPDATE ratings SET stars=?, comment=?, confirmed=?
                WHERE id=?
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rating.getStars());
            ps.setString(2, rating.getComment());
            ps.setBoolean(3, rating.isConfirmed());
            ps.setObject(4, rating.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(UUID id) {
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM ratings WHERE id=?")) {
            ps.setObject(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Rating> findByMediaId(UUID mediaId) {
        String sql = "SELECT id, media_id, username, stars, comment, timestamp, confirmed FROM ratings WHERE media_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Rating> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Rating> findByUsername(String username) {
        String sql = "SELECT id, media_id, username, stars, comment, timestamp, confirmed FROM ratings WHERE username = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                List<Rating> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Rating map(ResultSet rs) throws SQLException {
        Rating r = new Rating();
        r.setId((UUID) rs.getObject("id"));
        r.setMediaId((UUID) rs.getObject("media_id"));
        r.setUsername(rs.getString("username"));
        r.setStars(rs.getInt("stars"));
        r.setComment(rs.getString("comment"));
        r.setTimestamp(rs.getTimestamp("timestamp").toInstant());
        r.setConfirmed(rs.getBoolean("confirmed"));
        return r;
    }

    public Map<String, Long> getAllRatingCountsByUsername() {
        String sql = "SELECT username, COUNT(*) as rating_count FROM ratings GROUP BY username ORDER BY rating_count DESC";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Long> ratingCounts = new HashMap<>();
                while (rs.next()) {
                    ratingCounts.put(rs.getString("username"), rs.getLong("rating_count"));
                }
                return ratingCounts;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}