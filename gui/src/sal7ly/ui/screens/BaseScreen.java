package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;

/**
 * The shared frame of a provider screen: design coordinates, the breadcrumb at
 * the top of the content area, the page heading, and a section header. Every
 * provider screen is a JPanel laid out on the 1440x1024 design canvas; this base
 * keeps that bookkeeping in one place instead of in every screen.
 */
public abstract class BaseScreen extends JPanel {

    protected static final int MARGIN = 112;
    protected static final int CONTENT_W = 1216;

    protected BaseScreen() {
        setLayout(null);
        setOpaque(false);
    }

    /** A right-aligned text line. x is the right edge, the way the design reads. */
    protected JLabel label(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        int pad = 20;
        int lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }

    protected JLabel right(String text, Font f, Color c, int x, int y, int w, int h) {
        return label(text, f, c, x, y, w, h, JLabel.RIGHT);
    }

    /** "‹ parent / current" at the top of the content area. */
    protected void breadcrumb(String parent, String current) {
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(right(parent, Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18));
        add(right(current, Theme.medium(12), Theme.INK, 1188, 101, 68, 18));
    }

    /** The page title and its one-line explanation. */
    protected void heading(String title, String subtitle) {
        add(right(title, Theme.bold(36), Theme.INK, MARGIN, 135, CONTENT_W, 49));
        if (subtitle != null && !subtitle.isEmpty()) {
            add(right(subtitle, Theme.regular(16), Theme.MUTED, MARGIN, 188, CONTENT_W, 24));
        }
    }

    /** A section title with an optional line of help under it. */
    protected void sectionTitle(String title, String sub, int y) {
        add(right(title, Theme.bold(20), Theme.INK, MARGIN, y, CONTENT_W, 27));
        if (sub != null && !sub.isEmpty()) {
            add(right(sub, Theme.regular(12), Theme.MUTED, MARGIN, y + 31, CONTENT_W, 22));
        }
    }

    /** The navy hero panel with its title, its line of help and an optional figure. */
    protected void banner(String kicker, String title, String sub, String figure, String figureNote) {
        add(right(kicker, Theme.regular(12), new Color(0xA9BFE2), 1180, 174, 148, 26));
        add(right(title, Theme.bold(36), Color.WHITE, 478, 212, 802, 49));
        add(right(sub, Theme.regular(12), new Color(0xE6EDF7), 478, 270, 802, 29));
        if (figure != null) {
            add(right(figure, Theme.bold(36), Theme.NAVY, 184, 198, 222, 49));
            add(right(figureNote, Theme.regular(12), Theme.MUTED, 184, 251, 222, 23));
        }
    }

    /** Paints the navy hero panel behind the banner text. */
    protected void paintBanner(java.awt.Graphics2D g2) {
        Ui.roundRect(g2, Theme.NAVY, Theme.px(MARGIN), Theme.px(139), Theme.px(CONTENT_W), Theme.px(194),
                Theme.fx(16));
    }

    /** Paints the white counter card that sits inside the navy banner. */
    protected void paintBannerCounter(java.awt.Graphics2D g2) {
        Ui.roundRect(g2, Color.WHITE, Theme.px(160), Theme.px(182), Theme.px(270), Theme.px(108), Theme.fx(16));
    }
}
