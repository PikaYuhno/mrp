package at.muaz.mrp.service;

import at.muaz.mrp.repository.IRatingLikeRepository;
import at.muaz.mrp.repository.IRatingRepository;
import at.muaz.mrp.repository.RatingLikeRepository;
import at.muaz.mrp.repository.RatingRepository;

import java.util.Map;
import java.util.UUID;

public class RatingLikeService {
    private final IRatingLikeRepository ratingLikeRepository;
    private final IRatingRepository ratingRepository;

    public RatingLikeService(IRatingLikeRepository ratingLikeRepository, IRatingRepository ratingRepository) {
        this.ratingLikeRepository = ratingLikeRepository;
        this.ratingRepository = ratingRepository;
    }

    public Map<String, Object> likeRating(UUID ratingId, String username) {
        // Check if the rating exists
        var rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        // Check if the user is trying to like their own rating
        if (rating.getUsername().equals(username)) {
            return Map.of("status", 400, "body", Map.of("error", "cannot like your own rating"));
        }

        // Check if the user has already liked this rating
        if (ratingLikeRepository.hasUserLikedRating(ratingId, username)) {
            return Map.of("status", 409, "body", Map.of("error", "rating already liked"));
        }

        boolean success = ratingLikeRepository.likeRating(ratingId, username);
        if (!success) {
            return Map.of("status", 500, "body", Map.of("error", "failed to like rating"));
        }

        return Map.of("status", 200, "body", Map.of("message", "rating liked successfully"));
    }

    public Map<String, Object> unlikeRating(UUID ratingId, String username) {
        // Check if the rating exists
        var rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        // Check if the user has liked this rating
        if (!ratingLikeRepository.hasUserLikedRating(ratingId, username)) {
            return Map.of("status", 400, "body", Map.of("error", "rating not liked"));
        }

        boolean success = ratingLikeRepository.unlikeRating(ratingId, username);
        if (!success) {
            return Map.of("status", 500, "body", Map.of("error", "failed to unlike rating"));
        }

        return Map.of("status", 200, "body", Map.of("message", "rating unliked successfully"));
    }

    public Map<String, Object> getRatingLikes(UUID ratingId) {
        // Check if the rating exists
        var rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        int likeCount = ratingLikeRepository.getLikeCountForRating(ratingId);
        return Map.of("status", 200, "body", Map.of("ratingId", ratingId, "likes", likeCount));
    }

    public Map<String, Object> getUserRatingLikeStatus(UUID ratingId, String username) {
        // Check if the rating exists
        var rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        boolean hasLiked = ratingLikeRepository.hasUserLikedRating(ratingId, username);
        return Map.of("status", 200, "body", Map.of("ratingId", ratingId, "hasLiked", hasLiked));
    }
}