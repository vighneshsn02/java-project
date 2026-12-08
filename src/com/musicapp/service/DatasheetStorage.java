package com.musicapp.service;

import com.musicapp.model.UserDatasheet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Persists and loads UserDatasheet records to/from a clean CSV datasheet file.
 */
public class DatasheetStorage {
    private static final String HEADER =
            "user_id,full_name,email,subscription_tier,favorite_genre,total_tracks_played,total_listening_seconds";

    private final Path datasheetPath;

    public DatasheetStorage() {
        this(Paths.get("data", "user_datasheet.csv"));
    }

    public DatasheetStorage(Path datasheetPath) {
        this.datasheetPath = datasheetPath;
    }

    public Path getDatasheetPath() {
        return datasheetPath;
    }

    public UserDatasheet loadOrCreateDefault() {
        if (!Files.exists(datasheetPath)) {
            UserDatasheet defaults = UserDatasheet.createDefault();
            try {
                save(defaults);
            } catch (IOException ignored) {
                // Fall back to in-memory defaults if disk write fails
            }
            return defaults;
        }

        try (BufferedReader reader = Files.newBufferedReader(datasheetPath, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] cols = splitCsvLine(line);
                if (cols.length >= 7) {
                    return new UserDatasheet(
                            unescape(cols[0]),
                            unescape(cols[1]),
                            unescape(cols[2]),
                            unescape(cols[3]),
                            unescape(cols[4]),
                            parseIntSafe(cols[5], 0),
                            parseIntSafe(cols[6], 0)
                    );
                }
            }
        } catch (IOException ignored) {
            // Fall back to defaults on read error
        }
        return UserDatasheet.createDefault();
    }

    public void save(UserDatasheet sheet) throws IOException {
        Path parent = datasheetPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(datasheetPath, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            writer.write(String.join(",",
                    escape(sheet.getUserId()),
                    escape(sheet.getFullName()),
                    escape(sheet.getEmail()),
                    escape(sheet.getSubscriptionTier()),
                    escape(sheet.getFavoriteGenre()),
                    String.valueOf(sheet.getTotalTracksPlayed()),
                    String.valueOf(sheet.getTotalListeningSeconds())
            ));
            writer.newLine();
        }
    }

    private int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String unescape(String value) {
        String trimmed = value.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            return trimmed.substring(1, trimmed.length() - 1).replace("\"\"", "\"");
        }
        return trimmed;
    }

    private String[] splitCsvLine(String line) {
        java.util.List<String> tokens = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}
