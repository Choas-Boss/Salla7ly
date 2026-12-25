package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;

/** The product footer: copyright, links, tagline and the wordmark. */
public class Footer extends JPanel {

    /** provider sections first, in the same order as the top bar, then the site links */
    private static final String[] LINKS = {
            "الطلبات الواردة", "عروضي", "شغلي والأرباح", "حسابي",
            "انضم كفني", "سياسة الخصوصية"};
    /** right edge of the link cluster in the 1440px design */
    private static final int LINKS_RIGHT = 810;
    private static final int LINK_GAP = 18;

    private final JLabel copy;
    private final JLabel[] links = new JLabel[LINKS.length];
    private final JLabel tagline;
    private final Logo logo;

    public Footer() {
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(0, Theme.px(93)));

        copy = label("© 2026 صلحلي", Theme.medium(12), JLabel.LEFT);
        for (int i = 0; i < LINKS.length; i++) {
            links[i] = label(LINKS[i], Theme.medium(12), JLabel.RIGHT);
        }
        // the design's tagline ends at x=1209, just before the logo slot
        tagline = label("سوق خدمات الصيانة وقطع الغيار الموثّق في مصر", Theme.regular(15), JLabel.RIGHT);
        logo = new Logo();
        add(logo);

        // the footer follows the window width like the top bar does
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                layoutChildren();
            }
        });
        layoutChildren();
    }

    @Override
    public void doLayout() {
        layoutChildren();
    }

    /** Left cluster stays on the left edge, links and wordmark on the right edge. */
    private void layoutChildren() {
        int w = getWidth() > 0 ? getWidth() : Theme.px(Theme.WIDTH);

        copy.setBounds(Theme.px(112), Theme.px(38), Theme.px(160), Theme.px(24));
        // laid out right to left so longer provider labels never overlap each other
        int right = w - Theme.px(Theme.WIDTH - LINKS_RIGHT);
        for (int i = 0; i < LINKS.length; i++) {
            int width = Math.max(Theme.px(40), links[i].getPreferredSize().width);
            links[i].setBounds(right - width, Theme.px(38), width, Theme.px(24));
            right -= width + Theme.px(LINK_GAP);
        }
        tagline.setBounds(w - Theme.px(231) - Theme.px(280), Theme.px(42), Theme.px(280), Theme.px(28));
        logo.setBounds(w - Theme.px(135) - Theme.px(75), Theme.px(36), Theme.px(75), Theme.px(24));
    }

    private JLabel label(String text, Font f, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(Theme.MUTED);
        l.setHorizontalAlignment(align);
        add(l);
        return l;
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.LINE);
        g.fillRect(0, 0, getWidth(), 1);
    }
}
