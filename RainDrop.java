package snailsoup;

import java.awt.*;

/**
 * Visual raindrop with smoothing. update() is called every frame.
 */
public class RainDrop {
    public int x;
    public float y;
    public float speed;

    public RainDrop(int x, int y, float speed) {
        this.x = x; this.y = y; this.speed = speed;
    }

    public void update() {
        y += speed;
        speed += 0.02f;
        if (y > GamePanel.HEIGHT) {
            y = -10;
            x = (int) (Math.random() * GamePanel.WIDTH);
            speed = 2 + (float) (Math.random() * 3);
        }
    }

    public void draw(Graphics2D g) {
        g.setColor(new Color(180,210,240,200));
        g.drawLine(x, (int) y, x, (int) (y + 8));
    }
}
