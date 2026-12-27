package sal7ly.ui.screens;

import sal7ly.model.Models.PagedResult;
import sal7ly.model.Models.RepairRequestSummaryDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Account settings of the signed-in client. Numbers are design pixels. */
public class AccountSettingsPanel extends JPanel {

    private final JLabel city;
    private final JLabel count;
    private final JLabel categories;

    public AccountSettingsPanel(String name, String phone,
                                Supplier<PagedResult<RepairRequestSummaryDto>> requests, java.util.function.Supplier<String> email,
                                Runnable edit, Runnable password, Runnable logout) {
        setLayout(null);
        setOpaque(false);

        text(this, "\u0627\u0644\u0631\u0626\u064a\u0633\u064a\u0629  \u2039  \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u062d\u0633\u0627\u0628",
                Theme.regular(12), Theme.MUTED, 1000, 98, 329, 24);
        text(this, "\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u062d\u0633\u0627\u0628",
                Theme.bold(26), Theme.INK, 336, 134, 768, 40);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        place(this, card, 336, 187, 768, 330);
        row(card, 0, "\u0627\u0644\u0627\u0633\u0645", name);
        row(card, 1, "\u0631\u0642\u0645 \u0627\u0644\u0645\u0648\u0628\u0627\u064a\u0644", phone);
        city = row(card, 2, "\u0645\u062f\u064a\u0646\u0629 \u0622\u062e\u0631 \u0637\u0644\u0628", "...");
        count = row(card, 3, "\u0639\u062f\u062f \u0627\u0644\u0637\u0644\u0628\u0627\u062a", "...");
        categories = row(card, 4, "\u0623\u0642\u0633\u0627\u0645 \u0637\u0644\u0628\u0627\u062a\u0643", "...");
        row(card, 5, "\u062d\u0627\u0644\u0629 \u0627\u0644\u062d\u0633\u0627\u0628", "\u0646\u0634\u0637");

        JLabel mail = row(card, 6, "\u0627\u0644\u0628\u0631\u064a\u062f \u0627\u0644\u0625\u0644\u0643\u062a\u0631\u0648\u0646\u064a", "...");
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() { return email.get(); }
            @Override protected void done() {
                try {
                    String value = get();
                    mail.setText(value == null || value.isBlank() ? "-" : value);
                } catch (Exception ex) {
                    mail.setText("-");
                }
            }
        }.execute();

        JButton change = new FlatButton("\u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u0628\u064a\u0627\u0646\u0627\u062a",
                FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        change.addActionListener(e -> edit.run());
        place(this, change, 336, 540, 768, 50);

        JButton out = new FlatButton("\u062a\u0633\u062c\u064a\u0644 \u0627\u0644\u062e\u0631\u0648\u062c",
                FlatButton.Variant.DANGER, Theme.R_CTRL, 15);
        out.addActionListener(e -> logout.run());
        place(this, out, 336, 660, 768, 50);

        JButton secret = new FlatButton("\u062a\u063a\u064a\u064a\u0631 \u0643\u0644\u0645\u0629 \u0627\u0644\u0645\u0631\u0648\u0631",
                FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        secret.addActionListener(e -> password.run());
        place(this, secret, 336, 600, 768, 50);

        load(requests);
    }

    private void load(Supplier<PagedResult<RepairRequestSummaryDto>> requests) {
        new SwingWorker<PagedResult<RepairRequestSummaryDto>, Void>() {
            @Override protected PagedResult<RepairRequestSummaryDto> doInBackground() {
                return requests.get();
            }
            @Override protected void done() {
                try {
                    var result = get();
                    var items = result.items();
                    count.setText(String.valueOf(result.total()));
                    city.setText(items.stream()
                            .max((a, b) -> Long.compare(a.id(), b.id()))
                            .map(r -> r.cityNameAr()).orElse("-"));
                    String names = items.stream().map(r -> r.categoryNameAr())
                            .filter(n -> n != null && !n.isBlank()).distinct()
                            .collect(Collectors.joining(" \u00b7 "));
                    categories.setText(names.isEmpty() ? "-" : names);
                } catch (Exception ex) {
                    city.setText("-");
                    count.setText("-");
                    categories.setText("-");
                }
            }
        }.execute();
    }

    private static JLabel row(JComponent card, int index, String name, String value) {
        int y = 20 + index * 43;
        text(card, name, Theme.regular(15), Theme.MUTED, 543, y, 200, 28);
        JLabel l = new JLabel(value, JLabel.LEFT);
        l.setFont(index == 0 ? Theme.bold(15) : Theme.regular(15));
        l.setForeground(Theme.INK);
        place(card, l, 25, y, 500, 28);
        return l;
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