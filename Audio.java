package core;

import static core.Input.state;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.LineEvent;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Audio {
    private static final Random AudioRANDOM = new Random();
    private static final String[] ambienceAudioFilePaths = {"audio/title theme.wav", "audio/the final of the fantasy.wav",};
    private static final String[] gameAudioFilePaths = {"audio/prepare for battle.wav", "audio/the icy cave.wav", "audio/8_bit_ambiance_1.wav", "audio/8_bit_ambiance_2.wav", "audio/8_bit_ambiance_3.wav"};
    public static Clip currentClip;

    public static void playSound(String filePath) {
        try {
            File soundFile = new File(filePath);
            AudioInputStream audio = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing sound: " + e.getMessage());
        }

    }

    public static void playAmbiance() {
        try {
            File soundFile = new File(ambienceAudioFilePaths[AudioRANDOM.nextInt(0, ambienceAudioFilePaths.length)]);
            AudioInputStream audio = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            currentClip = clip;

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    long position = clip.getMicrosecondPosition();
                    long length = clip.getMicrosecondLength();

                    clip.close();
                    if (length - position < 1000) {
                        playAmbiance();
                    }
                }
            });

            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing sound: " + e.getMessage());
        }
    }

    public static void playGameAmbiance() {
        try {
            File soundFile = new File(gameAudioFilePaths[AudioRANDOM.nextInt(0, gameAudioFilePaths.length)]);
            AudioInputStream audio = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            currentClip = clip;

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    long position = clip.getMicrosecondPosition();
                    long length = clip.getMicrosecondLength();

                    clip.close();
                    if (length - position < 1000) {
                        playGameAmbiance();
                    }
                }
            });

            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing sound: " + e.getMessage());
        }
    }

    public static void stopBackground() {
        if (currentClip != null) {
            currentClip.stop();
            currentClip.close();
            currentClip = null;
        }
    }
}
