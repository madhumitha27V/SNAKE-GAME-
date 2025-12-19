package com.madhu.snake;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private GameFrame gameFrame;
    
    public LoginPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setPreferredSize(new Dimension(640, 640));
        setBackground(new Color(20, 20, 20));
        setLayout(null);
        
        createComponents();
    }
    
    private void createComponents() {
        // Title
        JLabel titleLabel = new JLabel("SNAKE GAME");
        titleLabel.setBounds(120, 100, 400, 60);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 50));
        titleLabel.setForeground(new Color(0, 255, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Login to Play");
        subtitleLabel.setBounds(120, 170, 400, 30);
        subtitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(subtitleLabel);
        
        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(170, 250, 120, 30);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        usernameLabel.setForeground(Color.WHITE);
        add(usernameLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(170, 285, 300, 40);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setBackground(new Color(50, 50, 50));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 0), 2));
        add(usernameField);
        
        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(170, 345, 120, 30);
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passwordLabel.setForeground(Color.WHITE);
        add(passwordLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(170, 380, 300, 40);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setBackground(new Color(50, 50, 50));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 0), 2));
        add(passwordField);
        
        // Login Button
        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(220, 450, 200, 45);
        loginButton.setFont(new Font("Arial", Font.BOLD, 18));
        loginButton.setBackground(new Color(0, 255, 0));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        loginButton.addActionListener(e -> handleLogin());
        add(loginButton);
        
        // Signup Link
        JLabel signupLinkLabel = new JLabel("Don't have an account?");
        signupLinkLabel.setBounds(200, 510, 180, 25);
        signupLinkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupLinkLabel.setForeground(Color.WHITE);
        add(signupLinkLabel);
        
        JButton signupLinkButton = new JButton("Sign Up");
        signupLinkButton.setBounds(380, 510, 70, 25);
        signupLinkButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signupLinkButton.setForeground(new Color(0, 200, 255));
        signupLinkButton.setContentAreaFilled(false);
        signupLinkButton.setBorderPainted(false);
        signupLinkButton.setFocusPainted(false);
        signupLinkButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupLinkButton.addActionListener(e -> gameFrame.showSignupPanel());
        add(signupLinkButton);
        
        // Add Enter key listener for password field
        passwordField.addActionListener(e -> handleLogin());
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill in all fields!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (DataManager.authenticateUser(username, password)) {
            gameFrame.showGamePanel(username);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Invalid username or password!", 
                "Login Failed", 
                JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
