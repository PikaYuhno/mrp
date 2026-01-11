package at.muaz.mrp.domain;


public class User {
    private String username;
    private String password; // write-only for register/login payloads
    private String email;
    private String displayName;
    private Integer totalRatings;


    public String getUsername(){ return username; }
    public void setUsername(String username){ this.username = username; }


    public String getPassword(){ return password; }
    public void setPassword(String password){ this.password = password; }


    public String getEmail(){ return email; }
    public void setEmail(String email){ this.email = email; }


    public String getDisplayName(){ return displayName; }
    public void setDisplayName(String displayName){ this.displayName = displayName; }


    public Integer getTotalRatings(){ return totalRatings; }
    public void setTotalRatings(Integer totalRatings){ this.totalRatings = totalRatings; }
}