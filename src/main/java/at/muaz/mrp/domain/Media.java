package at.muaz.mrp.domain;

import java.util.*;

public class Media {
    private UUID id;
    private String title;
    private String description;
    private String mediaType; // movie|series|game
    private int releaseYear;
    private List<String> genres = new ArrayList<>();
    private int ageRestriction;
    private String creatorUsername;
    private Double averageScore; // Calculated average of all ratings
    private List<Rating> ratings = new ArrayList<>(); // List of all ratings for this media


    public UUID getId(){ return id; }
    public void setId(UUID id){ this.id = id; }
    public String getTitle(){ return title; }
    public void setTitle(String title){ this.title = title; }
    public String getDescription(){ return description; }
    public void setDescription(String description){ this.description = description; }
    public String getMediaType(){ return mediaType; }
    public void setMediaType(String mediaType){ this.mediaType = mediaType; }
    public int getReleaseYear(){ return releaseYear; }
    public void setReleaseYear(int releaseYear){ this.releaseYear = releaseYear; }
    public List<String> getGenres(){ return genres; }
    public void setGenres(List<String> genres){ this.genres = genres; }
    public int getAgeRestriction(){ return ageRestriction; }
    public void setAgeRestriction(int ageRestriction){ this.ageRestriction = ageRestriction; }
    public String getCreatorUsername(){ return creatorUsername; }
    public void setCreatorUsername(String creatorUsername){ this.creatorUsername = creatorUsername; }
    public Double getAverageScore() { return averageScore; }
    public void setAverageScore(Double averageScore) { this.averageScore = averageScore; }
    public List<Rating> getRatings() { return ratings; }
    public void setRatings(List<Rating> ratings) { this.ratings = ratings; }


    public void patchFrom(Media other){
        if (other.title != null) this.title = other.title;
        if (other.description != null) this.description = other.description;
        if (other.mediaType != null) this.mediaType = other.mediaType;
        if (other.releaseYear != 0) this.releaseYear = other.releaseYear;
        if (other.genres != null && !other.genres.isEmpty()) this.genres = other.genres;
        if (other.ageRestriction != 0) this.ageRestriction = other.ageRestriction;
    }

    // Calculate average score from the ratings list
    public void calculateAverageScore() {
        if (ratings == null || ratings.isEmpty()) {
            this.averageScore = null;
            return;
        }

        // Only consider confirmed ratings
        List<Rating> confirmedRatings = ratings.stream()
                .filter(Rating::isConfirmed)
                .toList();

        if (confirmedRatings.isEmpty()) {
            this.averageScore = null;
            return;
        }

        double sum = confirmedRatings.stream()
                .mapToInt(Rating::getStars)
                .sum();

        this.averageScore = sum / confirmedRatings.size();
    }
}