package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A JPanel that paints a rounded background and an optional 1px border. */
public class RoundPanel extends JPanel {

    private final Color fill;
    private final Color border;
    private final float radius;

    public RoundPanel(Color fill, Color border, float radiusDesign) {
        this.fill = fill;
        this.border = border;
        this.radius = Theme.fx(radiusDesign);
        setOpaque(false);
        setLayout(null);
    }

    public RoundPanel(Color fill, float radiusDesign) {
        this(fill, null, radiusDesign);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                    Math.round(radius * 2), Math.round(radius * 2));
        }
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    Math.round(radius * 2), Math.round(radius * 2));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
