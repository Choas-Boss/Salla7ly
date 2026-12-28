package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The صلحلي wordmark.
 *
 * The artwork is baked into assets/logo.png from the team's own SVG, so the app
 * has no SVG library, no network call and no external dependency at runtime: the
 * PNG is read from assets/ next to the app, gui/assets/ from repo root, or from
 * inside the jar. If the asset is missing, the wordmark falls back to type so a
 * screen never renders blank.
 */
public class Logo extends JComponent {

    private static final Color BRAND_BLUE = new Color(0x00, 0x46, 0xAD);
    private static final int DEFAULT_HEIGHT = 36;

    private static BufferedImage image;
    private static boolean tried;
    /** Scaled copies, keyed by target size, so a repaint never rescales. */
    private static final Map<String, BufferedImage> SCALED = new HashMap<String, BufferedImage>();

    private final int preferredHeight;

    public Logo() {
        this(DEFAULT_HEIGHT);
    }

    public Logo(int preferredHeight) {
        this.preferredHeight = Math.max(18, preferredHeight);
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        BufferedImage img = image();
        if (img != null && img.getHeight() > 0) {
            float ar = img.getWidth() / (float) img.getHeight();
            return new Dimension(Math.max(1, Math.round(preferredHeight * ar)), preferredHeight);
        }
        return new Dimension(Math.round(preferredHeight * 2.8f), preferredHeight);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    public static synchronized BufferedImage image() {
        if (tried) {
            return image;
        }
        tried = true;
        try {
            String[] diskPaths = {"assets/logo.png", "gui/assets/logo.png"};
            for (String path : diskPaths) {
                File disk = new File(path);
                if (disk.isFile()) {
                    image = ImageIO.read(disk);
                    if (image != null) {
                        return image;
                    }
                }
            }
            InputStream in = Logo.class.getResourceAsStream("/assets/logo.png");
            if (in != null) {
                try {
                    image = ImageIO.read(in);
                } finally {
                    in.close();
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
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        enableQuality(g2);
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
            int fontSize = Math.max(16, Math.round(h * 0.65f));
            Font f = Theme.bold(fontSize);
            g2.setFont(f);
            g2.setColor(BRAND_BLUE);
            FontMetrics fm = g2.getFontMetrics();
            String text = "صلحلي";
            g2.drawString(text, w - fm.stringWidth(text), (h + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }

    /**
     * Generates crisp square app icons (for JFrame.setIconImages) so the Windows
     * titlebar and taskbar icon never squish the wide horizontal wordmark.
     */
    public static List<Image> appIcons() {
        int[] sizes = {16, 24, 32, 48, 64};
        List<Image> icons = new ArrayList<Image>(sizes.length);
        for (int s : sizes) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            enableQuality(g);

            int arc = Math.max(4, Math.round(s * 0.28f));
            g.setColor(BRAND_BLUE);
            g.fillRoundRect(0, 0, s, s, arc, arc);

            g.setColor(Color.WHITE);
            g.translate(s / 2.0, s / 2.0);
            g.rotate(Math.toRadians(-45));
            double len = s * 0.28;
            g.fill(new RoundRectangle2D.Double(-s * 0.065, -s * 0.02, s * 0.13, len * 1.18, s * 0.06, s * 0.06));
            Area head = new Area(new Ellipse2D.Double(-s * 0.16, -len * 1.15, s * 0.32, s * 0.32));
            head.subtract(new Area(new RoundRectangle2D.Double(-s * 0.055, -len * 1.25, s * 0.11, s * 0.19, 1.5, 1.5)));
            g.fill(head);
            g.dispose();
            icons.add(img);
        }
        return icons;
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
        enableQuality(g);
        g.drawImage(src, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }

    private static void enableQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
    }

    /** Convenience for tests and the renderer: is the real artwork available? */
    public static boolean available() {
        return image() != null;
    }
}
