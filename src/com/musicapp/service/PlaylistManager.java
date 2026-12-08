package com.musicapp.service;

import com.musicapp.model.LiveTrack;
import com.musicapp.model.MediaItem;
import com.musicapp.model.PodcastEpisode;
import com.musicapp.model.Song;
import com.musicapp.model.UserDatasheet;
import com.musicapp.structure.PlaylistStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates playback state, the LIFO history stack, the media library,
 * and user datasheet updates.
 */
public class PlaylistManager {
    private final PlaylistStack<MediaItem> historyStack;
    private final List<MediaItem> library;
    private final UserDatasheet userDatasheet;
    private final DatasheetStorage storage;
    private final AudioPlayerService audioPlayer;
    private MediaItem currentTrack;

    public PlaylistManager() {
        this.historyStack = new PlaylistStack<>();
        this.library = new ArrayList<>();
        this.storage = new DatasheetStorage();
        this.audioPlayer = new AudioPlayerService();
        this.userDatasheet = storage.loadOrCreateDefault();
        seedDefaultLibrary();
    }

    private void seedDefaultLibrary() {
        library.add(new Song("IND-01", "Raga Yaman Lo-Fi", "Aarav Beats (No Credit)", 185, "Indian Lo-Fi", "Royalty-Free India Vol. 1"));
        library.add(new Song("IND-02", "Bansuri & Monsoon", "Prana Audio (CC0)", 215, "Indian Classical", "Acoustic Heritage"));
        library.add(new Song("IND-03", "Jaipur Sunset Sitar", "Swara Collective (Creditless)", 240, "Raga Fusion", "Desert Strings"));
        library.add(new Song("IND-04", "Mumbai Midnight Chai", "Desi Chill (No Copyright)", 198, "Desi Lo-Fi", "Late Night Sessions"));
        library.add(new PodcastEpisode("POD-01", "Hindustani Ragas Explained", "Dr. Meera Rao", 960, "Indian Music", "Swara Stories (CC0)", 12));
        library.add(new LiveTrack("LIV-01", "Varanasi Ghat Morning", "Kashi Ensemble (Creditless)", 310, "Classical Folk", "Dashashwamedh Ghat", 2025));
        library.add(new LiveTrack("LIV-02", "Sufi Acoustic Unplugged", "Noor Collective (No Credit)", 275, "Sufi Folk", "Hauz Khas Studio", 2026));

        // ------------------------------------------------------------------
        // ADD YOUR OWN MUSIC FILES IN CODE HERE:
        // Place .wav / .aiff / .au files in d:\jp\music\ (or any path) and pass the path as the last argument:
        // library.add(new Song("MY-01", "My Custom Song", "My Artist", 210, "Indie", "My Album", "music/my_song.wav"));
        // ------------------------------------------------------------------
        loadLocalMusicFolder();
    }

    /**
     * Automatically loads any .wav, .aiff, or .au files found in the ./music folder.
     */
    private void loadLocalMusicFolder() {
        File musicDir = new File("music");
        if (!musicDir.exists() || !musicDir.isDirectory()) {
            return;
        }
        File[] files = musicDir.listFiles((dir, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".wav") || lower.endsWith(".aiff") || lower.endsWith(".au");
        });
        if (files == null) {
            return;
        }
        int idx = 1;
        for (File file : files) {
            String baseName = file.getName().replaceFirst("\\.[^.]+$", "");
            library.add(new Song("LOC-" + idx++, baseName, "Local Audio File", 180, "Custom", "music/", file.getPath()));
        }
    }

    /**
     * Plays a selected MediaItem: pushes the played track onto the top of the history stack,
     * sets it as current, updates user datasheet stats, and starts audio playback.
     */
    public String play(MediaItem item) {
        if (item == null) {
            return "No track selected.";
        }
        historyStack.push(item);
        currentTrack = item;
        userDatasheet.recordPlayback(item);
        saveDatasheetQuietly();
        audioPlayer.play(item);
        return item.getPlaybackSummary();
    }

    /**
     * Pops the top track from the history stack.
     * If a previous track remains on top, restores and plays it; otherwise stops playback.
     */
    public MediaItem goBackPop() {
        if (historyStack.isEmpty()) {
            return null;
        }
        historyStack.pop();
        if (historyStack.isEmpty()) {
            currentTrack = null;
            audioPlayer.stop();
            return null;
        }
        currentTrack = historyStack.peek();
        audioPlayer.play(currentTrack);
        return currentTrack;
    }

    public boolean togglePause() {
        return audioPlayer.togglePause();
    }

    public void stopAudio() {
        audioPlayer.stop();
    }

    public boolean isAudioPlaying() {
        return audioPlayer.isPlaying();
    }

    public boolean isAudioPaused() {
        return audioPlayer.isPaused();
    }

    /**
     * Peeks at the top of the history stack without removing it.
     */
    public MediaItem peekHistory() {
        if (historyStack.isEmpty()) {
            return null;
        }
        return historyStack.peek();
    }

    public void clearHistory() {
        historyStack.clear();
    }

    /**
     * Searches the history stack from top to bottom for a track matching the query
     * (by title, artist, genre, or media type).
     * Returns the 1-based position from the top (1 = top), or -1 if not found.
     */
    public int searchHistoryTopPosition(String query) {
        if (query == null || query.trim().isEmpty()) {
            return -1;
        }
        String needle = query.trim().toLowerCase();
        return historyStack.searchBy(item -> matchesQuery(item, needle));
    }

    /**
     * Returns all 1-based stack positions matching the query.
     */
    public List<Integer> searchHistoryPositions(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String needle = query.trim().toLowerCase();
        return historyStack.searchAllPositions(item -> matchesQuery(item, needle));
    }

    private boolean matchesQuery(MediaItem item, String needle) {
        return item.getTitle().toLowerCase().contains(needle)
                || item.getArtist().toLowerCase().contains(needle)
                || item.getGenre().toLowerCase().contains(needle)
                || item.getMediaType().toLowerCase().contains(needle);
    }

    public void addLibraryItem(MediaItem item) {
        if (item != null) {
            library.add(item);
        }
    }

    public MediaItem getCurrentTrack() {
        return currentTrack;
    }

    public List<MediaItem> getHistoryTopDown() {
        return historyStack.toListTopDown();
    }

    public int getHistorySize() {
        return historyStack.size();
    }

    public boolean isHistoryEmpty() {
        return historyStack.isEmpty();
    }

    public List<MediaItem> getLibrary() {
        return Collections.unmodifiableList(library);
    }

    public UserDatasheet getUserDatasheet() {
        return userDatasheet;
    }

    public DatasheetStorage getStorage() {
        return storage;
    }

    public void saveDatasheet() throws IOException {
        storage.save(userDatasheet);
    }

    private void saveDatasheetQuietly() {
        try {
            storage.save(userDatasheet);
        } catch (IOException ignored) {
            // Non-fatal in UI flow
        }
    }
}
