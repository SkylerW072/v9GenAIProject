package snailsoup;

import java.awt.*;
import java.util.Random;

/**
 * Top leaf that occasionally drips. Drip position is advanced on update().
 */
public class SoupStation {
    public final int x, y;
    private Drip drip = null;
    private float dripSpeed = 0f;
    private final Random rng = new Random();

    public SoupStation(int x, int y) { this.x = x; this.y = y; }

    public void update() {
        if (drip != null) {
            drip.y += dripSpeed;
            dripSpeed += 0.08f;
            // don't auto-clear here; GamePanel checks ground collision visually
            if (drip.y > GamePanel.HEIGHT) drip = null;
        } else {
            if (rng.nextDouble() < 0.004) startDrip();
        }
    }

    public void startDrip() {
        drip = new Drip(x, y + 10);
        dripSpeed = 1.2f + rng.nextFloat() * 1.4f;
    }

    public boolean hasDrip() { return drip != null; }
    public float getDripY() { return drip == null ? y + 10f : drip.y; }
    public void clearDrip() { drip = null; dripSpeed = 0f; }

    public void draw(Graphics2D g) {
        g.setColor(new Color(40,120,40));
        g.fillOval(x - 28, y - 10, 56, 28);
        g.setColor(new Color(30,100,30));
        g.drawOval(x - 20, y - 6, 40, 16);
        // drip drawn by GamePanel as needed for consistency
    }

    private static class Drip { float x, y; Drip(float x, float y) { this.x = x; this.y = y; } }
}
