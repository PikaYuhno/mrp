package at.muaz.mrp.service;

import at.muaz.mrp.domain.User;
import at.muaz.mrp.repository.IUserRepository;
import at.muaz.mrp.repository.UserRepository;
import at.muaz.mrp.util.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

// Stub implementation of UserRepository for testing
class UserRepositoryStub implements IUserRepository {
    private boolean createResult = true;
    private boolean verifyResult = true;
    private User profileResult = null;
    private boolean updateResult = true;

    public void setCreateResult(boolean result) {
        this.createResult = result;
    }

    public void setVerifyResult(boolean result) {
        this.verifyResult = result;
    }

    public void setProfileResult(User result) {
        this.profileResult = result;
    }

    public void setUpdateResult(boolean result) {
        this.updateResult = result;
    }


    public boolean create(User u) {
        return createResult;
    }

    public boolean verify(String username, String password) {
        return verifyResult;
    }

    public User profile(String username) {
        return profileResult;
    }

    public boolean update(String username, User updatedUser) {
        return updateResult;
    }
}

// Stub implementation of TokenService for testing
class TokenServiceStub extends TokenService{
    private String tokenToReturn = "stub-token";

    public void setTokenToReturn(String token) {
        this.tokenToReturn = token;
    }

    public String issue(String username) {
        return tokenToReturn;
    }

    public String userFor(String token) {
        return "testuser"; // Always return a fixed user for testing
    }
}



class UserServiceTest {

    private UserRepositoryStub userRepositoryStub;
    private TokenServiceStub tokenServiceStub;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepositoryStub = new UserRepositoryStub();
        tokenServiceStub = new TokenServiceStub();
        userService = new UserService(userRepositoryStub, tokenServiceStub);
    }

    @Test
    void register_Success() {
        // Arrange
        userRepositoryStub.setCreateResult(true);
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");

        // Act
        Map<String, Object> result = userService.register(user);

        // Assert
        assertEquals(201, result.get("status"));
        assertEquals("registered", ((Map) result.get("body")).get("status"));
    }

    @Test
    void register_UserAlreadyExists() {
        // Arrange
        userRepositoryStub.setCreateResult(false);
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");

        // Act
        Map<String, Object> result = userService.register(user);

        // Assert
        assertEquals(409, result.get("status"));
        assertEquals("username exists", ((Map) result.get("body")).get("error"));
    }

    @Test
    void login_Success() {
        // Arrange
        userRepositoryStub.setVerifyResult(true);
        tokenServiceStub.setTokenToReturn("valid-token");
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");

        // Act
        Map<String, Object> result = userService.login(user);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals("valid-token", ((Map) result.get("body")).get("token"));
    }

    @Test
    void login_InvalidCredentials() {
        // Arrange
        userRepositoryStub.setVerifyResult(false);
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("wrongpassword");

        // Act
        Map<String, Object> result = userService.login(user);

        // Assert
        assertEquals(401, result.get("status"));
        assertEquals("invalid credentials", ((Map) result.get("body")).get("error"));
    }


    @Test
    void updateProfile_Success() {
        // Arrange
        User updatedUser = new User();
        updatedUser.setEmail("newemail@example.com");
        userRepositoryStub.setUpdateResult(true);

        // Act
        Map<String, Object> result = userService.updateProfile("testuser", updatedUser);

        // Assert
        assertEquals(200, result.get("status"));
        assertEquals("profile updated successfully", ((Map) result.get("body")).get("message"));
    }
}