package sal7ly.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Single source of truth for the Sal7ly look: colours, type, radii, spacing.
 * The values are read from the Figma file, so a screen built with these
 * constants matches the design instead of approximating it.
 *
 * Everything is expressed in design pixels (the 1440x1024 frame). Theme.scale
 * turns those into screen pixels once, at startup, so the whole UI can shrink
 * to fit a smaller laptop without touching a single screen class.
 */
public final class Theme {

    /* ---- colours ---- */
    public static final Color PAGE         = new Color(0xF5F7FA);
    public static final Color SURFACE      = Color.WHITE;
    public static final Color NAVY         = new Color(0x002664);
    public static final Color INK          = new Color(0x0F172A);
    public static final Color MUTED        = new Color(0x5A6472);
    public static final Color LINE         = new Color(0xE3E8EF);
    public static final Color CHIP         = new Color(0xE6EDF7);
    public static final Color EMERGENCY    = new Color(0xD92D20);
    public static final Color EMERGENCY_BG = new Color(0xFEF3F2);
    public static final Color SUCCESS      = new Color(0x12B76A);
    public static final Color WARNING      = new Color(0xF79009);

    /* ---- radii ---- */
    public static final float R_CARD = 16f;
    public static final float R_CTRL = 8f;
    public static final float R_CHIP = 12f;

    /* ---- design canvas ---- */
    public static final int WIDTH  = 1440;
    public static final int HEIGHT = 1024;

    /* ---- type ---- */
    private static final Map<String, Font> LOADED = new HashMap<String, Font>();
    private static String family = Font.SANS_SERIF;
    private static double scale = 1.0;

    private Theme() {
    }

    /* ---- scaling ---- */

    public static void setScale(double s) { scale = s; }
    public static double scale()         { return scale; }

    /** design pixels -> screen pixels (positions, sizes, spacing). */
    public static int px(double design)  { return (int) Math.round(design * scale); }

    /** design pixels -> screen pixels, float flavour. */
    public static float fx(double design) { return (float) (design * scale); }

    /* ---- fonts ---- */

    public static Font regular(float size) { return font("Regular", size); }
    public static Font medium(float size)  { return font("Medium", size); }
    public static Font bold(float size)    { return font("Bold", size); }

    private static Font font(String style, float designSize) {
        // whole pixel sizes: a fractional size drifts wider than the box it was
        // measured for in the design, and labels then clip at non 1.0 scales
        float size = Math.max(1f, Math.round(designSize * scale));
        Font base = LOADED.get(style);
        if (base != null) {
            return base.deriveFont(size);
        }
        int s = "Bold".equals(style) ? Font.BOLD : Font.PLAIN;
        return new Font(family, s, Math.max(1, Math.round(size)));
    }

    /** Loads IBM Plex Sans Arabic from ./fonts or from the jar; falls back to a system face. */
    public static void load() {
        for (String style : new String[]{"Regular", "Medium", "Bold", "SemiBold"}) {
            String name = "IBMPlexSansArabic-" + style + ".ttf";
            try {
                Font f = null;
                File disk = new File("fonts/" + name);
                if (disk.isFile()) {
                    f = Font.createFont(Font.TRUETYPE_FONT, disk);
                } else {
                    InputStream in = Theme.class.getResourceAsStream("/fonts/" + name);
                    if (in != null) {
                        f = Font.createFont(Font.TRUETYPE_FONT, in);
                        in.close();
                    }
                }
                if (f != null) {
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                    LOADED.put(style, f);
                }
            } catch (Exception ignored) {
                // fall through to system fonts
            }
        }
        if (!LOADED.isEmpty()) {
            family = LOADED.get("Regular").getFamily();
            return;
        }
        List<String> avail = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String c : new String[]{"IBM Plex Sans Arabic", "Segoe UI", "Noto Sans Arabic",
                "Tahoma", "Arial", "DejaVu Sans", Font.SANS_SERIF}) {
            if (avail.contains(c) && new Font(c, Font.PLAIN, 14).canDisplay('\u0634')) {
                family = c;
                return;
            }
        }
    }

    public static String familyName() { return family; }
}
