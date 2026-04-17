package main.java.com.example;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExcelLikeApp app = new ExcelLikeApp();
            app.setVisible(true);
        });
    }
}