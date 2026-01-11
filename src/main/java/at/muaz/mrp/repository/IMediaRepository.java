package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Media;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface IMediaRepository {
    UUID insert(Media m);
    Media findById(UUID id);
    void update(Media m);
    void delete(UUID id);
    List<Media> search(Map<String, String> filters);
    void updateAverageScore(UUID mediaId);
}