package com.musicapp.model;

/**
 * User Datasheet (User Info) storing profile details and live listening metrics.
 */
public class UserDatasheet {
    private String userId;
    private String fullName;
    private String email;
    private String subscriptionTier;
    private String favoriteGenre;
    private int totalTracksPlayed;
    private int totalListeningSeconds;

    public UserDatasheet(String userId, String fullName, String email,
                         String subscriptionTier, String favoriteGenre,
                         int totalTracksPlayed, int totalListeningSeconds) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.subscriptionTier = subscriptionTier;
        this.favoriteGenre = favoriteGenre;
        this.totalTracksPlayed = totalTracksPlayed;
        this.totalListeningSeconds = totalListeningSeconds;
    }

    public static UserDatasheet createDefault() {
        return new UserDatasheet(
                "USR-1042",
                "Aarav Mehta",
                "aarav.mehta@example.com",
                "Premium",
                "Indie Electronic",
                0,
                0
        );
    }

    public void recordPlayback(MediaItem item) {
        if (item != null) {
            totalTracksPlayed++;
            totalListeningSeconds += item.getDurationSeconds();
        }
    }

    public String getFormattedListeningTime() {
        int hours = totalListeningSeconds / 3600;
        int minutes = (totalListeningSeconds % 3600) / 60;
        int seconds = totalListeningSeconds % 60;
        if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes, seconds);
        }
        return String.format("%dm %ds", minutes, seconds);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubscriptionTier() {
        return subscriptionTier;
    }

    public void setSubscriptionTier(String subscriptionTier) {
        this.subscriptionTier = subscriptionTier;
    }

    public String getFavoriteGenre() {
        return favoriteGenre;
    }

    public void setFavoriteGenre(String favoriteGenre) {
        this.favoriteGenre = favoriteGenre;
    }

    public int getTotalTracksPlayed() {
        return totalTracksPlayed;
    }

    public void setTotalTracksPlayed(int totalTracksPlayed) {
        this.totalTracksPlayed = totalTracksPlayed;
    }

    public int getTotalListeningSeconds() {
        return totalListeningSeconds;
    }

    public void setTotalListeningSeconds(int totalListeningSeconds) {
        this.totalListeningSeconds = totalListeningSeconds;
    }
}
