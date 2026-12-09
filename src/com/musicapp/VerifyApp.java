package com.musicapp;

import com.musicapp.model.LiveTrack;
import com.musicapp.model.MediaItem;
import com.musicapp.model.PodcastEpisode;
import com.musicapp.model.Song;
import com.musicapp.model.UserDatasheet;
import com.musicapp.service.DatasheetStorage;
import com.musicapp.service.EmailJsService;
import com.musicapp.service.PlaylistManager;
import com.musicapp.structure.PlaylistStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Headless verification suite for PlaylistStack, polymorphism, and UserDatasheet persistence.
 */
public class VerifyApp {
    public static void main(String[] args) throws Exception {
        // 1. Verify custom LIFO PlaylistStack
        PlaylistStack<MediaItem> stack = new PlaylistStack<>();
        assertTrue(stack.isEmpty(), "Stack should start empty");

        MediaItem song = new Song("T1", "Song One", "Artist A", 180, "Pop", "Album X");
        MediaItem podcast = new PodcastEpisode("P1", "Ep One", "Host B", 900, "Tech", "Show Y", 5);
        MediaItem live = new LiveTrack("L1", "Live One", "Band C", 300, "Rock", "Wembley", 1985);

        stack.push(song);
        stack.push(podcast);
        stack.push(live);

        assertTrue(stack.size() == 3, "Stack size should be 3");
        assertTrue(stack.peek() == live, "Peek should return LiveTrack (LIFO top)");

        List<MediaItem> topDown = stack.toListTopDown();
        assertTrue(topDown.get(0) == live && topDown.get(2) == song, "Top-down order must match LIFO");

        // Stack search (1-based position from top, -1 if absent)
        assertTrue(stack.search(live) == 1, "Top item search should return 1");
        assertTrue(stack.search(podcast) == 2, "Middle item search should return 2");
        assertTrue(stack.search(song) == 3, "Bottom item search should return 3");
        assertTrue(stack.search(new Song("X", "Missing", "None", 10, "Pop", "None")) == -1, "Missing item should return -1");

        // 2. Verify Polymorphism
        assertTrue("LIVE".equals(stack.pop().getMediaType()), "Popped item should be LIVE");
        assertTrue("PODCAST".equals(stack.pop().getMediaType()), "Popped item should be PODCAST");
        assertTrue("SONG".equals(stack.pop().getMediaType()), "Popped item should be SONG");
        assertTrue(stack.isEmpty(), "Stack should be empty after 3 pops");

        // 3. Verify PlaylistManager & UserDatasheet CSV persistence
        Path tempCsv = Files.createTempFile("user_datasheet_test_", ".csv");
        DatasheetStorage storage = new DatasheetStorage(tempCsv);
        UserDatasheet sheet = new UserDatasheet("USR-99", "Test User", "test@example.com", "Student", "Jazz", 0, 0);
        sheet.recordPlayback(song);
        storage.save(sheet);

        UserDatasheet loaded = storage.loadOrCreateDefault();
        assertTrue("USR-99".equals(loaded.getUserId()), "User ID should persist");
        assertTrue(loaded.getTotalTracksPlayed() == 1, "Tracks played should persist");
        assertTrue(loaded.getTotalListeningSeconds() == 180, "Listening seconds should persist");
        Files.deleteIfExists(tempCsv);

        MediaItem customFileSong = new Song("MY-1", "Custom Wav", "Me", 120, "Indie", "My Album", "music/sample.wav");
        assertTrue(customFileSong.hasAudioFile(), "Song with filePath should report hasAudioFile() == true");
        assertTrue(!song.hasAudioFile(), "Song without filePath should report hasAudioFile() == false");

        PlaylistManager manager = new PlaylistManager();
        manager.play(song);
        assertTrue(manager.getHistorySize() == 1, "Playing 1st track should immediately push it onto history stack");
        assertTrue(manager.peekHistory() == song, "History top should be 1st song");

        manager.play(podcast);
        assertTrue(manager.getHistorySize() == 2, "Playing 2nd track should push it onto history stack");
        assertTrue(manager.peekHistory() == podcast, "History top should be 2nd track (podcast)");
        assertTrue(manager.searchHistoryTopPosition("Podcast") == 1, "Podcast should be at #1");
        assertTrue(manager.searchHistoryTopPosition("Song One") == 2, "Song One should be at #2");
        assertTrue(manager.searchHistoryTopPosition("Nonexistent") == -1, "Manager stack search should return -1 when absent");

        MediaItem popped = manager.goBackPop();
        assertTrue(popped == song && manager.getCurrentTrack() == song, "Pop should remove top and restore previous track");
        assertTrue(manager.getHistorySize() == 1, "History size should be 1 after pop");
        assertTrue(manager.goBackPop() == null && manager.isHistoryEmpty(), "Popping last item should empty stack");
        manager.stopAudio();

        // 4. Verify EmailJsService config & payload generation
        Path tempProps = Files.createTempFile("emailjs_test_", ".properties");
        EmailJsService emailJs = new EmailJsService(tempProps);
        assertTrue(!emailJs.isConfigured(), "Fresh EmailJsService should not be configured");
        emailJs.saveConfig("svc_test", "tpl_test", "pub_test", "");
        assertTrue(emailJs.isConfigured(), "EmailJsService should be configured after saveConfig");
        String json = emailJs.buildPayloadJson(sheet);
        assertTrue(json.contains("\"service_id\":\"svc_test\"") && json.contains("Successfully logined"),
                "EmailJS JSON payload should include service_id and login message");
        Files.deleteIfExists(tempProps);

        System.out.println("ALL CHECKS PASSED");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Verification failed: " + message);
        }
    }
}
