package com.madhu.snake;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class DataManager {
	private static final String DB_URL = "jdbc:mysql://localhost:3306/snake_game";
	private static final String DB_USER = "root";       
	private static final String DB_PASSWORD = "Kaveri@0607!";
    
    // Load MySQL JDBC Driver
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Download from: https://dev.mysql.com/downloads/connector/j/");
            e.printStackTrace();
        }
    }
    
    // Get database connection
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
    
    // User Management
    public static boolean registerUser(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLIntegrityConstraintViolationException e) {
            // Username already exists
            return false;
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean authenticateUser(String username, String password) {
        String sql = "SELECT password FROM users WHERE username = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                return password.equals(storedPassword);
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean userExists(String username) {
        String sql = "SELECT username FROM users WHERE username = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            System.err.println("Error checking user existence: " + e.getMessage());
            return false;
        }
    }
    
    // Score Management
    public static void addScore(String username, int score, String theme) {
        String sql = "INSERT INTO scores (username, score, theme, date_time) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setInt(2, score);
            pstmt.setString(3, theme);
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error adding score: " + e.getMessage());
        }
    }
    
    public static List<ScoreEntry> getAllScores() {
        List<ScoreEntry> scores = new ArrayList<>();
        String sql = "SELECT username, score, theme, date_time FROM scores ORDER BY score DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String username = rs.getString("username");
                int score = rs.getInt("score");
                String theme = rs.getString("theme");
                LocalDateTime dateTime = rs.getTimestamp("date_time").toLocalDateTime();
                
                scores.add(new ScoreEntry(username, score, theme, dateTime));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all scores: " + e.getMessage());
        }
        
        return scores;
    }
    
    public static List<ScoreEntry> getTopScores(int limit) {
        List<ScoreEntry> scores = new ArrayList<>();
        String sql = "SELECT username, score, theme, date_time FROM scores ORDER BY score DESC LIMIT ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String username = rs.getString("username");
                int score = rs.getInt("score");
                String theme = rs.getString("theme");
                LocalDateTime dateTime = rs.getTimestamp("date_time").toLocalDateTime();
                
                scores.add(new ScoreEntry(username, score, theme, dateTime));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting top scores: " + e.getMessage());
        }
        
        return scores;
    }
    
    public static int getUserHighScore(String username) {
        String sql = "SELECT MAX(score) as high_score FROM scores WHERE username = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("high_score");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user high score: " + e.getMessage());
        }
        
        return 0;
    }
    
    // Test database connection
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✓ Database connection successful!");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed!");
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }
}
