package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;

/** Details of one client request. Numbers are design pixels. */
public class ClientRequestDetailsScreen extends JPanel {

    public ClientRequestDetailsScreen(long id, String status, String description,
                                      String street, String building, Runnable back) {
        this(id, status, description, street, building, back, null, null);
    }

    public ClientRequestDetailsScreen(long id, String status, String description, String street, String building, Runnable back, String actionLabel, Runnable onAction) {
        setLayout(null);
        setOpaque(false);

        text(this, "\u062a\u0641\u0627\u0635\u064a\u0644 \u0627\u0644\u0637\u0644\u0628",
                Theme.bold(28), Theme.INK, 336, 110, 768, 40);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        place(this, card, 336, 170, 768, 420);

        row(card, 25, "\u0631\u0642\u0645 \u0627\u0644\u0637\u0644\u0628", String.valueOf(id));
        row(card, 80, "\u0627\u0644\u062d\u0627\u0644\u0629", status);
        row(card, 135, "\u0627\u0644\u0634\u0627\u0631\u0639", street);
        row(card, 190, "\u0631\u0642\u0645 \u0627\u0644\u0639\u0645\u0627\u0631\u0629", building);

        text(card, "\u0627\u0644\u0648\u0635\u0641", Theme.regular(15), Theme.MUTED, 25, 245, 718, 28);
        JTextArea area = new JTextArea(description);
        area.setFont(Theme.medium(15));
        area.setForeground(Theme.INK);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        place(card, scroll, 25, 280, 718, 115);

        JButton button = new FlatButton("\u0631\u062c\u0648\u0639 \u0644\u0637\u0644\u0628\u0627\u062a\u064a",
                FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        button.addActionListener(e -> back.run());
        place(this, button, 924, 615, 180, 50);
        if (actionLabel != null && onAction != null) {
            JButton ab = new FlatButton(actionLabel, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            ab.addActionListener(e -> onAction.run());
            place(this, ab, 336, 615, 220, 50);
        }
    }

    private static void row(JComponent card, int y, String name, String value) {
        text(card, name, Theme.regular(15), Theme.MUTED, 543, y, 200, 28);
        JLabel l = new JLabel(value, JLabel.LEFT);
        l.setFont(Theme.bold(15));
        l.setForeground(Theme.INK);
        place(card, l, 25, y, 500, 28);
        JSeparator line = new JSeparator();
        line.setForeground(Theme.LINE);
        place(card, line, 25, y + 40, 718, 2);
    }

    private static void text(JComponent parent, String value, Font font, Color color,
                             int x, int y, int w, int h) {
        JLabel l = new JLabel(value, JLabel.RIGHT);
        l.setFont(font);
        l.setForeground(color);
        place(parent, l, x, y, w, h);
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }
}