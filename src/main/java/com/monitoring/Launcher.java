package com.monitoring;

/**
 * Launcher class that does NOT extend Application.
 * This is required for JavaFX to work properly in a fat/shaded JAR.
 */
public class Launcher {
    public static void main(String[] args) {
        EisenhowerApp.main(args);
    }
}
