package com.studytimer.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class MusicPlayer {

    private static MediaPlayer mediaPlayer;

    public static void load(String resourcePath) {
        URL musicUrl = MusicPlayer.class.getResource(resourcePath);
        if (musicUrl == null) {
            System.err.println("Music file not found: " + resourcePath);
            return;
        }
        Media media = new Media(musicUrl.toString());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    }

    public static void play() {
        if (mediaPlayer != null) mediaPlayer.play();
    }

    public static void pause() {
        if (mediaPlayer != null) mediaPlayer.pause();
    }

    public static void stop() {
        if (mediaPlayer != null) mediaPlayer.stop();
    }

    public static boolean isPlaying() {
        return mediaPlayer != null &&
                mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }
}