package com.musicapp.model;

/**
 * Podcast episode implementation of MediaItem.
 */
public class PodcastEpisode extends MediaItem {
    private final String showName;
    private final int episodeNumber;

    public PodcastEpisode(String id, String title, String host, int durationSeconds, String genre,
                          String showName, int episodeNumber) {
        this(id, title, host, durationSeconds, genre, showName, episodeNumber, null);
    }

    public PodcastEpisode(String id, String title, String host, int durationSeconds, String genre,
                          String showName, int episodeNumber, String filePath) {
        super(id, title, host, durationSeconds, genre, filePath);
        this.showName = showName;
        this.episodeNumber = episodeNumber;
    }

    public String getShowName() {
        return showName;
    }

    public int getEpisodeNumber() {
        return episodeNumber;
    }

    @Override
    public String getMediaType() {
        return "PODCAST";
    }

    @Override
    public String getFormattedDetails() {
        return showName + " · Ep. #" + episodeNumber + "  ·  " + getGenre();
    }

    @Override
    public String getPlaybackSummary() {
        return "Streaming Ep. #" + episodeNumber + " of " + showName + " hosted by " + getArtist();
    }
}
