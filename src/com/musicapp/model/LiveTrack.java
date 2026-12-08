package com.musicapp.model;

/**
 * Live concert recording implementation of MediaItem.
 */
public class LiveTrack extends MediaItem {
    private final String venue;
    private final int recordedYear;

    public LiveTrack(String id, String title, String artist, int durationSeconds, String genre,
                     String venue, int recordedYear) {
        this(id, title, artist, durationSeconds, genre, venue, recordedYear, null);
    }

    public LiveTrack(String id, String title, String artist, int durationSeconds, String genre,
                     String venue, int recordedYear, String filePath) {
        super(id, title, artist, durationSeconds, genre, filePath);
        this.venue = venue;
        this.recordedYear = recordedYear;
    }

    public String getVenue() {
        return venue;
    }

    public int getRecordedYear() {
        return recordedYear;
    }

    @Override
    public String getMediaType() {
        return "LIVE";
    }

    @Override
    public String getFormattedDetails() {
        return "Live at " + venue + " (" + recordedYear + ")  ·  " + getGenre();
    }

    @Override
    public String getPlaybackSummary() {
        return "Listening to live performance \"" + getTitle() + "\" at " + venue + " (" + recordedYear + ")";
    }
}
