package sal7ly.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.text.AttributedString;

/** Small drawing helpers shared by every screen: RTL text, rounded boxes, icons. */
public final class Ui {

    public static final int LEFT = 0, RIGHT = 1, CENTER = 2;

    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private Ui() {
    }

    public static TextLayout layout(String s, Font f, boolean rtl) {
        AttributedString as = new AttributedString(s);
        as.addAttribute(TextAttribute.FONT, f);
        as.addAttribute(TextAttribute.RUN_DIRECTION,
                rtl ? TextAttribute.RUN_DIRECTION_RTL : TextAttribute.RUN_DIRECTION_LTR);
        return new TextLayout(as.getIterator(), FRC);
    }

    public static float width(String s, Font f, boolean rtl) {
        return layout(s, f, rtl).getAdvance();
    }

    /** align: LEFT -> x is the left edge, RIGHT -> x is the right edge, CENTER -> x is the middle. */
    public static void text(Graphics2D g, String s, Font f, Color c,
                            float x, float baseline, int align, boolean rtl) {
        TextLayout l = layout(s, f, rtl);
        float xx = x;
        if (align == RIGHT) xx = x - l.getAdvance();
        else if (align == CENTER) xx = x - l.getAdvance() / 2f;
        g.setColor(c);
        l.draw(g, xx, baseline);
    }

    /** Baseline that puts the text on the optical middle of a box of height h starting at y. */
    public static float baselineIn(float y, float h, Font f) {
        FontMetrics fm = new FontMetrics(f) { };
        return y + (h - (fm.getAscent() + fm.getDescent())) / 2f + fm.getAscent();
    }

    public static void roundRect(Graphics2D g, Color fill, float x, float y, float w, float h, float r) {
        g.setColor(fill);
        g.fill(new RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2));
    }

    public static void roundBorder(Graphics2D g, Color c, float sw, float x, float y, float w, float h, float r) {
        g.setColor(c);
        g.setStroke(new BasicStroke(sw));
        g.draw(new RoundRectangle2D.Float(x + sw / 2, y + sw / 2, w - sw, h - sw, r * 2, r * 2));
    }

    /** Bell used in the top bar. */
    public static void bell(Graphics2D g, float x, float y, float s, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.09f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Float p = new Path2D.Float();
        p.moveTo(x, y + s * 0.70f);
        p.curveTo(x + s * 0.06f, y + s * 0.08f, x + s * 0.30f, y, x + s * 0.5f, y);
        p.curveTo(x + s * 0.70f, y, x + s * 0.94f, y + s * 0.08f, x + s, y + s * 0.70f);
        p.lineTo(x + s * 1.08f, y + s * 0.84f);
        p.lineTo(x - s * 0.08f, y + s * 0.84f);
        p.closePath();
        g.draw(p);
        g.fill(new Ellipse2D.Float(x + s * 0.40f, y + s * 0.90f, s * 0.20f, s * 0.20f));
    }

    /** Warning triangle used on the emergency chip. */
    public static void warn(Graphics2D g, float x, float y, float s, Color c) {
        Path2D.Float p = new Path2D.Float();
        p.moveTo(x + s / 2f, y);
        p.lineTo(x + s, y + s * 0.88f);
        p.lineTo(x, y + s * 0.88f);
        p.closePath();
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.11f)));
        g.draw(p);
        g.fillRect(Math.round(x + s / 2f - 0.6f), Math.round(y + s * 0.34f), 1, Math.max(2, Math.round(s * 0.26f)));
        g.fillRect(Math.round(x + s / 2f - 0.6f), Math.round(y + s * 0.70f), 1, 1);
    }
}
