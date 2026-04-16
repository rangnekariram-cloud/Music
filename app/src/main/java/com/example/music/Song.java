package com.example.music;

import java.io.Serializable;

/**
 * Serializable interface ka use isliye kiya hai taaki pure
 * Song object ko Intent ke zariye bheja ja sake.
 * Ab hum Resource ID (int) ki jagah String use kar rahe hain
 * kyunki data Assets/JSON se aa raha hai.
 */
public class Song implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private String artist;
    private String fileName;  // Assets folder ka path (e.g., "music/song1.mp3")
    private String imageName; // Assets folder ka path (e.g., "images/bairan.png")

    // Constructor: Sabhi details set karne ke liye
    public Song(String title, String artist, String fileName, String imageName) {
        this.title = title;
        this.artist = artist;
        this.fileName = fileName;
        this.imageName = imageName;
    }

    // --- GETTERS ---

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    /**
     * MusicService ya PlayerActivity iska use karke gaana play karega.
     * Return type ab String hai.
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Image dikhane ke liye path return karta hai.
     */
    public String getImageName() {
        return imageName;
    }

    // --- BACKUP GETTERS (Taki purana code handle ho sake) ---

    public String getResourceId() {
        return fileName;
    }

    public String getImageResourceId() {
        return imageName;
    }
}