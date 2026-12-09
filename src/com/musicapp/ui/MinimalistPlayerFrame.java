package com.musicapp.ui;

import com.musicapp.model.LiveTrack;
import com.musicapp.model.MediaItem;
import com.musicapp.model.PodcastEpisode;
import com.musicapp.model.Song;
import com.musicapp.model.UserDatasheet;
import com.musicapp.service.PlaylistManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;

/**
 * Minimalist Java Swing interface for Playlist History (LIFO Stack),
 * Polymorphic MediaItems, and User Datasheet management.
 */
public class MinimalistPlayerFrame extends JFrame {
    private static final Color BG = new Color(248, 249, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color ACCENT = new Color(79, 70, 229);
    private static final Color ACCENT_SOFT = new Color(238, 242, 255);
    private static final Color ROW_HOVER = new Color(243, 244, 246);

    private static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 10);

    private final PlaylistManager manager;

    // Navigation
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private JButton navPlayerBtn;
    private JButton navDatasheetBtn;
    private JLabel headerUserBadge;

    // Now Playing components
    private JLabel nowTypeBadge;
    private JLabel nowTitleLabel;
    private JLabel nowArtistLabel;
    private JLabel nowDetailsLabel;
    private JLabel nowDurationLabel;
    private JButton pauseBtn;
    private JLabel statusLabel;

    // Library & History lists
    private final DefaultListModel<MediaItem> libraryModel = new DefaultListModel<>();
    private final JList<MediaItem> libraryList = new JList<>(libraryModel);
    private final DefaultListModel<MediaItem> historyModel = new DefaultListModel<>();
    private final JList<MediaItem> historyList = new JList<>(historyModel);
    private JLabel stackCountBadge;
    private JTextField searchStackField;

    // User Datasheet fields
    private JTextField dsUserIdField;
    private JTextField dsNameField;
    private JTextField dsEmailField;
    private JComboBox<String> dsTierCombo;
    private JTextField dsGenreField;
    private JLabel dsTracksPlayedValue;
    private JLabel dsListeningTimeValue;
    private JLabel dsFilePathValue;

    public MinimalistPlayerFrame(PlaylistManager manager) {
        this.manager = manager;
        setTitle("echo. — Minimalist Playlist History");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 620));
        setSize(980, 660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        contentCards.setBackground(BG);
        contentCards.add(buildPlayerView(), "PLAYER");
        contentCards.add(buildDatasheetView(), "DATASHEET");
        add(contentCards, BorderLayout.CENTER);

        loadLibraryIntoList();
        refreshAll();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        JLabel brand = new JLabel("echo.");
        brand.setFont(FONT_BRAND);
        brand.setForeground(ACCENT);
        JLabel sub = new JLabel("Playlist History");
        sub.setFont(FONT_BODY);
        sub.setForeground(TEXT_SECONDARY);
        brandPanel.add(brand);
        brandPanel.add(sub);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navPanel.setOpaque(false);

        headerUserBadge = new JLabel();
        headerUserBadge.setFont(FONT_SMALL);
        headerUserBadge.setForeground(TEXT_SECONDARY);
        headerUserBadge.setBorder(new EmptyBorder(0, 0, 0, 12));

        navPlayerBtn = createNavButton("Player", true);
        navDatasheetBtn = createNavButton("User Datasheet", false);
        JButton signOutBtn = createGhostButton("Sign Out");

        navPlayerBtn.addActionListener(e -> switchView("PLAYER"));
        navDatasheetBtn.addActionListener(e -> {
            syncDatasheetFields();
            switchView("DATASHEET");
        });
        signOutBtn.addActionListener(e -> {
            manager.stopAudio();
            new LoginFrame(manager).setVisible(true);
            dispose();
        });

        navPanel.add(headerUserBadge);
        navPanel.add(navPlayerBtn);
        navPanel.add(navDatasheetBtn);
        navPanel.add(signOutBtn);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.EAST);
        return header;
    }

    private void switchView(String viewName) {
        cardLayout.show(contentCards, viewName);
        boolean isPlayer = "PLAYER".equals(viewName);
        styleNavButton(navPlayerBtn, isPlayer);
        styleNavButton(navDatasheetBtn, !isPlayer);
    }

    private JPanel buildPlayerView() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel leftCol = new JPanel(new BorderLayout(0, 16));
        leftCol.setOpaque(false);
        leftCol.add(buildNowPlayingCard(), BorderLayout.NORTH);
        leftCol.add(buildLibraryCard(), BorderLayout.CENTER);

        JPanel rightCol = buildHistoryStackCard();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCol, rightCol);
        split.setResizeWeight(0.56);
        split.setDividerSize(16);
        split.setBorder(null);
        split.setOpaque(false);
        split.setBackground(BG);

        wrapper.add(split, BorderLayout.CENTER);

        statusLabel = new JLabel("Ready. Select a track from the library to push onto the stack.");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_SECONDARY);
        statusLabel.setBorder(new EmptyBorder(12, 2, 0, 2));
        wrapper.add(statusLabel, BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildNowPlayingCard() {
        JPanel card = createCardPanel(new BorderLayout(0, 12));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel section = new JLabel("NOW PLAYING");
        section.setFont(FONT_BADGE);
        section.setForeground(TEXT_SECONDARY);

        nowTypeBadge = new JLabel("NONE");
        nowTypeBadge.setFont(FONT_BADGE);
        nowTypeBadge.setForeground(ACCENT);
        nowTypeBadge.setBackground(ACCENT_SOFT);
        nowTypeBadge.setOpaque(true);
        nowTypeBadge.setBorder(new EmptyBorder(3, 8, 3, 8));

        topRow.add(section, BorderLayout.WEST);
        topRow.add(nowTypeBadge, BorderLayout.EAST);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        nowTitleLabel = new JLabel("Nothing playing");
        nowTitleLabel.setFont(FONT_TITLE);
        nowTitleLabel.setForeground(TEXT_PRIMARY);

        nowArtistLabel = new JLabel("Pick any song, podcast, or live track below");
        nowArtistLabel.setFont(FONT_BODY);
        nowArtistLabel.setForeground(TEXT_SECONDARY);

        nowDetailsLabel = new JLabel(" ");
        nowDetailsLabel.setFont(FONT_SMALL);
        nowDetailsLabel.setForeground(TEXT_SECONDARY);

        infoPanel.add(nowTitleLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(nowArtistLabel);
        infoPanel.add(Box.createVerticalStrut(6));
        infoPanel.add(nowDetailsLabel);

        JPanel controlsRow = new JPanel(new BorderLayout());
        controlsRow.setOpaque(false);

        nowDurationLabel = new JLabel("0:00");
        nowDurationLabel.setFont(FONT_SMALL);
        nowDurationLabel.setForeground(TEXT_SECONDARY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton peekBtn = createGhostButton("Peek Top");
        JButton stopBtn = createGhostButton("Stop");
        pauseBtn = createSecondaryButton("Pause");
        JButton popBtn = createSecondaryButton("← Pop");
        JButton playBtn = createPrimaryButton("Play");

        peekBtn.addActionListener(e -> handlePeek());
        stopBtn.addActionListener(e -> handleStop());
        pauseBtn.addActionListener(e -> handlePauseResume());
        popBtn.addActionListener(e -> handlePop());
        playBtn.addActionListener(e -> handlePlaySelected());

        buttons.add(peekBtn);
        buttons.add(stopBtn);
        buttons.add(pauseBtn);
        buttons.add(popBtn);
        buttons.add(playBtn);

        controlsRow.add(nowDurationLabel, BorderLayout.WEST);
        controlsRow.add(buttons, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(controlsRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildLibraryCard() {
        JPanel card = createCardPanel(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Media Library");
        title.setFont(FONT_SECTION);
        title.setForeground(TEXT_PRIMARY);

        JButton addMediaBtn = createGhostButton("+ Add Media");
        addMediaBtn.addActionListener(e -> openAddMediaDialog());

        header.add(title, BorderLayout.WEST);
        header.add(addMediaBtn, BorderLayout.EAST);

        libraryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        libraryList.setCellRenderer(new MediaCellRenderer(false));
        libraryList.setBackground(SURFACE);
        libraryList.setFixedCellHeight(52);
        libraryList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handlePlaySelected();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(libraryList);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildHistoryStackCard() {
        JPanel card = createCardPanel(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel title = new JLabel("History Stack (LIFO)");
        title.setFont(FONT_SECTION);
        title.setForeground(TEXT_PRIMARY);

        stackCountBadge = new JLabel("0");
        stackCountBadge.setFont(FONT_BADGE);
        stackCountBadge.setForeground(TEXT_SECONDARY);
        stackCountBadge.setBackground(ROW_HOVER);
        stackCountBadge.setOpaque(true);
        stackCountBadge.setBorder(new EmptyBorder(2, 7, 2, 7));

        leftTitle.add(title);
        leftTitle.add(stackCountBadge);

        JButton clearBtn = createGhostButton("Clear");
        clearBtn.addActionListener(e -> handleClearHistory());

        header.add(leftTitle, BorderLayout.WEST);
        header.add(clearBtn, BorderLayout.EAST);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchStackField = createMinimalField();
        searchStackField.setToolTipText("Search stack by title, artist, genre, or type");
        searchStackField.addActionListener(e -> handleSearchStack());
        JButton searchBtn = createSecondaryButton("Search");
        searchBtn.addActionListener(e -> handleSearchStack());
        searchRow.add(searchStackField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        JPanel northBox = new JPanel(new BorderLayout(0, 8));
        northBox.setOpaque(false);
        northBox.add(header, BorderLayout.NORTH);
        northBox.add(searchRow, BorderLayout.SOUTH);

        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setCellRenderer(new MediaCellRenderer(true));
        historyList.setBackground(SURFACE);
        historyList.setFixedCellHeight(52);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);

        JLabel hint = new JLabel("Top of stack is #1 (most recently played). Pop removes top and plays previous.");
        hint.setFont(FONT_SMALL);
        hint.setForeground(TEXT_SECONDARY);

        card.add(northBox, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(hint, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDatasheetView() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = createCardPanel(new BorderLayout(0, 18));
        card.setMaximumSize(new Dimension(680, 520));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("User Datasheet");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Profile metadata & live listening telemetry");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(TEXT_SECONDARY);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        dsUserIdField = createMinimalField();
        dsNameField = createMinimalField();
        dsEmailField = createMinimalField();
        dsTierCombo = new JComboBox<>(new String[]{"Free", "Student", "Premium"});
        dsTierCombo.setFont(FONT_BODY);
        dsTierCombo.setBackground(SURFACE);
        dsGenreField = createMinimalField();

        dsTracksPlayedValue = new JLabel("0");
        dsTracksPlayedValue.setFont(FONT_BODY);
        dsTracksPlayedValue.setForeground(TEXT_PRIMARY);

        dsListeningTimeValue = new JLabel("0m 0s");
        dsListeningTimeValue.setFont(FONT_BODY);
        dsListeningTimeValue.setForeground(TEXT_PRIMARY);

        dsFilePathValue = new JLabel(manager.getStorage().getDatasheetPath().toString());
        dsFilePathValue.setFont(FONT_SMALL);
        dsFilePathValue.setForeground(TEXT_SECONDARY);

        addFormRow(form, gbc, 0, "User ID", dsUserIdField);
        addFormRow(form, gbc, 1, "Full Name", dsNameField);
        addFormRow(form, gbc, 2, "Email", dsEmailField);
        addFormRow(form, gbc, 3, "Subscription Tier", dsTierCombo);
        addFormRow(form, gbc, 4, "Favorite Genre", dsGenreField);
        addFormRow(form, gbc, 5, "Tracks Played", dsTracksPlayedValue);
        addFormRow(form, gbc, 6, "Total Listening Time", dsListeningTimeValue);
        addFormRow(form, gbc, 7, "Datasheet File", dsFilePathValue);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton backBtn = createSecondaryButton("Back to Player");
        JButton saveBtn = createPrimaryButton("Save Datasheet");

        backBtn.addActionListener(e -> switchView("PLAYER"));
        saveBtn.addActionListener(e -> saveDatasheetFromForm());

        footer.add(backBtn);
        footer.add(saveBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        JPanel centerHolder = new JPanel(new GridBagLayout());
        centerHolder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        centerHolder.add(card, c);

        wrapper.add(centerHolder, BorderLayout.NORTH);
        syncDatasheetFields();
        return wrapper;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.28;
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        panel.add(field, gbc);
    }

    private void handlePlaySelected() {
        MediaItem selected = libraryList.getSelectedValue();
        if (selected == null && !libraryModel.isEmpty()) {
            selected = libraryModel.getElementAt(0);
            libraryList.setSelectedIndex(0);
        }
        if (selected == null) {
            return;
        }
        String summary = manager.play(selected);
        pauseBtn.setText("Pause");
        refreshAll();
        statusLabel.setText("PUSH → " + summary);
    }

    private void handlePop() {
        if (manager.isHistoryEmpty()) {
            statusLabel.setText("POP → History stack is empty.");
            return;
        }
        MediaItem restored = manager.goBackPop();
        pauseBtn.setText("Pause");
        refreshAll();
        if (restored != null) {
            statusLabel.setText("POP ← Now playing previous: " + restored.getPlaybackSummary());
        } else {
            statusLabel.setText("POP ← Removed last track; history stack is now empty.");
        }
    }

    private void handlePeek() {
        MediaItem top = manager.peekHistory();
        if (top == null) {
            statusLabel.setText("PEEK → History stack is empty.");
        } else {
            statusLabel.setText("PEEK → Top of stack: [" + top.getMediaType() + "] " + top.getTitle() + " — " + top.getArtist());
        }
    }

    private void handleClearHistory() {
        manager.clearHistory();
        refreshAll();
        statusLabel.setText("CLEAR → History stack emptied.");
    }

    private void handleSearchStack() {
        String query = searchStackField.getText().trim();
        if (query.isEmpty()) {
            historyList.clearSelection();
            statusLabel.setText("SEARCH → Enter a title, artist, genre, or type to search the stack.");
            return;
        }
        List<Integer> positions = manager.searchHistoryPositions(query);
        if (positions.isEmpty()) {
            historyList.clearSelection();
            statusLabel.setText("SEARCH → \"" + query + "\" not found in history stack (-1).");
            return;
        }
        int topMatchIndex = positions.get(0) - 1;
        historyList.setSelectedIndex(topMatchIndex);
        historyList.ensureIndexIsVisible(topMatchIndex);
        MediaItem matched = historyModel.getElementAt(topMatchIndex);
        statusLabel.setText("SEARCH → Found " + positions.size() + " match(es); closest at stack #"
                + positions.get(0) + ": " + matched.getTitle() + " (positions: " + positions + ")");
    }

    private void handlePauseResume() {
        if (!manager.isAudioPlaying()) {
            statusLabel.setText("No active audio to pause.");
            return;
        }
        boolean paused = manager.togglePause();
        pauseBtn.setText(paused ? "Resume" : "Pause");
        statusLabel.setText(paused ? "PAUSED → Playback paused." : "RESUMED → Playing audio.");
    }

    private void handleStop() {
        manager.stopAudio();
        pauseBtn.setText("Pause");
        statusLabel.setText("STOPPED → Audio stopped.");
    }

    private void openAddMediaDialog() {
        JDialog dialog = new JDialog(this, "Add Media Item", true);
        dialog.setSize(440, 390);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SURFACE);
        form.setBorder(new EmptyBorder(16, 18, 8, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Song", "Podcast", "Live Track"});
        JTextField titleField = createMinimalField();
        JTextField artistField = createMinimalField();
        JTextField durationField = createMinimalField();
        durationField.setText("210");
        JTextField genreField = createMinimalField();
        genreField.setText("Indie");
        JTextField extraField = createMinimalField();
        JTextField fileField = createMinimalField();
        JButton browseBtn = createSecondaryButton("Browse...");
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Audio Files (*.wav, *.aiff, *.au)", "wav", "aiff", "au"));
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                fileField.setText(chooser.getSelectedFile().getAbsolutePath());
                if (titleField.getText().trim().isEmpty()) {
                    titleField.setText(chooser.getSelectedFile().getName().replaceFirst("\\.[^.]+$", ""));
                }
            }
        });
        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.setOpaque(false);
        fileRow.add(fileField, BorderLayout.CENTER);
        fileRow.add(browseBtn, BorderLayout.EAST);

        JLabel extraLabel = new JLabel("Album");
        extraLabel.setFont(FONT_BODY);
        extraLabel.setForeground(TEXT_SECONDARY);

        typeCombo.addActionListener(e -> {
            String sel = (String) typeCombo.getSelectedItem();
            if ("Podcast".equals(sel)) {
                extraLabel.setText("Show Name");
            } else if ("Live Track".equals(sel)) {
                extraLabel.setText("Venue");
            } else {
                extraLabel.setText("Album");
            }
        });

        addFormRow(form, gbc, 0, "Type", typeCombo);
        addFormRow(form, gbc, 1, "Title", titleField);
        addFormRow(form, gbc, 2, "Artist / Host", artistField);
        addFormRow(form, gbc, 3, "Duration (sec)", durationField);
        addFormRow(form, gbc, 4, "Genre", genreField);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.weightx = 0.28;
        form.add(extraLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        form.add(extraField, gbc);

        addFormRow(form, gbc, 6, "Audio File (.wav)", fileRow);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setBackground(SURFACE);
        actions.setBorder(new EmptyBorder(0, 18, 10, 18));
        JButton cancelBtn = createSecondaryButton("Cancel");
        JButton addBtn = createPrimaryButton("Add to Library");

        cancelBtn.addActionListener(e -> dialog.dispose());
        addBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            String genre = genreField.getText().trim();
            String extra = extraField.getText().trim();
            String filePath = fileField.getText().trim();
            int secs;
            try {
                secs = Integer.parseInt(durationField.getText().trim());
            } catch (NumberFormatException ex) {
                secs = 180;
            }
            if (title.isEmpty() || artist.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Title and Artist/Host are required.");
                return;
            }
            String id = "CUS-" + (libraryModel.size() + 1);
            String type = (String) typeCombo.getSelectedItem();
            MediaItem created;
            if ("Podcast".equals(type)) {
                created = new PodcastEpisode(id, title, artist, secs, genre, extra.isEmpty() ? "Independent" : extra, 1, filePath);
            } else if ("Live Track".equals(type)) {
                created = new LiveTrack(id, title, artist, secs, genre, extra.isEmpty() ? "Studio Session" : extra, 2026, filePath);
            } else {
                created = new Song(id, title, artist, secs, genre, extra.isEmpty() ? "Single" : extra, filePath);
            }
            manager.addLibraryItem(created);
            loadLibraryIntoList();
            libraryList.setSelectedIndex(libraryModel.size() - 1);
            dialog.dispose();
        });

        actions.add(cancelBtn);
        actions.add(addBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void syncDatasheetFields() {
        UserDatasheet ds = manager.getUserDatasheet();
        dsUserIdField.setText(ds.getUserId());
        dsNameField.setText(ds.getFullName());
        dsEmailField.setText(ds.getEmail());
        dsTierCombo.setSelectedItem(ds.getSubscriptionTier());
        dsGenreField.setText(ds.getFavoriteGenre());
        dsTracksPlayedValue.setText(String.valueOf(ds.getTotalTracksPlayed()));
        dsListeningTimeValue.setText(ds.getFormattedListeningTime());
    }

    private void saveDatasheetFromForm() {
        UserDatasheet ds = manager.getUserDatasheet();
        ds.setUserId(dsUserIdField.getText().trim());
        ds.setFullName(dsNameField.getText().trim());
        ds.setEmail(dsEmailField.getText().trim());
        ds.setSubscriptionTier((String) dsTierCombo.getSelectedItem());
        ds.setFavoriteGenre(dsGenreField.getText().trim());

        try {
            manager.saveDatasheet();
            refreshHeaderBadge();
            JOptionPane.showMessageDialog(this, "User datasheet saved to " + manager.getStorage().getDatasheetPath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save datasheet: " + ex.getMessage());
        }
    }

    private void loadLibraryIntoList() {
        libraryModel.clear();
        for (MediaItem item : manager.getLibrary()) {
            libraryModel.addElement(item);
        }
        if (!libraryModel.isEmpty() && libraryList.getSelectedIndex() == -1) {
            libraryList.setSelectedIndex(0);
        }
    }

    private void refreshAll() {
        MediaItem current = manager.getCurrentTrack();
        if (current == null) {
            nowTypeBadge.setText("IDLE");
            nowTitleLabel.setText("Nothing playing");
            nowArtistLabel.setText("Select a track from the library to begin");
            nowDetailsLabel.setText(" ");
            nowDurationLabel.setText("0:00");
        } else {
            nowTypeBadge.setText(current.getMediaType());
            nowTitleLabel.setText(current.getTitle());
            nowArtistLabel.setText(current.getArtist());
            nowDetailsLabel.setText(current.getFormattedDetails());
            nowDurationLabel.setText(current.getFormattedDuration());
        }

        historyModel.clear();
        List<MediaItem> stackItems = manager.getHistoryTopDown();
        for (MediaItem item : stackItems) {
            historyModel.addElement(item);
        }
        stackCountBadge.setText(String.valueOf(manager.getHistorySize()));
        refreshHeaderBadge();
        syncDatasheetFields();
    }

    private void refreshHeaderBadge() {
        UserDatasheet ds = manager.getUserDatasheet();
        headerUserBadge.setText(ds.getFullName() + " · " + ds.getSubscriptionTier());
    }

    private JPanel createCardPanel(BorderLayout layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    private JTextField createMinimalField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(SURFACE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    private JButton createGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SMALL);
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(SURFACE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(4, 8, 4, 8));
        return btn;
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        styleNavButton(btn, active);
        return btn;
    }

    private void styleNavButton(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(ACCENT_SOFT);
            btn.setForeground(ACCENT);
        } else {
            btn.setBackground(SURFACE);
            btn.setForeground(TEXT_SECONDARY);
        }
    }

    /**
     * Minimalist custom renderer for MediaItem rows in Library and History Stack.
     */
    private static class MediaCellRenderer implements ListCellRenderer<MediaItem> {
        private final boolean isStack;

        MediaCellRenderer(boolean isStack) {
            this.isStack = isStack;
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends MediaItem> list, MediaItem value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(243, 244, 246)),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            row.setBackground(isSelected ? ACCENT_SOFT : SURFACE);

            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setOpaque(false);

            String prefix = isStack
                    ? (index == 0 ? "#1 · TOP · " : "#" + (index + 1) + " · ")
                    : "";
            JLabel title = new JLabel(prefix + value.getTitle());
            title.setFont(new Font("Segoe UI", Font.BOLD, 12));
            title.setForeground(isSelected ? ACCENT : TEXT_PRIMARY);

            JLabel sub = new JLabel(value.getArtist() + "  ·  " + value.getMediaType());
            sub.setFont(FONT_SMALL);
            sub.setForeground(TEXT_SECONDARY);

            left.add(title);
            left.add(sub);

            JLabel dur = new JLabel(value.getFormattedDuration(), SwingConstants.RIGHT);
            dur.setFont(FONT_SMALL);
            dur.setForeground(TEXT_SECONDARY);

            row.add(left, BorderLayout.CENTER);
            row.add(dur, BorderLayout.EAST);
            return row;
        }
    }
}
