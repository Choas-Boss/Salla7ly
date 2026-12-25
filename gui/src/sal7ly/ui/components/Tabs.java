package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * The filter strip used on the list screens: one chip per state, the chosen one
 * filled navy. Real buttons, so a filter actually filters.
 */
public class Tabs extends JPanel {

    public interface Listener {
        void onPick(int index);
    }

    private final JButton[] chips;
    private int active;

    public Tabs(String[] labels, int active, Listener listener) {
        this.active = active;
        this.chips = new JButton[labels.length];
        setLayout(null);
        setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            final String label = labels[i];
            JButton b = new JButton(label) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean on = index == Tabs.this.active;
                    g2.setColor(on ? Theme.NAVY : Theme.SURFACE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.px(28), Theme.px(28));
                    if (!on) {
                        g2.setColor(Theme.LINE);
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.px(28), Theme.px(28));
                    }
                    g2.dispose();
                    setForeground(on ? Color.WHITE : Theme.MUTED);
                    super.paintComponent(g);
                }
            };
            b.setFont(Theme.medium(14));
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setMargin(new java.awt.Insets(0, 0, 0, 0));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> {
                Tabs.this.active = index;
                repaint();
                if (listener != null) {
                    listener.onPick(index);
                }
            });
            chips[i] = b;
            add(b);
        }
        layoutChips(labels);
    }

    private void layoutChips(String[] labels) {
        int x = 0;
        for (int i = labels.length - 1; i >= 0; i--) {
            // laid out right to left, the way the strip reads in Arabic
            int w = Math.max(Theme.px(96), (int) sal7ly.ui.Ui.width(labels[i], Theme.medium(14), true) + Theme.px(44));
            chips[i].setBounds(x, 0, w, Theme.px(38));
            x += w + Theme.px(10);
        }
    }

    public int activeIndex() {
        return active;
    }
}
