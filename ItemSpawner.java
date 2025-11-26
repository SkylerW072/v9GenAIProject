package snailsoup;

import javax.swing.*;
import java.util.Random;

/**
 * Spawns batches of 1-5 items every 15 seconds.
 */
public class ItemSpawner {
    private final GamePanel panel;
    private final Random rng = new Random();
    private final Timer spawnTimer;

    public ItemSpawner(GamePanel panel) {
        this.panel = panel;
        spawnTimer = new Timer(15_000, e -> spawnBatchRandomItems());
    }

    public void startSpawnTimer() { spawnTimer.start(); }
    public void stopSpawnTimer() { spawnTimer.stop(); }

    public void spawnBatchRandomItems() {
        int n = 1 + rng.nextInt(5); // 1-5
        for (int i = 0; i < n; i++) spawnRandomItem();
    }

    public void spawnRandomItem() {
        ItemType[] types = ItemType.values();
        ItemType t = types[rng.nextInt(types.length)];

        int x = 40 + rng.nextInt(Math.max(1, GamePanel.WIDTH - 80));
        int y = panel.getGroundY() - 16 - rng.nextInt(8);
        panel.addItem(new Item(x, y, t, panel.getSpriteFor(t)));

        /*
        Item it = new Item(x, y, t, panel.getSpriteFor(t));
        panel.addItem(it);
        System.out.println("Spawned " + t + " at x=" + x + " y=" + y + " spriteNull=" + (it.sprite==null));

         */
    }

}
