package sal7ly.ui.screens;

import sal7ly.ui.Theme;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

/**
 * The one text helper the onboarding screens share. They are plain panels (the
 * wizard has no breadcrumb bar of its own), so the label placement that
 * BaseScreen gives the provider screens lives here instead.
 */
final class ScreenKit {

    private ScreenKit() {
    }

    /** A text line placed in design coordinates. x is the right edge when align is RIGHT. */
    static JLabel label(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        int pad = 20;
        int lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }
}
