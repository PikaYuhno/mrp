package at.muaz.mrp.service;

import at.muaz.mrp.domain.Rating;
import at.muaz.mrp.repository.IRatingLikeRepository;
import at.muaz.mrp.repository.IRatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

// Stub implementation of RatingLikeRepository for testing
class RatingLikeRepositoryStub implements IRatingLikeRepository {
    private boolean likeResult = true;
    private boolean unlikeResult = true;
    private boolean hasUserLikedResult = false;
    private int getLikeCountResult = 0;

    public void setLikeResult(boolean result) {
        this.likeResult = result;
    }

    public void setUnlikeResult(boolean result) {
        this.unlikeResult = result;
    }

    public void setHasUserLikedResult(boolean result) {
        this.hasUserLikedResult = result;
    }

    public void setGetLikeCountResult(int result) {
        this.getLikeCountResult = result;
    }

    @Override
    public boolean likeRating(UUID ratingId, String username) {
        return likeResult;
    }

    @Override
    public boolean unlikeRating(UUID ratingId, String username) {
        return unlikeResult;
    }

    @Override
    public boolean hasUserLikedRating(UUID ratingId, String username) {
        return hasUserLikedResult;
    }

    @Override
    public int getLikeCountForRating(UUID ratingId) {
        return getLikeCountResult;
    }
}

// Stub implementation of RatingRepository for testing
/*class RatingRepositoryStub implements IRatingRepository {
    private Rating findByIdResult = null;
    private Rating findByUserAndMediaResult = null;
    private UUID insertResult = UUID.randomUUID();
    private boolean updateResult = true;
    private boolean deleteResult = true;
    private List<Rating> findByMediaIdResult = new ArrayList<>();
    private List<Rating> findByUsernameResult = new ArrayList<>();
    private Map<String, Long> getAllRatingCountsByUsernameResult = new java.util.HashMap<>();

    public void setFindByIdResult(Rating result) {
        this.findByIdResult = result;
    }

    public void setFindByUserAndMediaResult(Rating result) {
        this.findByUserAndMediaResult = result;
    }

    public void setInsertResult(UUID result) {
        this.insertResult = result;
    }

    @Override
    public UUID insert(Rating rating) {
        return insertResult;
    }

    @Override
    public Rating findById(UUID id) {
        return findByIdResult;
    }

    @Override
    public Rating findByUserAndMedia(String username, UUID mediaId) {
        return findByUserAndMediaResult;
    }

    @Override
    public void update(Rating rating) {
        // No-op for testing
    }

    @Override
    public void delete(UUID id) {
        // No-op for testing
    }

    @Override
    public List<Rating> findByMediaId(UUID mediaId) {
        return findByMediaIdResult;
    }

    @Override
    public List<Rating> findByUsername(String username) {
        return findByUsernameResult;
    }

    @Override
    public Map<String, Long> getAllRatingCountsByUsername() {
        return getAllRatingCountsByUsernameResult;
    }
}
*/
class RatingLikeServiceTest {

    private RatingLikeRepositoryStub ratingLikeRepositoryStub;
    private RatingRepositoryStub ratingRepositoryStub;
    private RatingLikeService ratingLikeService;

    private UUID testRatingId;
    private String testUsername;

    @BeforeEach
    void setUp() {
        ratingLikeRepositoryStub = new RatingLikeRepositoryStub();
        ratingRepositoryStub = new RatingRepositoryStub();
        ratingLikeService = new RatingLikeService(ratingLikeRepositoryStub, ratingRepositoryStub);
        testRatingId = UUID.randomUUID();
        testUsername = "testuser";
    }

    @Test
    void likeRating_RatingNotFound() {
        // Arrange
        ratingRepositoryStub.setFindByIdResult(null); // Rating doesn't exist

        // Act
        Map<String, Object> result = ratingLikeService.likeRating(testRatingId, testUsername);

        // Assert
        assertEquals(404, result.get("status"));
        assertEquals("rating not found", ((Map) result.get("body")).get("error"));
    }

    @Test
    void likeRating_CannotLikeOwnRating() {
        // Arrange
        Rating rating = new Rating();
        rating.setUsername(testUsername); // Same as testUsername
        ratingRepositoryStub.setFindByIdResult(rating);

        // Act
        Map<String, Object> result = ratingLikeService.likeRating(testRatingId, testUsername);

        // Assert
        assertEquals(400, result.get("status"));
        assertEquals("cannot like your own rating", ((Map) result.get("body")).get("error"));
    }

    @Test
    void unlikeRating_Success() {
        // Arrange
        Rating rating = new Rating();
        rating.setUsername("otheruser");
        ratingRepositoryStub.setFindByIdResult(rating);
        ratingLikeRepositoryStub.setHasUserLikedResult(true); // User has liked
        ratingLikeRepositoryStub.setUnlikeResult(true);

        // Act
        Map<String, Object> result = ratingLikeService.unlikeRating(testRatingId, testUsername);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals("rating unliked successfully", ((Map) result.get("body")).get("message"));
    }

    @Test
    void getRatingLikes_Success() {
        // Arrange
        Rating rating = new Rating();
        rating.setUsername("otheruser");
        ratingRepositoryStub.setFindByIdResult(rating);
        ratingLikeRepositoryStub.setGetLikeCountResult(5);

        // Act
        Map<String, Object> result = ratingLikeService.getRatingLikes(testRatingId);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals(testRatingId, ((Map) result.get("body")).get("ratingId"));
        assertEquals(5, ((Map) result.get("body")).get("likes"));
    }

    @Test
    void getUserRatingLikeStatus_Success() {
        // Arrange
        Rating rating = new Rating();
        rating.setUsername("otheruser");
        ratingRepositoryStub.setFindByIdResult(rating);
        ratingLikeRepositoryStub.setHasUserLikedResult(true);

        // Act
        Map<String, Object> result = ratingLikeService.getUserRatingLikeStatus(testRatingId, testUsername);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals(testRatingId, ((Map) result.get("body")).get("ratingId"));
        assertTrue((Boolean) ((Map) result.get("body")).get("hasLiked"));
    }
}