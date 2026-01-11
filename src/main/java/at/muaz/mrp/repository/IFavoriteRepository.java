package at.muaz.mrp.repository;

import at.muaz.mrp.domain.Favorite;

import java.util.List;
import java.util.UUID;

public interface IFavoriteRepository {
    boolean insert(Favorite favorite);
    boolean delete(String username, UUID mediaId);
    boolean exists(String username, UUID mediaId);
    List<Favorite> findByUsername(String username);
    List<Favorite> findByMediaId(UUID mediaId);
}