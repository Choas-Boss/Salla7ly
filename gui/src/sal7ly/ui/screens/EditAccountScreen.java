package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

/** Edit name and email. Numbers are design pixels. */
public class EditAccountScreen extends JPanel {

    public EditAccountScreen(String name, String email, BiConsumer<String, String> save, Runnable cancel) {
        setLayout(null);
        setOpaque(false);
        label(this, "\u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u0628\u064a\u0627\u0646\u0627\u062a", Theme.bold(26), 336, 134, 768, 40);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        place(this, card, 336, 187, 768, 220);
        JTextField nameField = field(name);
        JTextField emailField = field(email);
        label(card, "\u0627\u0644\u0627\u0633\u0645", Theme.medium(14), 25, 20, 718, 24);
        place(card, nameField, 25, 50, 718, 44);
        label(card, "\u0627\u0644\u0628\u0631\u064a\u062f \u0627\u0644\u0625\u0644\u0643\u062a\u0631\u0648\u0646\u064a (\u0627\u062e\u062a\u064a\u0627\u0631\u064a)", Theme.medium(14), 25, 115, 718, 24);
        place(card, emailField, 25, 145, 718, 44);

        JButton ok = new FlatButton("\u062d\u0641\u0638", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        ok.addActionListener(e -> {
            if (nameField.getText().isBlank()) {
                sal7ly.ui.components.AppDialog.showMessageDialog(this, "\u0627\u0643\u062a\u0628 \u0627\u0644\u0627\u0633\u0645");
                return;
            }
            save.accept(nameField.getText().trim(), emailField.getText().trim());
        });
        place(this, ok, 924, 430, 180, 50);

        JButton back = new FlatButton("\u0625\u0644\u063a\u0627\u0621", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.addActionListener(e -> cancel.run());
        place(this, back, 770, 430, 140, 50);
    }

    private static JTextField field(String value) {
        JTextField f = new JTextField(value == null ? "" : value);
        f.setFont(Theme.regular(15));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12))));
        return f;
    }

    private static void label(JComponent parent, String value, Font font, int x, int y, int w, int h) {
        JLabel l = new JLabel(value, JLabel.RIGHT);
        l.setFont(font);
        l.setForeground(Theme.INK);
        place(parent, l, x, y, w, h);
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }
}