package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;

/** The product footer: copyright, links, tagline and the wordmark. */
public class Footer extends JPanel {

    public Footer() {
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(0, Theme.px(93)));

        label("© 2026 صلحلي", Theme.medium(12), JLabel.LEFT, 112, 969, 160, 24);

        // right edge of each link, from the design
        String[][] links = {
                {"الرئيسية", "803"}, {"طلباتي", "742"}, {"متجر قطع الغيار", "689"},
                {"انضم كفني", "593"}, {"سياسة الخصوصية", "520"}};
        for (String[] l : links) {
            label(l[0], Theme.medium(12), JLabel.RIGHT, Integer.parseInt(l[1]) - 110, 969, 110, 24);
        }

        // the design's tagline ends at x=1209, just before the logo slot
        label("سوق خدمات الصيانة وقطع الغيار الموثّق في مصر", Theme.regular(15), JLabel.RIGHT,
                929, 973, 280, 28);
        Logo logo = new Logo();
        logo.setBounds(Theme.px(1230), Theme.px(967 - 931), Theme.px(75), Theme.px(24));
        add(logo);
    }

    private JLabel label(String text, Font f, int align, int x, int y, int w, int h) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(Theme.MUTED);
        l.setHorizontalAlignment(align);
        // the footer sits at y=931 in the frame, so its children are placed relative to it
        l.setBounds(Theme.px(x), Theme.px(y - 931), Theme.px(w), Theme.px(h));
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
