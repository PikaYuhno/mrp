package at.muaz.mrp.service;

import at.muaz.mrp.domain.Favorite;
import at.muaz.mrp.domain.Media;
import at.muaz.mrp.domain.Rating;
import at.muaz.mrp.repository.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MediaService {
    private final IMediaRepository mediaRepository;
    private final IUserRepository userRepository;
    private final IRatingRepository ratingRepository;
    private final IFavoriteRepository favoriteRepository;

    public MediaService(IMediaRepository mediaRepository, IUserRepository userRepository,
                       IRatingRepository ratingRepository, IFavoriteRepository favoriteRepository) {
        this.mediaRepository = mediaRepository;
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public Map<String, Object> createMedia(Media media, String creatorUsername) {
        media.setCreatorUsername(creatorUsername);
        var id = mediaRepository.insert(media);
        return Map.of("status", 201, "body", Map.of("id", id));
    }

    public Map<String, Object> getMediaById(UUID id) {
        Media media = mediaRepository.findById(id);
        if (media == null) {
            return Map.of("status", 404, "body", Map.of("error", "not found"));
        }
        return Map.of("status", 200, "body", media);
    }

    public Map<String, Object> updateMedia(UUID id, Media patch, String authUser) {
        Media existing = mediaRepository.findById(id);
        if (existing == null) {
            return Map.of("status", 404, "body", Map.of("error", "not found"));
        }
        if (!existing.getCreatorUsername().equals(authUser)) {
            return Map.of("status", 403, "body", Map.of("error", "only creator may edit"));
        }

        existing.patchFrom(patch);
        mediaRepository.update(existing);
        return Map.of("status", 200, "body", existing);
    }

    public Map<String, Object> deleteMedia(UUID id, String authUser) {
        Media existing = mediaRepository.findById(id);
        if (existing == null) {
            return Map.of("status", 404, "body", Map.of("error", "not found"));
        }
        if (!existing.getCreatorUsername().equals(authUser)) {
            return Map.of("status", 403, "body", Map.of("error", "only creator may delete"));
        }

        mediaRepository.delete(id);
        return Map.of("status", 204, "body", Map.of());
    }

    public Map<String, Object> searchMedia(Map<String, String> filters) {
        List<Media> result = mediaRepository.search(filters);
        return Map.of("status", 200, "body", result);
    }

    // Rating functionality
    public Map<String, Object> rateMedia(UUID mediaId, Rating rating, String username) {
        // Check if media exists
        Media media = mediaRepository.findById(mediaId);
        if (media == null) {
            return Map.of("status", 404, "body", Map.of("error", "media not found"));
        }

        // Check if user already rated this media
        Rating existingRating = ratingRepository.findByUserAndMedia(username, mediaId);
        if (existingRating != null) {
            // Update existing rating
            existingRating.setStars(rating.getStars());
            existingRating.setComment(rating.getComment());
            existingRating.setConfirmed(false); // Reset confirmation status
            ratingRepository.update(existingRating);

            // Recalculate average score
            mediaRepository.updateAverageScore(mediaId);

            return Map.of("status", 200, "body", existingRating);
        } else {
            // Create new rating
            rating.setMediaId(mediaId);
            rating.setUsername(username);
            rating.setConfirmed(false); // New ratings need confirmation
            var ratingId = ratingRepository.insert(rating);

            // Recalculate average score
            mediaRepository.updateAverageScore(mediaId);

            return Map.of("status", 201, "body", Map.of("id", ratingId));
        }
    }

    public Map<String, Object> updateRating(UUID ratingId, Rating patch, String username) {
        Rating existingRating = ratingRepository.findById(ratingId);
        if (existingRating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        if (!existingRating.getUsername().equals(username)) {
            return Map.of("status", 403, "body", Map.of("error", "only rating owner can edit"));
        }

        // Update rating
        if (patch.getStars() > 0) existingRating.setStars(patch.getStars());
        if (patch.getComment() != null) existingRating.setComment(patch.getComment());
        existingRating.setConfirmed(false); // Reset confirmation status
        ratingRepository.update(existingRating);

        // Recalculate average score for the media
        mediaRepository.updateAverageScore(existingRating.getMediaId());

        return Map.of("status", 200, "body", existingRating);
    }

    public Map<String, Object> deleteRating(UUID ratingId, String username) {
        Rating existingRating = ratingRepository.findById(ratingId);
        if (existingRating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }

        if (!existingRating.getUsername().equals(username)) {
            return Map.of("status", 403, "body", Map.of("error", "only rating owner can delete"));
        }

        UUID mediaId = existingRating.getMediaId();
        ratingRepository.delete(ratingId);

        // Recalculate average score for the media
        mediaRepository.updateAverageScore(mediaId);

        return Map.of("status", 204, "body", Map.of());
    }

    // Favorite functionality
    public Map<String, Object> addFavorite(UUID mediaId, String username) {
        Media media = mediaRepository.findById(mediaId);
        if (media == null) {
            return Map.of("status", 404, "body", Map.of("error", "media not found"));
        }

        Favorite favorite = new Favorite();
        favorite.setUsername(username);
        favorite.setMediaId(mediaId);

        boolean success = favoriteRepository.insert(favorite);
        if (!success) {
            return Map.of("status", 409, "body", Map.of("error", "already favorited"));
        }

        return Map.of("status", 201, "body", Map.of("status", "favorited"));
    }

    public Map<String, Object> removeFavorite(UUID mediaId, String username) {
        boolean success = favoriteRepository.delete(username, mediaId);
        if (!success) {
            return Map.of("status", 404, "body", Map.of("error", "favorite not found"));
        }

        return Map.of("status", 204, "body", Map.of());
    }

    // Get user's rating history
    public Map<String, Object> getUserRatings(String username) {
        List<Rating> ratings = ratingRepository.findByUsername(username);
        return Map.of("status", 200, "body", ratings);
    }

    // Get user's favorites
    public Map<String, Object> getUserFavorites(String username) {
        List<Favorite> favorites = favoriteRepository.findByUsername(username);
        return Map.of("status", 200, "body", favorites);
    }

    // Check if user has rated a specific media
    public Map<String, Object> getUserRatingForMedia(UUID mediaId, String username) {
        Rating rating = ratingRepository.findByUserAndMedia(username, mediaId);
        if (rating == null) {
            return Map.of("status", 404, "body", Map.of("error", "rating not found"));
        }
        return Map.of("status", 200, "body", rating);
    }

    // Check if media is favorited by user
    public Map<String, Object> isMediaFavoritedByUser(UUID mediaId, String username) {
        boolean isFavorited = favoriteRepository.exists(username, mediaId);
        return Map.of("status", 200, "body", Map.of("favorited", isFavorited));
    }
}