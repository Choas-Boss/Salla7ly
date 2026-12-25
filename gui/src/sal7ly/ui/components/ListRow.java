package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * One line of a list: a title, a line of detail under it, and an optional value
 * or chip on the opposite side. The divider under it is drawn only when another
 * row follows, so a card ends without a stray line.
 */
public class ListRow extends JPanel {

    private final String title;
    private final String meta;
    private final String trailing;
    private final Color trailingColor;
    private final boolean divider;
    private final boolean trailingBold;

    public ListRow(String title, String meta, String trailing, Color trailingColor, boolean divider) {
        this(title, meta, trailing, trailingColor, divider, true);
    }

    public ListRow(String title, String meta, String trailing, Color trailingColor,
                   boolean divider, boolean trailingBold) {
        this.title = title;
        this.meta = meta;
        this.trailing = trailing;
        this.trailingColor = trailingColor;
        this.divider = divider;
        this.trailingBold = trailingBold;
        setLayout(null);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = Theme.px(24);
        int w = getWidth();
        int h = getHeight();

        Font titleFont = Theme.medium(16);
        Font metaFont = Theme.regular(13);

        float titleBaseline = Ui.baselineIn(Theme.fx(16), Theme.fx(24), titleFont);
        Ui.text(g2, title, titleFont, Theme.INK, w - pad, titleBaseline, Ui.RIGHT, true);
        if (meta != null && !meta.isEmpty()) {
            float metaBaseline = Ui.baselineIn(Theme.fx(46), Theme.fx(22), metaFont);
            Ui.text(g2, meta, metaFont, Theme.MUTED, w - pad, metaBaseline, Ui.RIGHT, true);
        }
        if (trailing != null && !trailing.isEmpty()) {
            Font f = trailingBold ? Theme.bold(16) : Theme.medium(14);
            float baseline = Ui.baselineIn(0, h, f);
            Ui.text(g2, trailing, f, trailingColor, pad, baseline, Ui.LEFT, true);
        }
        if (divider) {
            g2.setColor(Theme.LINE);
            g2.fillRect(pad, h - 1, w - pad * 2, 1);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
