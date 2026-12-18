package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * The صلحلي wordmark.
 *
 * The artwork is baked into assets/logo.png from the team's own SVG, so the app
 * has no SVG library, no network call and no external dependency at runtime: the
 * PNG is read from assets/ next to the app or from inside the jar. If the asset
 * is missing, the wordmark falls back to type so a screen never renders blank.
 */
public class Logo extends JComponent {

    private static BufferedImage image;
    private static boolean tried;
    /** Scaled copies, keyed by target size, so a repaint never rescales. */
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();

    public Logo() {
        setOpaque(false);
    }

    public static synchronized BufferedImage image() {
        if (tried) {
            return image;
        }
        tried = true;
        try {
            File disk = new File("assets/logo.png");
            if (disk.isFile()) {
                image = ImageIO.read(disk);
            } else {
                InputStream in = Logo.class.getResourceAsStream("/assets/logo.png");
                if (in != null) {
                    try {
                        image = ImageIO.read(in);
                    } finally {
                        in.close();
                    }
                }
            }
        } catch (Exception ignored) {
            image = null;
        }
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        BufferedImage img = image();
        if (img != null) {
            float ar = img.getWidth() / (float) img.getHeight();
            int dh = h;
            int dw = Math.round(h * ar);
            if (dw > w) {
                dw = w;
                dh = Math.round(w / ar);
            }
            g2.drawImage(fitted(img, dw, dh), w - dw, (h - dh) / 2, null);
        } else {
            Font f = Theme.bold(22);
            g2.setFont(f);
            g2.setColor(Theme.NAVY);
            FontMetrics fm = g2.getFontMetrics();
            String text = "صلحلي";
            g2.drawString(text, w - fm.stringWidth(text), (h + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }

    /**
     * Downscales in halving steps before the last resize. A single bilinear
     * pass from 412px down to the 75px logo slot loses the stroke contrast,
     * so the wordmark would look washed out at design size.
     */
    private static synchronized BufferedImage fitted(BufferedImage src, int dw, int dh) {
        String key = dw + "x" + dh;
        BufferedImage hit = SCALED.get(key);
        if (hit != null) {
            return hit;
        }
        BufferedImage cur = src;
        int w = src.getWidth();
        int h = src.getHeight();
        while (w / 2 >= dw && h / 2 >= dh) {
            w /= 2;
            h /= 2;
            cur = resize(cur, w, h);
        }
        BufferedImage out = resize(cur, dw, dh);
        SCALED.put(key, out);
        return out;
    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }

    /** Convenience for tests and the renderer: is the real artwork available? */
    public static boolean available() {
        return image() != null;
    }
}
