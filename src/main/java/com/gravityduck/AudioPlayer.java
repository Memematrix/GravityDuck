package com.gravityduck;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class AudioPlayer {
    private Clip bgMusicClip;

    public AudioPlayer() {
    }

    public void playOneTime(String type) {
        String path = "";
        if (type.equals("dead")) {
            path = "GravityDuckJava/res/audio/Dead.wav";
        } else if (type.equals("fly")) {
            path = "GravityDuckJava/res/audio/Switch.wav";
        } else if (type.equals("pick")) {
            path = "GravityDuckJava/res/audio/Pick_Egg.wav";
        } else if (type.equals("touch")) {
            path = "GravityDuckJava/res/audio/Touch_Switch.wav";
        }

        if (!path.isEmpty()) {
            playSound(path, false);
        }
    }

    public void playAllTime(String type) {
        if (type.equals("bgr")) {
            String path = "GravityDuckJava/res/audio/Background.wav"; // Assuming user converts to wav, or just skip if missing.
            File file = new File(path);
            if (!file.exists()) {
                System.out.println("Warning: Background.wav not found. If you have Background.mp3, please convert it to .wav to play natively in Java.");
                return;
            }
            if (bgMusicClip != null && bgMusicClip.isRunning()) {
                bgMusicClip.stop();
            }
            bgMusicClip = playSound(path, true);
        }
    }

    private Clip playSound(String filePath, boolean loop) {
        try {
            File audioFile = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            clip.start();
            return clip;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Could not play audio: " + filePath);
            // e.printStackTrace();
            return null;
        }
    }
}
