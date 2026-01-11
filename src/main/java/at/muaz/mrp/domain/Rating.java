package at.muaz.mrp.domain;

import java.util.UUID;

public class Rating {
    private UUID id;
    private UUID mediaId;
    private String username;
    private int stars; // 1..5
    private String comment;
    private java.time.Instant timestamp;
    private boolean confirmed;


    public UUID getId(){ return id; }
    public void setId(UUID id){ this.id = id; }
    public UUID getMediaId(){ return mediaId; }
    public void setMediaId(UUID mediaId){ this.mediaId = mediaId; }
    public String getUsername(){ return username; }
    public void setUsername(String username){ this.username = username; }
    public int getStars(){ return stars; }
    public void setStars(int stars){ this.stars = stars; }
    public String getComment(){ return comment; }
    public void setComment(String comment){ this.comment = comment; }
    public java.time.Instant getTimestamp(){ return timestamp; }
    public void setTimestamp(java.time.Instant timestamp){ this.timestamp = timestamp; }
    public boolean isConfirmed(){ return confirmed; }
    public void setConfirmed(boolean confirmed){ this.confirmed = confirmed; }
}