package at.muaz.mrp.repository;

import java.sql.*;
import java.util.UUID;

public class RatingLikeRepository implements IRatingLikeRepository{
    private final Database db;

    public RatingLikeRepository(Database db) {
        this.db = db;
    }

    public boolean likeRating(UUID ratingId, String username) {
        String sql = "INSERT INTO rating_likes (rating_id, username) VALUES (?, ?)";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, ratingId);
            ps.setString(2, username);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean unlikeRating(UUID ratingId, String username) {
        String sql = "DELETE FROM rating_likes WHERE rating_id = ? AND username = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, ratingId);
            ps.setString(2, username);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hasUserLikedRating(UUID ratingId, String username) {
        String sql = "SELECT 1 FROM rating_likes WHERE rating_id = ? AND username = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, ratingId);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getLikeCountForRating(UUID ratingId) {
        String sql = "SELECT COUNT(*) FROM rating_likes WHERE rating_id = ?";
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, ratingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}