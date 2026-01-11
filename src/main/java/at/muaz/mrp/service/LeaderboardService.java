package at.muaz.mrp.service;

import at.muaz.mrp.domain.User;
import at.muaz.mrp.repository.RatingRepository;
import at.muaz.mrp.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class LeaderboardService {
    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;

    public LeaderboardService(UserRepository userRepository, RatingRepository ratingRepository) {
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<User> getLeaderboard() {
        // Get rating counts for each user
        Map<String, Long> userRatingCounts = ratingRepository.getAllRatingCountsByUsername();

        // Create user objects with rating counts
        List<User> leaderboardUsers = userRatingCounts.entrySet().stream()
                .map(entry -> {
                    User user = new User();
                    user.setUsername(entry.getKey());
                    user.setTotalRatings(Math.toIntExact(entry.getValue()));
                    return user;
                })
                .sorted((u1, u2) -> Integer.compare(u2.getTotalRatings(), u1.getTotalRatings()))
                .limit(10) // Top 10 most active users
                .collect(Collectors.toList());

        return leaderboardUsers;
    }
}