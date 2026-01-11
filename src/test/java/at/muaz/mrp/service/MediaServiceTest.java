package at.muaz.mrp.service;

import at.muaz.mrp.domain.Favorite;
import at.muaz.mrp.domain.Media;
import at.muaz.mrp.domain.Rating;
import at.muaz.mrp.repository.IMediaRepository;
import at.muaz.mrp.repository.IRatingRepository;
import at.muaz.mrp.repository.IUserRepository;
import at.muaz.mrp.repository.IFavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

// Stub implementation of MediaRepository for testing
class MediaRepositoryStub implements IMediaRepository {
    private UUID insertResult = UUID.randomUUID();
    private Media findByIdResult = null;
    private boolean updateResult = true;
    private boolean deleteResult = true;
    private List<Media> searchResult = new ArrayList<>();
    private boolean updateAverageScoreResult = true;

    public void setInsertResult(UUID result) {
        this.insertResult = result;
    }

    public void setFindByIdResult(Media result) {
        this.findByIdResult = result;
    }

    public void setSearchResult(List<Media> result) {
        this.searchResult = result;
    }

    @Override
    public UUID insert(Media m) {
        return insertResult;
    }

    @Override
    public Media findById(UUID id) {
        return findByIdResult;
    }

    @Override
    public void update(Media m) {
        // No-op for testing
    }

    @Override
    public void delete(UUID id) {
        // No-op for testing
    }

    @Override
    public List<Media> search(Map<String, String> filters) {
        return searchResult;
    }

    @Override
    public void updateAverageScore(UUID mediaId) {
        // No-op for testing
    }
}

// Stub implementation of UserRepository for testing
/*class UserRepositoryStub implements IUserRepository {
    private boolean createResult = true;
    private boolean verifyResult = true;
    private at.muaz.mrp.domain.User profileResult = null;
    private boolean updateResult = true;

    public void setCreateResult(boolean result) {
        this.createResult = result;
    }

    public void setVerifyResult(boolean result) {
        this.verifyResult = result;
    }

    public void setProfileResult(at.muaz.mrp.domain.User result) {
        this.profileResult = result;
    }

    public void setUpdateResult(boolean result) {
        this.updateResult = result;
    }

    @Override
    public boolean create(at.muaz.mrp.domain.User u) {
        return createResult;
    }

    @Override
    public boolean verify(String username, String password) {
        return verifyResult;
    }

    @Override
    public at.muaz.mrp.domain.User profile(String username) {
        return profileResult;
    }

    @Override
    public boolean update(String username, at.muaz.mrp.domain.User updatedUser) {
        return updateResult;
    }
}*/

// Stub implementation of RatingRepository for testing
class RatingRepositoryStub implements IRatingRepository {
    private UUID insertResult = UUID.randomUUID();
    private Rating findByIdResult = null;
    private Rating findByUserAndMediaResult = null;
    private boolean updateResult = true;
    private boolean deleteResult = true;
    private List<Rating> findByMediaIdResult = new ArrayList<>();
    private List<Rating> findByUsernameResult = new ArrayList<>();
    private Map<String, Long> getAllRatingCountsByUsernameResult = new HashMap<>();

    public void setInsertResult(UUID result) {
        this.insertResult = result;
    }

    public void setFindByIdResult(Rating result) {
        this.findByIdResult = result;
    }

    public void setFindByUserAndMediaResult(Rating result) {
        this.findByUserAndMediaResult = result;
    }

    public void setFindByUsernameResult(List<Rating> result) {
        this.findByUsernameResult = result;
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

// Stub implementation of FavoriteRepository for testing
class FavoriteRepositoryStub implements IFavoriteRepository {
    private boolean insertResult = true;
    private boolean deleteResult = true;
    private boolean existsResult = false;
    private List<Favorite> findByUsernameResult = new ArrayList<>();
    private List<Favorite> findByMediaIdResult = new ArrayList<>();

    public void setInsertResult(boolean result) {
        this.insertResult = result;
    }

    public void setExistsResult(boolean result) {
        this.existsResult = result;
    }

    public void setFindByUsernameResult(List<Favorite> result) {
        this.findByUsernameResult = result;
    }

    @Override
    public boolean insert(Favorite favorite) {
        return insertResult;
    }

    @Override
    public boolean delete(String username, UUID mediaId) {
        return deleteResult;
    }

    @Override
    public boolean exists(String username, UUID mediaId) {
        return existsResult;
    }

    @Override
    public List<Favorite> findByUsername(String username) {
        return findByUsernameResult;
    }

    @Override
    public List<Favorite> findByMediaId(UUID mediaId) {
        return findByMediaIdResult;
    }
}

class MediaServiceTest {

    private MediaRepositoryStub mediaRepositoryStub;
    private UserRepositoryStub userRepositoryStub;
    private RatingRepositoryStub ratingRepositoryStub;
    private FavoriteRepositoryStub favoriteRepositoryStub;
    private MediaService mediaService;

    private String testUsername = "testuser";

    @BeforeEach
    void setUp() {
        mediaRepositoryStub = new MediaRepositoryStub();
        userRepositoryStub = new UserRepositoryStub();
        ratingRepositoryStub = new RatingRepositoryStub();
        favoriteRepositoryStub = new FavoriteRepositoryStub();
        mediaService = new MediaService(mediaRepositoryStub, userRepositoryStub, ratingRepositoryStub, favoriteRepositoryStub);
    }

    @Test
    void createMedia_Success() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        mediaRepositoryStub.setInsertResult(expectedId);
        Media media = new Media();
        media.setTitle("Test Movie");
        media.setMediaType("movie");
        media.setReleaseYear(2023);
        media.setAgeRestriction(13);

        // Act
        Map<String, Object> result = mediaService.createMedia(media, testUsername);

        // Assert
        assertEquals(201, result.get("status"));
        assertEquals(expectedId, ((Map) result.get("body")).get("id"));
    }

    @Test
    void getMediaById_Exists() {
        // Arrange
        UUID mediaId = UUID.randomUUID();
        Media expectedMedia = new Media();
        expectedMedia.setId(mediaId);
        expectedMedia.setTitle("Test Movie");
        mediaRepositoryStub.setFindByIdResult(expectedMedia);

        // Act
        Map<String, Object> result = mediaService.getMediaById(mediaId);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals(expectedMedia, result.get("body"));
    }

    @Test
    void getMediaById_NotFound() {
        // Arrange
        UUID mediaId = UUID.randomUUID();
        mediaRepositoryStub.setFindByIdResult(null);  // Simulate not found

        // Act
        Map<String, Object> result = mediaService.getMediaById(mediaId);

        // Assert
        assertEquals(404, result.get("status"));
        assertEquals("not found", ((Map) result.get("body")).get("error"));
    }

    @Test
    void rateMedia_Success() {
        // Arrange
        UUID mediaId = UUID.randomUUID();
        Rating rating = new Rating();
        rating.setStars(5);
        rating.setComment("Great movie!");
        Media existingMedia = new Media();
        existingMedia.setId(mediaId);
        mediaRepositoryStub.setFindByIdResult(existingMedia);
        UUID expectedRatingId = UUID.randomUUID();
        ratingRepositoryStub.setInsertResult(expectedRatingId);

        // Act
        Map<String, Object> result = mediaService.rateMedia(mediaId, rating, testUsername);

        // Assert
        assertEquals(201, result.get("status"));
        assertEquals(expectedRatingId, ((Map) result.get("body")).get("id"));
    }

    @Test
    void addFavorite_Success() {
        // Arrange
        UUID mediaId = UUID.randomUUID();
        Media existingMedia = new Media();
        existingMedia.setId(mediaId);
        mediaRepositoryStub.setFindByIdResult(existingMedia);
        favoriteRepositoryStub.setInsertResult(true);

        // Act
        Map<String, Object> result = mediaService.addFavorite(mediaId, testUsername);

        // Assert
        assertEquals(201, result.get("status"));
        assertEquals("favorited", ((Map) result.get("body")).get("status"));
    }

    @Test
    void addFavorite_MediaNotFound() {
        // Arrange
        UUID mediaId = UUID.randomUUID();
        mediaRepositoryStub.setFindByIdResult(null);  // Media doesn't exist

        // Act
        Map<String, Object> result = mediaService.addFavorite(mediaId, testUsername);

        // Assert
        assertEquals(404, result.get("status"));
        assertEquals("media not found", ((Map) result.get("body")).get("error"));
    }

    @Test
    void getUserRatings_Success() {
        // Arrange
        List<Rating> expectedRatings = new ArrayList<>();
        Rating rating = new Rating();
        rating.setUsername(testUsername);
        expectedRatings.add(rating);
        ratingRepositoryStub.setFindByUsernameResult(expectedRatings);

        // Act
        Map<String, Object> result = mediaService.getUserRatings(testUsername);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals(expectedRatings, result.get("body"));
    }
}