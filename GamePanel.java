package snailsoup;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/**
 * Main game panel. Handles rendering, update loop (60 FPS), key bindings, inventory UI,
 * crafting, and integration of ItemSpawner and SoupStations.
 */
public class GamePanel extends JPanel {
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 600;
    private final int GROUND_Y = HEIGHT - 120;

    private final int FPS = 60;
    private final int FRAME_MS = 1000 / FPS;

    private Timer mainTimer;
    private boolean running = false; // after title screen
    private final Random rng = new Random();

    // Game objects
    private Snail snail;
    private ItemSpawner spawner;
    private final List<Item> items = new ArrayList<>();
    private final List<RainDrop> rain = new ArrayList<>();
    private final List<SoupStation> stations = new ArrayList<>();
    private final Inventory inventory = new Inventory();
    private BufferedImage background;


    // recipes and soups made
    private final LinkedHashMap<String, Map<ItemType, Integer>> recipes = new LinkedHashMap<>();
    private final Map<String, Integer> soupsMade = new LinkedHashMap<>();

    // item sprites loaded from absolute paths
    private final Map<ItemType, BufferedImage> spriteMap = new EnumMap<>(ItemType.class);

    // UI message
    private String message = "";
    private int messageTimer = 0;

    // absolute paths you provided (used to load sprites)
    // NOTE: these are the exact paths you gave — if a path is wrong the code will print an error and fall back to drawing shapes.
    private static final String PATH_CARROT = "C:\\Users\\realu\\Downloads\\carrot.png";
    private static final String PATH_MUSHROOM = "C:\\Users\\realu\\Downloads\\mushroom.png";
    private static final String PATH_LEAF = "C:\\Users\\realu\\Downloads\\leaf.png";
    private static final String PATH_GRASS = "C:\\Users\\realu\\Downloads\\grass.png";
    private static final String PATH_ACORN = "C:/Users/realu/Downloads/acorn.png";
    private static final String PATH_ACORN_SHELL = "C:\\Users\\realu\\Downloads\\acorn_shell.png";
    private static final String PATH_STICK = "C:\\Users\\realu\\Downloads\\stick.png";
    private static final String PATH_BACKGROUND = "C:\\Users\\realu\\Downloads\\snail_background.png";

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(70, 120, 170));
        setFocusable(true);

        loadSpritesAbsolute();
        initGameObjects();
        buildRecipes();
        installKeyBindings();

        mainTimer = new Timer(FRAME_MS, e -> gameTick());
        mainTimer.start();

        // spawner created but spawn timer starts only after game starts (SPACE)
        spawner = new ItemSpawner(this);
        spawner.spawnBatchRandomItems(); // initial batch
    }

    private void loadSpritesAbsolute() {
        // load images; if any fail, spriteMap entries remain null and Item.draw will fallback
        System.out.println("Loading sprites...");
        spriteMap.put(ItemType.CARROT, ImageLoader.loadAbsolute(PATH_CARROT));
        System.out.println("CARROT -> " + (spriteMap.get(ItemType.CARROT) == null ? "NULL" :
                spriteMap.get(ItemType.CARROT).getWidth() + "x" + spriteMap.get(ItemType.CARROT).getHeight()));

        spriteMap.put(ItemType.MUSHROOM, ImageLoader.loadAbsolute(PATH_MUSHROOM));
        System.out.println("MUSHROOM -> " + (spriteMap.get(ItemType.MUSHROOM) == null ? "NULL" :
                spriteMap.get(ItemType.MUSHROOM).getWidth() + "x" + spriteMap.get(ItemType.MUSHROOM).getHeight()));

        spriteMap.put(ItemType.LEAF, ImageLoader.loadAbsolute(PATH_LEAF));
        System.out.println("LEAF -> " + (spriteMap.get(ItemType.LEAF) == null ? "NULL" :
                spriteMap.get(ItemType.LEAF).getWidth() + "x" + spriteMap.get(ItemType.LEAF).getHeight()));

        spriteMap.put(ItemType.GRASS, ImageLoader.loadAbsolute(PATH_GRASS));
        System.out.println("GRASS -> " + (spriteMap.get(ItemType.GRASS) == null ? "NULL" :
                spriteMap.get(ItemType.GRASS).getWidth() + "x" + spriteMap.get(ItemType.GRASS).getHeight()));

        spriteMap.put(ItemType.ACORN, ImageLoader.loadAbsolute(PATH_ACORN));
        System.out.println("ACORN -> " + (spriteMap.get(ItemType.ACORN) == null ? "NULL" :
                spriteMap.get(ItemType.ACORN).getWidth() + "x" + spriteMap.get(ItemType.ACORN).getHeight()));

        spriteMap.put(ItemType.ACORN_SHELL, ImageLoader.loadAbsolute(PATH_ACORN_SHELL));
        System.out.println("ACORN_SHELL -> " + (spriteMap.get(ItemType.ACORN_SHELL) == null ? "NULL" :
                spriteMap.get(ItemType.ACORN_SHELL).getWidth() + "x" + spriteMap.get(ItemType.ACORN_SHELL).getHeight()));

        spriteMap.put(ItemType.STICK, ImageLoader.loadAbsolute(PATH_STICK));
        System.out.println("STICK -> " + (spriteMap.get(ItemType.STICK) == null ? "NULL" :
                spriteMap.get(ItemType.STICK).getWidth() + "x" + spriteMap.get(ItemType.STICK).getHeight()));

        background = ImageLoader.loadRaw(PATH_BACKGROUND);
        System.out.println("BACKGROUND -> " + (background == null ? "NULL" : background.getWidth()+"x"+background.getHeight()));
    }


    private void initGameObjects() {
        snail = new Snail(WIDTH / 2 - 40, GROUND_Y - 40, this);

        // create soup stations across top
        int leafCount = 6;
        for (int i = 0; i < leafCount; i++) {
            int lx = 40 + i * (WIDTH - 80) / Math.max(1, leafCount - 1);
            stations.add(new SoupStation(lx, 80 + rng.nextInt(30)));
        }

        // rain
        for (int i = 0; i < 140; i++) rain.add(new RainDrop(rng.nextInt(WIDTH), rng.nextInt(HEIGHT), 2 + rng.nextInt(4)));

        // inventory already initialized with zeros in Inventory constructor
    }

    private void buildRecipes() {
        Map<ItemType, Integer> carrot = new EnumMap<>(ItemType.class);
        carrot.put(ItemType.CARROT, 3);
        carrot.put(ItemType.GRASS, 3);
        carrot.put(ItemType.LEAF, 2);
        carrot.put(ItemType.ACORN_SHELL, 1);
        recipes.put("Carrot Soup", carrot);
        soupsMade.put("Carrot Soup", 0);

        Map<ItemType, Integer> mushroom = new EnumMap<>(ItemType.class);
        mushroom.put(ItemType.MUSHROOM, 2);
        mushroom.put(ItemType.GRASS, 3);
        mushroom.put(ItemType.LEAF, 2);
        mushroom.put(ItemType.ACORN_SHELL, 1);
        recipes.put("Mushroom Soup", mushroom);
        soupsMade.put("Mushroom Soup", 0);

        Map<ItemType, Integer> nature = new EnumMap<>(ItemType.class);
        nature.put(ItemType.GRASS, 5);
        nature.put(ItemType.LEAF, 3);
        nature.put(ItemType.ACORN_SHELL, 1);
        recipes.put("Nature Soup", nature);
        soupsMade.put("Nature Soup", 0);
    }

    private void installKeyBindings() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        // LEFT step
        im.put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
        am.put("moveLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) return;
                snail.stepLeft();
            }
        });

        // RIGHT step
        im.put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");
        am.put("moveRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) return;
                snail.stepRight();
            }
        });

        // B: break acorn with stick -> acorn shell (stick consumed)
        im.put(KeyStroke.getKeyStroke('B'), "breakAcorn");
        am.put("breakAcorn", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) return;
                if (inventory.get(ItemType.ACORN) > 0 && inventory.get(ItemType.STICK) > 0) {
                    inventory.add(ItemType.ACORN, -1);
                    inventory.add(ItemType.STICK, -1); // stick consumed
                    inventory.add(ItemType.ACORN_SHELL, 1);
                    showMessage("Broke an acorn into an acorn shell!");
                } else {
                    showMessage("Need 1 Acorn + 1 Stick to break.");
                }
            }
        });

        // D: deposit to craft under drip
        im.put(KeyStroke.getKeyStroke('D'), "deposit");
        am.put("deposit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) return;
                handleDepositAttempt();
            }
        });

        // R: debug spawn
        im.put(KeyStroke.getKeyStroke('R'), "spawnNow");
        am.put("spawnNow", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                spawner.spawnBatchRandomItems();
                showMessage("Spawned batch (debug).");
            }
        });

        // SPACE: start game
        im.put(KeyStroke.getKeyStroke("SPACE"), "start");
        am.put("start", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    running = true;
                    spawner.startSpawnTimer();
                    showMessage("Good luck!");
                }
            }
        });
    }

    private void handleDepositAttempt() {
        SoupStation ss = stationUnderSnail();
        if (ss == null || !ss.hasDrip()) {
            showMessage("Not under a dripping leaf.");
            return;
        }

        List<String> craftable = new ArrayList<>();
        for (Map.Entry<String, Map<ItemType, Integer>> entry : recipes.entrySet()) {
            boolean ok = true;
            for (Map.Entry<ItemType, Integer> req : entry.getValue().entrySet()) {
                if (inventory.get(req.getKey()) < req.getValue()) { ok = false; break; }
            }
            if (ok) craftable.add(entry.getKey());
        }

        if (craftable.isEmpty()) {
            showMessage("You don't have the ingredients for any soup.");
            return;
        }

        String pick = craftable.get(rng.nextInt(craftable.size()));
        Map<ItemType, Integer> req = recipes.get(pick);
        for (Map.Entry<ItemType, Integer> r : req.entrySet()) inventory.add(r.getKey(), -r.getValue());
        soupsMade.put(pick, soupsMade.get(pick) + 1);
        showMessage(pick + " made!");
        ss.clearDrip();
    }

    private void gameTick() {
        // update raindrops and stations always; if running update pick up & snail animation
        for (RainDrop r : rain) r.update();
        for (SoupStation ss : stations) ss.update();

        if (running) {
            snail.updateAnimation();
            checkItemPickup();
        }

        if (messageTimer > 0) {
            messageTimer--;
            if (messageTimer == 0) message = "";
        }

        repaint();
    }

    private void checkItemPickup() {
        Iterator<Item> it = items.iterator();
        while (it.hasNext()) {
            Item itItem = it.next();
            if (snail.getBounds().intersects(itItem.getBounds())) {
                inventory.add(itItem.type, 1);
                it.remove();
            }
        }
    }

    public void addItem(Item item) { items.add(item); }
    public int getGroundY() { return GROUND_Y; }
    public BufferedImage getSpriteFor(ItemType t) { return spriteMap.get(t); }
    public Inventory getInventory() { return inventory; }
    public void showMessage(String m) { message = m; messageTimer = FPS * 2; } // 2 seconds

    public SoupStation stationUnderSnail() {
        Rectangle sb = snail.getBounds();
        int cx = sb.x + sb.width / 2;
        for (SoupStation ss : stations) {
            if (Math.abs(ss.x - cx) < 40) return ss;
        }
        return null;
    }

    public Map<String, Integer> getSoupsMade() { return soupsMade; }

    public void pauseGame() {
        if (mainTimer.isRunning()) mainTimer.stop();
        spawner.stopSpawnTimer();
    }

    public void resumeGame() {
        if (!mainTimer.isRunning()) mainTimer.start();
        if (running) spawner.startSpawnTimer();
    }

    @Override
    protected void paintComponent(Graphics gg) {
        super.paintComponent(gg);
        Graphics2D g = (Graphics2D) gg.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1️⃣ Draw background FIRST
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }


        // rain behind everything
        g.setColor(new Color(180, 210, 240, 150));
        for (RainDrop r : rain) r.draw(g);


        // items (sprites or fallback). draw debug boxes if sprite area invisible.
        for (Item item : items) {
            // draw the item (will draw sprite if available or fallback shape)
            item.draw(g);


            // Debug overlay: draw bounding box so we can see where item is.
            /*
            Rectangle b = item.getBounds();
            g.setColor(new Color(255, 0, 0, 100));
            g.drawRect(b.x, b.y, b.width, b.height);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(Color.YELLOW);
            g.drawString(item.type.name(), b.x + 2, b.y + 12);

             */

        }

        // snail
        snail.draw(g);

        // show acorn shell under drip indicator if available
        SoupStation under = stationUnderSnail();
        if (under != null && under.hasDrip() && inventory.get(ItemType.ACORN_SHELL) > 0) {
            int sx = under.x - 10, sy = (int) under.getDripY() + 12;
            BufferedImage acs = getSpriteFor(ItemType.ACORN_SHELL);
            if (acs != null) g.drawImage(acs, sx, sy, 20, 12, null);
            else {
                g.setColor(new Color(150,110,60));
                g.fillOval(sx, sy, 20, 12);
                g.setColor(new Color(110,80,40));
                g.drawArc(sx, sy, 20, 12, 0, 180);
            }
        }

        // UI: inventory box
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(8, 8, 260, 180, 8, 8);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Inventory:", 18, 28);

        g.setFont(new Font("Monospaced", Font.PLAIN, 13));
        int yy = 48;
        for (ItemType t : ItemType.values()) {
            g.drawString(String.format("%-12s : %2d", t.displayName(), inventory.get(t)), 18, yy);
            yy += 16;
        }

        // soups made
        g.setColor(new Color(0,0,0,150));
        g.fillRoundRect(WIDTH - 220, 8, 210, 120, 8, 8);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Soups Made:", WIDTH - 210, 28);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        int sy = 46;
        for (String s : soupsMade.keySet()) {
            g.drawString(s + " : " + soupsMade.get(s), WIDTH - 210, sy);
            sy += 18;
        }

        // controls
        g.setColor(new Color(255,255,255,200));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("← → Move (step)   B Break acorn+stick -> shell   D Deposit under drip   SPACE Start", 12, HEIGHT - 12);

        // title overlay when not running
        if (!running) {
            g.setColor(new Color(0,0,0,140));
            g.fillRect(0,0, WIDTH, HEIGHT);
            g.setColor(new Color(255,240,200));
            g.setFont(new Font("Serif", Font.BOLD, 48));
            String title = "Snail Soup";
            int tw = g.getFontMetrics().stringWidth(title);
            g.drawString(title, WIDTH/2 - tw/2, HEIGHT/2 - 30);
            g.setFont(new Font("SansSerif", Font.PLAIN, 20));
            String s = "Collect ingredients and make soups under dripping leaves";
            int sw = g.getFontMetrics().stringWidth(s);
            g.drawString(s, WIDTH/2 - sw/2, HEIGHT/2 + 8);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            String instr = "Press SPACE to start";
            int iw = g.getFontMetrics().stringWidth(instr);
            g.drawString(instr, WIDTH/2 - iw/2, HEIGHT/2 + 48);
        }

        // message
        if (!message.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.setColor(new Color(255, 250, 200));
            int sw = g.getFontMetrics().stringWidth(message);
            g.drawString(message, Math.max(10, WIDTH/2 - sw/2), GROUND_Y - 36);
        }

        g.dispose();
    }
}
