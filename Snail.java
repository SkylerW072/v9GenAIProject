package snailsoup;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Snail: step-based movement (STEP pixels per key action) with bobbing animation.
 */
public class Snail {
    public static final int WIDTH = 80;
    public static final int HEIGHT = 40;
    public static final int STEP = 8;

    private int x, y;
    private int w = WIDTH, h = HEIGHT;
    private boolean facingRight = true;
    private float bob = 0f;

    private final GamePanel panel;

    public Snail(int x, int y, GamePanel panel) {
        this.x = x; this.y = y; this.panel = panel;
    }

    public void stepLeft() {
        x -= STEP;
        facingRight = false;
        if (x < 4) x = 4;
        bob += 0.6f;
    }

    public void stepRight() {
        x += STEP;
        facingRight = true;
        if (x > GamePanel.WIDTH - w - 4) x = GamePanel.WIDTH - w - 4;
        bob += 0.6f;
    }

    public void updateAnimation() {
        bob += 0.08f;
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 10, y, w - 20, h - 4);
    }

    public void draw(Graphics2D g) {
        int dy = (int) (Math.sin(bob) * 3);
        // body
        g.setColor(new Color(90,150,90));
        g.fillOval(x + 6, y + 8 + dy, w - 20, h - 12);
        // head (depending on facing)
        if (facingRight) {
            g.fillOval(x + w - 28, y - 6 + dy, 30, 30);
            g.setColor(Color.darkGray);
            g.fillRect(x + w - 16, y - 10 + dy, 4, 10);
            // shell on left
            g.setColor(new Color(200,140,60));
            g.fillOval(x, y - 12 + dy, 60, 48);
            g.setColor(new Color(160,110,40));
            g.drawOval(x + 6, y - 6 + dy, 40, 32);
        } else {
            g.fillOval(x - 10, y - 6 + dy, 30, 30);
            g.setColor(Color.darkGray);
            g.fillRect(x - 6, y - 10 + dy, 4, 10);
            // shell on right
            g.setColor(new Color(200,140,60));
            g.fillOval(x + 20, y - 12 + dy, 60, 48);
            g.setColor(new Color(160,110,40));
            g.drawOval(x + 26, y - 6 + dy, 40, 32);
        }
    }
}
