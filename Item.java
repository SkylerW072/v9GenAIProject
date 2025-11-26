package snailsoup;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Item {
    public int x, y;
    public final ItemType type;

    // All sprites now draw 150x150
    private static final int SPRITE_SIZE = 150;

    private float wiggle = (float) (Math.random() * Math.PI * 2);
    final BufferedImage sprite;

    public Item(int x, int y, ItemType type, BufferedImage sprite) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.sprite = sprite;
    }

    public Rectangle getBounds() {
        return new Rectangle(x - 14, y - 14, 28, 28);
    }

    public void draw(Graphics2D g) {
        int wob = (int) (Math.sin(wiggle) * 2);
        wiggle += 0.08f;

        int drawX = x - 70;
        int drawY = y - 140 + wob;

        // ⭐ DRAW FULL 150×150 SPRITE
        if (sprite != null) {
            g.drawImage(sprite, drawX, drawY, SPRITE_SIZE, SPRITE_SIZE, null);
            return;
        }

        // -------- Fallback shapes (rarely used now) ----------
        Rectangle b = getBounds();
        switch (type) {
            case CARROT:
                g.setColor(new Color(230,120,40));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case MUSHROOM:
                g.setColor(new Color(200,80,120));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case LEAF:
                g.setColor(new Color(80,160,60));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case GRASS:
                g.setColor(new Color(100,190,70));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case ACORN:
                g.setColor(new Color(100,60,30));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case ACORN_SHELL:
                g.setColor(new Color(150,110,60));
                g.fillOval(b.x, b.y, b.width, b.height);
                break;
            case STICK:
                g.setColor(new Color(120,80,50));
                g.fillRect(b.x, b.y + b.height/3, b.width, b.height/6);
                break;
        }
    }
}
