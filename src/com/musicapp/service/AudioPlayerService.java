package com.musicapp.service;

import com.musicapp.model.MediaItem;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Pure-Java audio playback service using javax.sound.sampled.
 * Plays local audio files (.wav, .aiff, .au) when MediaItem.hasAudioFile() is true,
 * and falls back to synthesizing Indian raga-inspired melodies for creditless tracks
 * that have no external file attached.
 */
public class AudioPlayerService {
    private static final float SAMPLE_RATE = 44100f;

    // Indian raga-inspired frequency sets (in Hz, Sa-based around C4/D4)
    private static final double[][] RAGA_SCALES = {
            // Bhupali (Pentatonic: Sa Re Ga Pa Dha Sa')
            {261.63, 293.66, 329.63, 392.00, 440.00, 523.25},
            // Yaman (Sa Re Ga Ma# Pa Dha Ni Sa')
            {261.63, 293.66, 329.63, 369.99, 392.00, 440.00, 493.88, 523.25},
            // Bhairav (Sa re Ga Ma Pa dha Ni Sa')
            {261.63, 277.18, 329.63, 349.23, 392.00, 415.30, 493.88, 523.25},
            // Desh (Sa Re Ma Pa Ni Sa')
            {293.66, 329.63, 392.00, 440.00, 523.25, 587.33}
    };

    private final AtomicBoolean playing = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private Thread playbackThread;

    public synchronized void play(MediaItem item) {
        stop();
        if (item == null) {
            return;
        }
        playing.set(true);
        paused.set(false);

        if (item.hasAudioFile()) {
            File audioFile = new File(item.getFilePath());
            if (audioFile.exists() && audioFile.isFile()) {
                playbackThread = new Thread(() -> streamAudioFile(audioFile), "echo-file-player");
                playbackThread.setDaemon(true);
                playbackThread.start();
                return;
            }
        }

        int seed = Math.abs(item.getId().hashCode() + item.getTitle().hashCode());
        double[] scale = RAGA_SCALES[seed % RAGA_SCALES.length];
        double droneFreq = scale[0] / 2.0;
        int noteDurationMs = "PODCAST".equals(item.getMediaType()) ? 480 : 340;
        int totalSeconds = Math.min(item.getDurationSeconds(), 180);

        playbackThread = new Thread(() -> streamMelody(scale, droneFreq, noteDurationMs, totalSeconds, seed),
                "echo-audio-player");
        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    public synchronized void stop() {
        playing.set(false);
        paused.set(false);
        if (playbackThread != null && playbackThread.isAlive()) {
            playbackThread.interrupt();
            try {
                playbackThread.join(250);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        playbackThread = null;
    }

    public boolean togglePause() {
        if (!playing.get()) {
            return false;
        }
        boolean next = !paused.get();
        paused.set(next);
        return next;
    }

    public boolean isPlaying() {
        return playing.get();
    }

    public boolean isPaused() {
        return paused.get();
    }

    private void streamAudioFile(File file) {
        try (AudioInputStream rawStream = AudioSystem.getAudioInputStream(file)) {
            AudioFormat baseFormat = rawStream.getFormat();
            AudioFormat pcmFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.getSampleRate(),
                    16,
                    baseFormat.getChannels(),
                    baseFormat.getChannels() * 2,
                    baseFormat.getSampleRate(),
                    false
            );

            try (AudioInputStream decodedStream = AudioSystem.getAudioInputStream(pcmFormat, rawStream);
                 SourceDataLine line = AudioSystem.getSourceDataLine(pcmFormat)) {
                line.open(pcmFormat);
                line.start();

                byte[] buffer = new byte[4096];
                int bytesRead;
                while (playing.get()) {
                    if (paused.get()) {
                        try {
                            Thread.sleep(40);
                        } catch (InterruptedException e) {
                            break;
                        }
                        continue;
                    }
                    bytesRead = decodedStream.read(buffer, 0, buffer.length);
                    if (bytesRead == -1) {
                        break;
                    }
                    line.write(buffer, 0, bytesRead);
                }
                if (playing.get()) {
                    line.drain();
                } else {
                    line.stop();
                }
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            System.err.println("Audio playback error for " + file.getPath() + ": " + ex.getMessage());
        } finally {
            playing.set(false);
            paused.set(false);
        }
    }

    private void streamMelody(double[] scale, double droneFreq, int noteMs, int maxSeconds, int seed) {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format, 8192);
            line.start();

            int samplesPerNote = (int) (SAMPLE_RATE * noteMs / 1000.0);
            long maxSamples = (long) (SAMPLE_RATE * maxSeconds);
            long sampleCounter = 0;
            int step = 0;
            byte[] buffer = new byte[2048];
            int bufIdx = 0;

            double notePhase = 0;
            double dronePhase = 0;

            while (playing.get() && sampleCounter < maxSamples) {
                if (paused.get()) {
                    try {
                        Thread.sleep(40);
                    } catch (InterruptedException e) {
                        break;
                    }
                    continue;
                }

                int pattern = (seed + step * 3 + (step % 4 == 0 ? 2 : 1)) % scale.length;
                double noteFreq = scale[pattern];

                for (int i = 0; i < samplesPerNote && playing.get() && sampleCounter < maxSamples; i++) {
                    if (paused.get()) {
                        break;
                    }
                    double progress = (double) i / samplesPerNote;
                    double env = Math.sin(Math.PI * progress);
                    env = Math.pow(env, 0.65);

                    notePhase += 2.0 * Math.PI * noteFreq / SAMPLE_RATE;
                    dronePhase += 2.0 * Math.PI * droneFreq / SAMPLE_RATE;

                    double tone = (0.55 * Math.sin(notePhase) + 0.18 * Math.sin(2.0 * notePhase)) * env;
                    double drone = 0.14 * Math.sin(dronePhase) + 0.06 * Math.sin(1.5 * dronePhase);
                    double mixed = Math.max(-1.0, Math.min(1.0, (tone + drone) * 0.45));

                    short pcm = (short) (mixed * Short.MAX_VALUE);
                    buffer[bufIdx++] = (byte) (pcm & 0xFF);
                    buffer[bufIdx++] = (byte) ((pcm >> 8) & 0xFF);

                    if (bufIdx == buffer.length) {
                        line.write(buffer, 0, bufIdx);
                        bufIdx = 0;
                    }
                    sampleCounter++;
                }
                step++;
            }

            if (bufIdx > 0 && playing.get()) {
                line.write(buffer, 0, bufIdx);
            }
            line.drain();
        } catch (LineUnavailableException ignored) {
            // Audio device unavailable in headless/CI environments; fail silently
        } finally {
            playing.set(false);
            paused.set(false);
        }
    }
}
