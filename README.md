# echo. — Minimalist Music Playlist History

A minimalist Java Swing music player and playlist history manager built with **custom LIFO Stack operations**, **OOP Polymorphism**, **User Datasheet CSV persistence**, and **pure-Java audio playback** (`javax.sound.sampled`).

---

## Screenshots

### Player & History Stack (LIFO)
![Player and History Stack View](docs/images/player-view.png)

### User Datasheet (Profile & Telemetry)
![User Datasheet View](docs/images/user-datasheet.png)

---

## Features

- **Custom LIFO History Stack (`PlaylistStack<T>`)**
  - **Push**: Playing any track pushes it to `#1 · TOP` of the History Stack.
  - **Pop (`← Pop`)**: Removes the top track and automatically restores/plays the previous track on top.
  - **Peek (`Peek Top`)**: Inspects the `#1 · TOP` track without modifying the stack.
  - **Search (`Search`)**: Searches the stack from top to bottom by title, artist, genre, or media type, returning 1-based stack positions (`-1` if not found) and highlighting the closest match.
  - **Clear (`Clear`)**: Empties the history stack.
- **Polymorphic Media Hierarchy (`MediaItem`)**
  - Abstract base class `MediaItem` with three concrete subclasses: `Song`, `PodcastEpisode`, and `LiveTrack`.
  - Uniformly stored in `PlaylistStack<MediaItem>` and `List<MediaItem>`, dispatching `getMediaType()`, `getFormattedDetails()`, and `getPlaybackSummary()` at runtime.
- **Indian Creditless Audio & Custom File Playback**
  - Preloaded with Indian royalty-free / CC0 tracks (*Raga Yaman Lo-Fi*, *Bansuri & Monsoon*, *Jaipur Sunset Sitar*, *Mumbai Midnight Chai*, *Hindustani Ragas Explained*, *Varanasi Ghat Morning*, *Sufi Acoustic Unplugged*).
  - Supports **Play**, **Pause / Resume**, and **Stop** using `javax.sound.sampled.SourceDataLine`.
  - Streams local `.wav`, `.aiff`, and `.au` files (either placed in `music/`, added in code, or selected via **+ Add Media → Browse...**) and synthesizes Indian raga-inspired melodies for tracks without a file.
- **User Datasheet (`UserDatasheet` & `DatasheetStorage`)**
  - Tracks User ID, Full Name, Email, Subscription Tier (`Free`, `Student`, `Premium`), Favorite Genre, Tracks Played, and Total Listening Time.
  - Automatically persists to `data/user_datasheet.csv`.

---

## Project Structure

```text
d:\jp\
├── docs/images/
│   ├── player-view.png
│   └── user-datasheet.png
├── music/                              # Drop .wav / .aiff / .au files here
├── data/
│   └── user_datasheet.csv              # Auto-generated user datasheet
└── src/com/musicapp/
    ├── Main.java                       # Application entry point
    ├── VerifyApp.java                  # Headless verification suite
    ├── model/
    │   ├── MediaItem.java              # Abstract base class (Abstraction & Polymorphism)
    │   ├── Song.java                   # Subclass (@Override)
    │   ├── PodcastEpisode.java         # Subclass (@Override)
    │   ├── LiveTrack.java              # Subclass (@Override)
    │   └── UserDatasheet.java          # User profile & telemetry model
    ├── structure/
    │   └── PlaylistStack.java          # Generic LIFO Stack (push, pop, peek, search, clear)
    ├── service/
    │   ├── PlaylistManager.java        # Coordinates stack, library, audio, and datasheet
    │   ├── AudioPlayerService.java     # Pure-Java audio streaming & raga synthesizer
    │   └── DatasheetStorage.java       # CSV read/write persistence
    └── ui/
        └── MinimalistPlayerFrame.java  # Minimalist Java Swing interface
```

---

## Adding Your Own Music Files

1. **In Code**: Open `src/com/musicapp/service/PlaylistManager.java` and add an entry in `seedDefaultLibrary()`:
   ```java
   library.add(new Song("MY-01", "My Custom Song", "My Artist", 210, "Indie", "My Album", "music/my_song.wav"));
   ```
2. **Via Folder**: Drop `.wav`, `.aiff`, or `.au` files into the `music/` folder and restart the app.
3. **Via UI**: Click **+ Add Media** and use **Browse...** to select a local audio file.

---

## Build & Run

Compile all Java sources from `d:\jp`:

```powershell
javac -encoding UTF-8 -d out src\com\musicapp\model\*.java src\com\musicapp\structure\*.java src\com\musicapp\service\*.java src\com\musicapp\ui\*.java src\com\musicapp\*.java
```

Run the verification suite:

```powershell
java -cp out com.musicapp.VerifyApp
```

Launch the minimalist UI:

```powershell
java -cp out com.musicapp.Main
```
