package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A small rounded label: status chips like "طلب صيانة" or "طوارئ". */
public class Pill extends JLabel {

    private final Color bg;
    private final Color fg;
    private final boolean warning;
    private final float radius;

    public Pill(String text, Color bg, Color fg, float radiusDesign, float fontSize, boolean warning) {
        super(text);
        this.bg = bg;
        this.fg = fg;
        this.warning = warning;
        this.radius = Theme.fx(radiusDesign);
        setFont(Theme.medium(fontSize));
        setForeground(fg);
        setOpaque(false);
        setHorizontalAlignment(RIGHT);
        setVerticalAlignment(CENTER);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, Theme.px(warning ? 22 : 8), 0, Theme.px(8)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                Math.round(radius * 2), Math.round(radius * 2));
        if (warning) {
            float s = Theme.fx(12);
            Ui.warn(g2, Theme.fx(8), (getHeight() - s) / 2f, s, fg);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
