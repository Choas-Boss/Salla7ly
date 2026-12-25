package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A small figure card: the number, what it counts, and an optional note. */
public class StatCard extends JPanel {

    private final String value;
    private final String label;
    private final String note;
    private final Color accent;

    public StatCard(String value, String label, String note, Color accent) {
        this.value = value;
        this.label = label;
        this.note = note;
        this.accent = accent;
        setLayout(null);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Ui.roundRect(g2, Theme.SURFACE, 0, 0, w, h, Theme.fx(Theme.R_CARD));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), 0, 0, w, h, Theme.fx(Theme.R_CARD));

        int pad = Theme.px(22);
        Font big = Theme.bold(30);
        Ui.text(g2, value, big, accent, w - pad, Ui.baselineIn(Theme.fx(22), Theme.fx(40), big), Ui.RIGHT, true);

        Font lab = Theme.medium(14);
        Ui.text(g2, label, lab, Theme.INK, w - pad, Ui.baselineIn(Theme.fx(64), Theme.fx(22), lab), Ui.RIGHT, true);

        if (note != null && !note.isEmpty()) {
            Font n = Theme.regular(12);
            Ui.text(g2, note, n, Theme.MUTED, w - pad, Ui.baselineIn(Theme.fx(88), Theme.fx(20), n), Ui.RIGHT, true);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
