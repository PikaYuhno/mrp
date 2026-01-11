package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Media;

import java.sql.*;
import java.util.*;

public class MediaRepository implements IMediaRepository{
    private final Database db;

    public MediaRepository(Database db) {
        this.db = db;
    }

    public UUID insert(Media m) {
        String sql = """
                INSERT INTO media (title, description, media_type, release_year, genres, age_restriction, creator_username)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTitle());
            ps.setString(2, m.getDescription());
            ps.setString(3, m.getMediaType());
            ps.setInt(4, m.getReleaseYear());
            ps.setArray(5, c.createArrayOf("text", m.getGenres().toArray()));
            ps.setInt(6, m.getAgeRestriction());
            ps.setString(7, m.getCreatorUsername());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return (UUID) rs.getObject("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Media findById(UUID id) {
        String sql = """
                SELECT m.id, m.title, m.description, m.media_type, m.release_year, m.genres, m.age_restriction, m.creator_username,
                       (SELECT AVG(stars) FROM ratings WHERE media_id = m.id AND confirmed = true) AS average_score
                FROM media m WHERE m.id = ?
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapWithAverageScore(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Media m) {
        String sql = """
                UPDATE media SET title=?, description=?, media_type=?, release_year=?, genres=?, age_restriction=?
                WHERE id=?
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTitle());
            ps.setString(2, m.getDescription());
            ps.setString(3, m.getMediaType());
            ps.setInt(4, m.getReleaseYear());
            ps.setArray(5, c.createArrayOf("text", m.getGenres().toArray()));
            ps.setInt(6, m.getAgeRestriction());
            ps.setObject(7, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(UUID id) {
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM media WHERE id=?")) {
            ps.setObject(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Media> search(Map<String, String> f) {
        StringBuilder sb = new StringBuilder("""
                SELECT m.id, m.title, m.description, m.media_type, m.release_year, m.genres, m.age_restriction, m.creator_username,
                       (SELECT AVG(stars) FROM ratings WHERE media_id = m.id AND confirmed = true) AS average_score
                FROM media m WHERE 1=1
                """);
        List<Object> args = new ArrayList<>();
        if (f.containsKey("title")) {
            sb.append(" AND LOWER(m.title) LIKE LOWER(?)");
            args.add("%" + f.get("title") + "%");
        }
        if (f.containsKey("genre")) {
            sb.append(" AND ? = ANY(m.genres)");
            args.add(f.get("genre"));
        }
        if (f.containsKey("type")) {
            sb.append(" AND m.media_type = ?");
            args.add(f.get("type"));
        }
        if (f.containsKey("year")) {
            sb.append(" AND m.release_year = ?");
            args.add(Integer.parseInt(f.get("year")));
        }
        if (f.containsKey("age")) {
            sb.append(" AND m.age_restriction <= ?");
            args.add(Integer.parseInt(f.get("age")));
        }
        if (f.containsKey("sort")) {
            switch (f.get("sort")) {
                case "title" -> sb.append(" ORDER BY m.title");
                case "year" -> sb.append(" ORDER BY m.release_year");
                case "score" -> sb.append(" ORDER BY average_score DESC NULLS LAST");
            }
        }
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Media> list = new ArrayList<>();
                while (rs.next()) list.add(mapWithAverageScore(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Media mapWithAverageScore(ResultSet rs) throws SQLException {
        Media m = new Media();
        m.setId((UUID) rs.getObject("id"));
        m.setTitle(rs.getString("title"));
        m.setDescription(rs.getString("description"));
        m.setMediaType(rs.getString("media_type"));
        m.setReleaseYear(rs.getInt("release_year"));
        var g = rs.getArray("genres");
        m.setGenres(g == null ? List.of() : List.of((String[]) g.getArray()));
        m.setAgeRestriction(rs.getInt("age_restriction"));
        m.setCreatorUsername(rs.getString("creator_username"));
        double avgScore = rs.getDouble("average_score");
        // Check if the value is null (which would return 0.0 from getDouble)
        if (rs.wasNull()) {
            m.setAverageScore(null);
        } else {
            m.setAverageScore(avgScore);
        }
        // Note: ratings are not loaded here for performance reasons
        return m;
    }

    // Method to recalculate and update average score for a media
    public void updateAverageScore(UUID mediaId) {
        String sql = """
                UPDATE media
                SET average_score = (
                    SELECT AVG(stars)
                    FROM ratings
                    WHERE media_id = ? AND confirmed = true
                )
                WHERE id = ?
                """;
        try (Connection c = db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, mediaId);
            ps.setObject(2, mediaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}