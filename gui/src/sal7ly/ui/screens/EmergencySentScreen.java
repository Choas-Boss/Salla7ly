package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;

/** Confirmation after an emergency request. Numbers are design pixels. */
public class EmergencySentScreen extends JPanel {

    public EmergencySentScreen(long requestId, Runnable myRequests, Runnable home) {
        setLayout(null);
        setOpaque(false);

        RoundPanel banner = new RoundPanel(new Color(0xECFDF3), Theme.SUCCESS, Theme.R_CHIP);
        text(banner, "\u062a\u0645 \u0625\u0631\u0633\u0627\u0644 \u0637\u0644\u0628 \u0627\u0644\u0637\u0648\u0627\u0631\u0626 \u0628\u0646\u062c\u0627\u062d",
                Theme.medium(15), Theme.INK, JLabel.RIGHT, 16, 0, 734, 50);
        place(this, banner, 336, 134, 768, 50);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        place(card, new CheckMark(), 352, 30, 64, 64);
        text(card, "\u0631\u0642\u0645 \u0637\u0644\u0628\u0643: " + requestId,
                Theme.bold(26), Theme.INK, JLabel.CENTER, 0, 110, 768, 40);
        text(card, "\u0627\u0644\u062d\u0627\u0644\u0629: \u0628\u0627\u0646\u062a\u0638\u0627\u0631 \u0641\u0646\u064a",
                Theme.medium(16), Theme.EMERGENCY, JLabel.CENTER, 0, 158, 768, 30);
        text(card, "\u062a\u0642\u062f\u0631 \u062a\u062a\u0627\u0628\u0639 \u0627\u0644\u0637\u0644\u0628 \u0645\u0646 \u0635\u0641\u062d\u0629 \u0637\u0644\u0628\u0627\u062a\u064a",
                Theme.regular(14), Theme.MUTED, JLabel.CENTER, 0, 196, 768, 28);
        place(this, card, 336, 202, 768, 250);

        JButton mine = new FlatButton("\u0637\u0644\u0628\u0627\u062a\u064a", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        mine.addActionListener(e -> myRequests.run());
        place(this, mine, 924, 474, 180, 50);

        JButton back = new FlatButton("\u0627\u0644\u0631\u0626\u064a\u0633\u064a\u0629", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.addActionListener(e -> home.run());
        place(this, back, 770, 474, 140, 50);
    }

    private static class CheckMark extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(0xECFDF3));
            g2.fillOval(0, 0, w - 1, h - 1);
            g2.setColor(Theme.SUCCESS);
            g2.setStroke(new BasicStroke(Theme.fx(5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolyline(new int[]{w * 28 / 100, w * 43 / 100, w * 72 / 100},
                    new int[]{h * 52 / 100, h * 67 / 100, h * 36 / 100}, 3);
            g2.dispose();
        }
    }

    private static void text(JComponent parent, String value, Font font, Color color, int align,
                             int x, int y, int w, int h) {
        JLabel l = new JLabel(value, align);
        l.setFont(font);
        l.setForeground(color);
        place(parent, l, x, y, w, h);
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }
}