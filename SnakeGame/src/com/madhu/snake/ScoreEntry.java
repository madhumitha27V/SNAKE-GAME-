package com.madhu.snake;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScoreEntry implements Serializable, Comparable<ScoreEntry> {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private int score;
    private String theme;
    private LocalDateTime dateTime;
    
    public ScoreEntry(String username, int score, String theme) {
        this.username = username;
        this.score = score;
        this.theme = theme;
        this.dateTime = LocalDateTime.now();
    }
    
    public ScoreEntry(String username, int score, String theme, LocalDateTime dateTime) {
        this.username = username;
        this.score = score;
        this.theme = theme;
        this.dateTime = dateTime;
    }
    
    public String getUsername() {
        return username;
    }
    
    public int getScore() {
        return score;
    }
    
    public String getTheme() {
        return theme;
    }
    
    public String getFormattedDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        return dateTime.format(formatter);
    }
    
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score); // Descending order
    }
}
