package at.muaz.mrp.service;

import at.muaz.mrp.domain.Media;
import at.muaz.mrp.domain.Rating;
import at.muaz.mrp.repository.MediaRepository;
import at.muaz.mrp.repository.RatingRepository;
import at.muaz.mrp.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class RecommendationService {
    private final MediaRepository mediaRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public RecommendationService(MediaRepository mediaRepository, 
                               RatingRepository ratingRepository, 
                               UserRepository userRepository) {
        this.mediaRepository = mediaRepository;
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
    }

    // Get recommendations based on user's rating history and content similarity
    public List<Media> getRecommendations(String username) {
        // Get user's ratings
        List<Rating> userRatings = ratingRepository.findByUsername(username);
        
        if (userRatings.isEmpty()) {
            // If user has no ratings, return popular media
            return getPopularMedia();
        }
        
        // Group user's ratings by genre to find preferred genres
        Map<String, Double> genrePreferences = calculateGenrePreferences(username, userRatings);
        
        // Find media with similar genres that the user hasn't rated yet
        List<Media> allMedia = mediaRepository.search(new HashMap<>()); // Get all media
        List<Media> unratedMedia = allMedia.stream()
                .filter(media -> userRatings.stream()
                        .noneMatch(rating -> rating.getMediaId().equals(media.getId())))
                .collect(Collectors.toList());
        
        // Score media based on genre preferences
        List<ScoredMedia> scoredMedia = unratedMedia.stream()
                .map(media -> new ScoredMedia(media, calculateSimilarityScore(media, genrePreferences)))
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .limit(10) // Return top 10 recommendations
                .collect(Collectors.toList());
        
        return scoredMedia.stream()
                .map(sm -> sm.media)
                .collect(Collectors.toList());
    }
    
    private Map<String, Double> calculateGenrePreferences(String username, List<Rating> userRatings) {
        Map<String, Double> genreScores = new HashMap<>();
        Map<String, Integer> genreCounts = new HashMap<>();
        
        // Get all media to access their genres
        List<Media> allMedia = mediaRepository.search(new HashMap<>());
        Map<UUID, Media> mediaMap = allMedia.stream()
                .collect(Collectors.toMap(Media::getId, m -> m));
        
        for (Rating rating : userRatings) {
            Media media = mediaMap.get(rating.getMediaId());
            if (media != null) {
                for (String genre : media.getGenres()) {
                    genreScores.merge(genre, (double) rating.getStars(), Double::sum);
                    genreCounts.merge(genre, 1, Integer::sum);
                }
            }
        }
        
        // Calculate average score per genre
        Map<String, Double> genrePreferences = new HashMap<>();
        for (String genre : genreScores.keySet()) {
            double avgScore = genreScores.get(genre) / genreCounts.get(genre);
            genrePreferences.put(genre, avgScore);
        }
        
        return genrePreferences;
    }
    
    private double calculateSimilarityScore(Media media, Map<String, Double> genrePreferences) {
        double score = 0.0;
        int genreCount = 0;
        
        for (String genre : media.getGenres()) {
            if (genrePreferences.containsKey(genre)) {
                score += genrePreferences.get(genre);
                genreCount++;
            }
        }
        
        // Normalize by number of matching genres
        return genreCount > 0 ? score / genreCount : 0.0;
    }
    
    private List<Media> getPopularMedia() {
        // For simplicity, return media with the most ratings
        // In a real implementation, you might want to consider average rating as well
        List<Media> allMedia = mediaRepository.search(new HashMap<>());
        
        return allMedia.stream()
                .sorted((a, b) -> {
                    // Sort by average score (descending) then by rating count (descending)
                    Double avgA = a.getAverageScore();
                    Double avgB = b.getAverageScore();
                    
                    if (avgA == null && avgB == null) return 0;
                    if (avgA == null) return 1;
                    if (avgB == null) return -1;
                    
                    int scoreComparison = avgB.compareTo(avgA); // Descending order
                    if (scoreComparison != 0) return scoreComparison;
                    
                    // If average scores are equal, sort by number of ratings
                    List<Rating> ratingsA = ratingRepository.findByMediaId(a.getId());
                    List<Rating> ratingsB = ratingRepository.findByMediaId(b.getId());
                    return Integer.compare(ratingsB.size(), ratingsA.size()); // Descending order
                })
                .limit(10)
                .collect(Collectors.toList());
    }
    
    // Helper class to hold media with its calculated score
    private static class ScoredMedia {
        final Media media;
        final double score;
        
        ScoredMedia(Media media, double score) {
            this.media = media;
            this.score = score;
        }
    }
}