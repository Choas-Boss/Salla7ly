package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A real JButton (so it clicks, focuses and fires actions) drawn flat and
 * rounded in the Sal7ly palette.
 */
public class FlatButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Variant variant;
    private final float radius;
    private boolean hover;

    public FlatButton(String label, Variant variant, float radiusDesign, float fontSize) {
        super(label);
        this.variant = variant;
        this.radius = Theme.fx(radiusDesign);
        setFont(Theme.medium(fontSize));
        setForeground(foregroundFor(variant));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(java.awt.event.MouseEvent e)  { hover = false; repaint(); }
        });
    }

    private static Color foregroundFor(Variant v) {
        switch (v) {
            case PRIMARY:
            case DANGER:
                return Color.WHITE;
            default:
                return Theme.INK;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = null, line = null;
        switch (variant) {
            case PRIMARY:   bg = hover ? Theme.NAVY.brighter() : Theme.NAVY; break;
            case DANGER:    bg = hover ? Theme.EMERGENCY.brighter() : Theme.EMERGENCY; break;
            case SECONDARY: bg = hover ? new Color(0xF7F9FC) : Theme.SURFACE; line = Theme.LINE; break;
            case GHOST:     bg = hover ? Theme.CHIP : new Color(0, 0, 0, 0); break;
        }
        if (bg != null && bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                    Math.round(radius * 2), Math.round(radius * 2));
        }
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    Math.round(radius * 2), Math.round(radius * 2));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
