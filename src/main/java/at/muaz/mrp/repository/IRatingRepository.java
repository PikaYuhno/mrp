package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Rating;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface IRatingRepository {
    UUID insert(Rating rating);
    Rating findById(UUID id);
    Rating findByUserAndMedia(String username, UUID mediaId);
    void update(Rating rating);
    void delete(UUID id);
    List<Rating> findByMediaId(UUID mediaId);
    List<Rating> findByUsername(String username);
    Map<String, Long> getAllRatingCountsByUsername();
}