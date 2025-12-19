package com.madhu.snake;

import javax.swing.*;

public class GameFrame {
    private JFrame frame;
    private LoginPanel loginPanel;
    private SignupPanel signupPanel;
    private GamePanel gamePanel;
    
    public GameFrame(JFrame frame) {
        this.frame = frame;
    }
    
    public void showLoginPanel() {
        frame.getContentPane().removeAll();
        loginPanel = new LoginPanel(this);
        frame.add(loginPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void showSignupPanel() {
        frame.getContentPane().removeAll();
        signupPanel = new SignupPanel(this);
        frame.add(signupPanel);
        frame.revalidate();
        frame.repaint();
    }
    
    public void showGamePanel(String username) {
        frame.getContentPane().removeAll();
        gamePanel = new GamePanel(username);
        frame.add(gamePanel);
        frame.revalidate();
        frame.repaint();
        gamePanel.requestFocusInWindow();
    }
}
