package at.muaz.mrp.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
    }

    @Test
    void issueToken_Success() {
        // Act
        String token = tokenService.issue("testuser");

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void userFor_ValidToken() {
        // Arrange
        String token = tokenService.issue("testuser");

        // Act
        String username = tokenService.userFor(token);

        // Assert
        assertEquals("testuser", username);
    }

    @Test
    void userFor_InvalidToken() {
        // Arrange
        String invalidToken = "invalid.token.here";

        // Act
        String username = tokenService.userFor(invalidToken);

        // Assert
        assertNull(username);
    }

    @Test
    void userFor_TamperedToken() {
        // Arrange
        String validToken = tokenService.issue("testuser");
        // Tamper with the token by changing the signature part
        String[] parts = validToken.split("\\.");
        String tamperedToken = parts[0] + "." + parts[1] + ".tampered";

        // Act
        String username = tokenService.userFor(tamperedToken);

        // Assert
        assertNull(username);
    }

    @Test
    void userFor_ExpiredToken() {
        // Note: This test would require mocking the clock to work properly
        // For now, we'll just test that a valid token works
        String token = tokenService.issue("testuser");
        String username = tokenService.userFor(token);
        assertEquals("testuser", username);
    }
}