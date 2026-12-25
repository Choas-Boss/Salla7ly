package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** The "nothing here yet" panel: a dashed box with a title and a line of help. */
public class EmptyState extends JPanel {

    private final String title;
    private final String hint;

    public EmptyState(String title, String hint) {
        this.title = title;
        this.hint = hint;
        setLayout(null);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        float r = Theme.fx(Theme.R_CARD);
        g2.setColor(new java.awt.Color(0xEDF1F7));
        g2.setStroke(new BasicStroke(Math.max(1f, Theme.fx(1.5f)), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND, 1f, new float[]{Theme.fx(6), Theme.fx(6)}, 0f));
        g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, r * 2, r * 2));

        java.awt.Font f = Theme.bold(18);
        Ui.text(g2, title, f, Theme.INK, w / 2f, h / 2f - Theme.fx(4), Ui.CENTER, true);
        if (hint != null && !hint.isEmpty()) {
            java.awt.Font s = Theme.regular(13);
            Ui.text(g2, hint, s, Theme.MUTED, w / 2f, h / 2f + Theme.fx(26), Ui.CENTER, true);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
