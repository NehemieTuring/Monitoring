package com.monitoring.utils;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class SoundUtils {
    public static void playNotificationSound() {
        try {
            URL resource = SoundUtils.class.getResource("/assets/notification.mp3");
            if (resource != null) {
                Media media = new Media(resource.toString());
                MediaPlayer mediaPlayer = new MediaPlayer(media);
                mediaPlayer.play();
            }
        } catch (Exception e) {
            // Ignore if sound fails
            System.err.println("Could not play sound: " + e.getMessage());
        }
    }
}
