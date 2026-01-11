package at.muaz.mrp.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

public class TokenService {

    // Token lifetime: 6 hours
    private static final long EXPIRATION_MS = 1000L * 60 * 60 * 6;

    /**
     * Load the HMAC key from BASE64 in env var JWT_SECRET.
     * If absent (e.g., in local dev), generate a fresh random key at startup.
     *
     * In production, ALWAYS set JWT_SECRET to a strong Base64-encoded key.
     * Example to generate one:
     *   String b64 = io.jsonwebtoken.io.Encoders.BASE64.encode(Jwts.SIG.HS256.key().build().getEncoded());
     */
    private final SecretKey secretKey = initKey();

    private static SecretKey initKey() {
        String base64 = System.getenv("JWT_SECRET");
        if (base64 != null && !base64.isBlank()) {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64));
        }
        // Dev fallback: random key (tokens won’t remain valid across restarts)
        return Jwts.SIG.HS256.key().build();
    }

    /** Issues a signed JWT with subject=username and an expiration. */
    public String issue(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + EXPIRATION_MS))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    /** Returns the username (subject) if token is valid; otherwise null. */
    public String userFor(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception e) {
            return null; // invalid/expired token
        }
    }
}
