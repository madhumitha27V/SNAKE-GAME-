package com.madhu.snake;

import javax.swing.*;
import java.awt.*;

public class SignupPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private GameFrame gameFrame;
    
    public SignupPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setPreferredSize(new Dimension(640, 640));
        setBackground(new Color(20, 20, 20));
        setLayout(null);
        
        createComponents();
    }
    
    private void createComponents() {
        // Title
        JLabel titleLabel = new JLabel("SNAKE GAME");
        titleLabel.setBounds(120, 80, 400, 60);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 50));
        titleLabel.setForeground(new Color(0, 255, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Create Account");
        subtitleLabel.setBounds(120, 150, 400, 30);
        subtitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(subtitleLabel);
        
        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(170, 220, 120, 30);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        usernameLabel.setForeground(Color.WHITE);
        add(usernameLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(170, 255, 300, 40);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setBackground(new Color(50, 50, 50));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 0), 2));
        add(usernameField);
        
        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(170, 310, 120, 30);
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passwordLabel.setForeground(Color.WHITE);
        add(passwordLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(170, 345, 300, 40);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setBackground(new Color(50, 50, 50));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 0), 2));
        add(passwordField);
        
        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setBounds(170, 400, 180, 30);
        confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        confirmLabel.setForeground(Color.WHITE);
        add(confirmLabel);
        
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(170, 435, 300, 40);
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 16));
        confirmPasswordField.setBackground(new Color(50, 50, 50));
        confirmPasswordField.setForeground(Color.WHITE);
        confirmPasswordField.setCaretColor(Color.WHITE);
        confirmPasswordField.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 0), 2));
        add(confirmPasswordField);
        
        // Sign Up Button
        JButton signupButton = new JButton("SIGN UP");
        signupButton.setBounds(220, 500, 200, 45);
        signupButton.setFont(new Font("Arial", Font.BOLD, 18));
        signupButton.setBackground(new Color(0, 255, 0));
        signupButton.setForeground(Color.BLACK);
        signupButton.setFocusPainted(false);
        signupButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        signupButton.addActionListener(e -> handleSignup());
        add(signupButton);
        
        // Login Link
        JLabel loginLinkLabel = new JLabel("Already have an account?");
        loginLinkLabel.setBounds(200, 560, 180, 25);
        loginLinkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginLinkLabel.setForeground(Color.WHITE);
        add(loginLinkLabel);
        
        JButton loginLinkButton = new JButton("Login");
        loginLinkButton.setBounds(380, 560, 60, 25);
        loginLinkButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginLinkButton.setForeground(new Color(0, 200, 255));
        loginLinkButton.setContentAreaFilled(false);
        loginLinkButton.setBorderPainted(false);
        loginLinkButton.setFocusPainted(false);
        loginLinkButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLinkButton.addActionListener(e -> gameFrame.showLoginPanel());
        add(loginLinkButton);
    }
    
    private void handleSignup() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill in all fields!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this, 
                "Username must be at least 3 characters!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, 
                "Password must be at least 4 characters!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Passwords do not match!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (DataManager.registerUser(username, password)) {
            JOptionPane.showMessageDialog(this, 
                "Account created successfully!\nPlease login to continue.", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            gameFrame.showLoginPanel();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Username already exists!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
