package at.muaz.mrp.domain;

import java.util.UUID;

public class Favorite {
    private String username;
    private UUID mediaId;


    public String getUsername(){ return username; }
    public void setUsername(String username){ this.username = username; }
    public UUID getMediaId(){ return mediaId; }
    public void setMediaId(UUID mediaId){ this.mediaId = mediaId; }
}