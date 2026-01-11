package at.muaz.mrp.repository;

import java.util.UUID;

public interface IRatingLikeRepository {
    boolean likeRating(UUID ratingId, String username);
    boolean unlikeRating(UUID ratingId, String username);
    boolean hasUserLikedRating(UUID ratingId, String username);
    int getLikeCountForRating(UUID ratingId);
}