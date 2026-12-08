package com.musicapp.model;

/**
 * Studio song implementation of MediaItem.
 */
public class Song extends MediaItem {
    private final String album;

    public Song(String id, String title, String artist, int durationSeconds, String genre, String album) {
        this(id, title, artist, durationSeconds, genre, album, null);
    }

    public Song(String id, String title, String artist, int durationSeconds, String genre, String album, String filePath) {
        super(id, title, artist, durationSeconds, genre, filePath);
        this.album = album;
    }

    public String getAlbum() {
        return album;
    }

    @Override
    public String getMediaType() {
        return "SONG";
    }

    @Override
    public String getFormattedDetails() {
        return "Album: " + album + "  ·  " + getGenre();
    }

    @Override
    public String getPlaybackSummary() {
        return "Playing track \"" + getTitle() + "\" from album \"" + album + "\" by " + getArtist();
    }
}
