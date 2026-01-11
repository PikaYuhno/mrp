package at.muaz.mrp.service;

import at.muaz.mrp.domain.User;
import at.muaz.mrp.repository.IUserRepository;
import at.muaz.mrp.repository.UserRepository;
import at.muaz.mrp.util.TokenService;

import java.util.Map;

public class UserService {
    private final IUserRepository userRepository;
    private final TokenService tokenService;

    public UserService(IUserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    public Map<String, Object> register(User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Map.of("status", 400, "body", Map.of("error", "username & password required"));
        }

        boolean ok = userRepository.create(user);
        if (!ok) {
            return Map.of("status", 409, "body", Map.of("error", "username exists"));
        }

        return Map.of("status", 201, "body", Map.of("status", "registered"));
    }

    public Map<String, Object> login(User user) {
        if (userRepository.verify(user.getUsername(), user.getPassword())) {
            String token = tokenService.issue(user.getUsername());
            return Map.of("status", 200, "body", Map.of("token", token));
        } else {
            return Map.of("status", 401, "body", Map.of("error", "invalid credentials"));
        }
    }

    public Map<String, Object> getProfile(String pathUser, String authUser) {
        if (!pathUser.equals(authUser)) {
            return Map.of("status", 403, "body", Map.of("error", "forbidden"));
        }

        var profile = userRepository.profile(authUser);
        if (profile == null) {
            return Map.of("status", 404, "body", Map.of("error", "not found"));
        }

        return Map.of("status", 200, "body", profile);
    }

    public Map<String, Object> updateProfile(String username, User updatedUser) {
        if (updatedUser.getEmail() == null && updatedUser.getDisplayName() == null) {
            return Map.of("status", 400, "body", Map.of("error", "at least one field (email or displayName) must be provided"));
        }

        boolean ok = userRepository.update(username, updatedUser);
        if (!ok) {
            return Map.of("status", 404, "body", Map.of("error", "user not found"));
        }

        return Map.of("status", 200, "body", Map.of("message", "profile updated successfully"));
    }
}