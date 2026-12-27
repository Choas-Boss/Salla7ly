package sal7ly.ui.screens;

import sal7ly.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** Small layout helpers for the emergency flow. */
final class Place {
    static void at(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }

    static JLabel text(JComponent parent, String value, Font font, Color color, int align,
                       int x, int y, int w, int h) {
        JLabel label = new JLabel(value, align);
        label.setFont(font);
        label.setForeground(color);
        at(parent, label, x, y, w, h);
        return label;
    }
}