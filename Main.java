package snailsoup;

import javax.swing.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snail Soup");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel panel = new GamePanel();
            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // request focus so key bindings work
            SwingUtilities.invokeLater(() -> {
                if (!panel.requestFocusInWindow()) panel.requestFocus();
            });

            // Pause/resume when window loses/gains focus
            frame.addWindowFocusListener(new WindowFocusListener() {
                @Override
                public void windowGainedFocus(WindowEvent e) {
                    panel.resumeGame();
                }

                @Override
                public void windowLostFocus(WindowEvent e) {
                    panel.pauseGame();
                }
            });
        });
    }
}

