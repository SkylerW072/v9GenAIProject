package snailsoup;


import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageLoader {

    private static final int SPRITE_WIDTH = 150;
    private static final int SPRITE_HEIGHT = 150;

    // -------------------------------
    // 1. RESIZED LOADER (for sprites)
    // -------------------------------

    public static BufferedImage loadAbsolute(String path) {
        try {
            BufferedImage img = ImageIO.read(new File(path));
            if (img == null) return null;
            Image scaled = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            BufferedImage resized = new BufferedImage(150, 150, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = resized.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(scaled, 0, 0, null);
            g2.dispose();
            return resized;
        } catch (Exception e) {
            System.err.println("Failed to loadAbsolute: " + path);
            // e.printStackTrace();
            return null;
        }
    }



    // ----------------------------------------
    // 2. RAW LOADER (for full-size background)
    // ----------------------------------------
    public static BufferedImage loadRaw(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (Exception e) {
            System.err.println("Failed to loadRaw: " + path);
            // e.printStackTrace();
            return null;
        }
    }

}
