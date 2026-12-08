package com.musicapp.model;

/**
 * Abstract base class representing any playable media item.
 * Demonstrates runtime polymorphism through subclasses (Song, PodcastEpisode, LiveTrack).
 */
public abstract class MediaItem {
    private final String id;
    private final String title;
    private final String artist;
    private final int durationSeconds;
    private final String genre;
    private final String filePath;

    protected MediaItem(String id, String title, String artist, int durationSeconds, String genre) {
        this(id, title, artist, durationSeconds, genre, null);
    }

    protected MediaItem(String id, String title, String artist, int durationSeconds, String genre, String filePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
        this.genre = genre;
        this.filePath = (filePath == null || filePath.trim().isEmpty()) ? null : filePath.trim();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public String getGenre() {
        return genre;
    }

    public String getFilePath() {
        return filePath;
    }

    public boolean hasAudioFile() {
        return filePath != null;
    }

    public String getFormattedDuration() {
        int mins = durationSeconds / 60;
        int secs = durationSeconds % 60;
        return String.format("%d:%02d", mins, secs);
    }

    /** Polymorphic media category label (e.g., SONG, PODCAST, LIVE). */
    public abstract String getMediaType();

    /** Polymorphic subtitle/metadata line specific to the media subtype. */
    public abstract String getFormattedDetails();

    /** Polymorphic playback description used in status logs and now-playing views. */
    public abstract String getPlaybackSummary();

    @Override
    public String toString() {
        return String.format("[%s] %s — %s (%s)", getMediaType(), title, artist, getFormattedDuration());
    }
}
