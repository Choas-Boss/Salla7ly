package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.StatCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

/** "شغلي والأرباح — الأرباح" */
public class EarningsScreen extends BaseScreen {

    public interface Actions {
        void requestPayout();
    }

    public EarningsScreen(Actions actions) {
        this("0 ج.م", "0 ج.م", "0 ج.م", "من 0 شغلانات", 0, List.of(), actions);
    }

    /** ledgerRows: each item is {title, subtitle, amountText, "true"/"false"} */
    public EarningsScreen(
            String totalEarned,
            String monthEarned,
            String pendingEarned,
            String monthNote,
            int completedCount,
            List<String[]> ledgerRows,
            Actions actions
    ) {
        breadcrumb("شغلي والأرباح", "الأرباح");
        heading("الأرباح", "كل جنيه كسبته من الشغل، واللي لسه شغّال.");

        Balance balance = new Balance(
                totalEarned,
                "إجمالي الأرباح المكتملة",
                "السعر المتفق عليه + قطع الغيار المعتمدة"
        );
        balance.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(CONTENT_W), Theme.px(180));
        add(balance);

        FlatButton payout = new FlatButton("اطلب تحويل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        payout.setBounds(Theme.px(MARGIN + 40), Theme.px(288), Theme.px(190), Theme.px(50));
        payout.addActionListener(e -> {
            if (actions != null) actions.requestPayout();
        });
        add(payout);

        stat(0, monthEarned, "أرباح الشهر ده", monthNote, Theme.NAVY);
        stat(1, pendingEarned, "شغل قيد التنفيذ", "يتضاف للأرباح بعد الإكمال", Theme.WARNING);
        stat(2, String.valueOf(completedCount), "شغلانات مكتملة", "إجمالي الشغل اللي خلص", Theme.SUCCESS);

        sectionTitle("آخر الحركات", "كل شغلانة مكتملة أو جارية، بالمبلغ.", 576);
        Card ledger = new Card();
        if (ledgerRows == null || ledgerRows.isEmpty()) {
            ledger.setBounds(Theme.px(MARGIN), Theme.px(630), Theme.px(CONTENT_W), Theme.px(88));
            ledger.add(label("لا توجد حركات مالية مسجلة حتى الآن.",
                    Theme.regular(15), Theme.MUTED, 20, 30, CONTENT_W - 40, 28, JLabel.CENTER));
            add(ledger);
            return;
        }

        ledger.setBounds(Theme.px(MARGIN), Theme.px(630), Theme.px(CONTENT_W), Theme.px(ledgerRows.size() * 68 + 8));
        add(ledger);
        for (int i = 0; i < ledgerRows.size(); i++) {
            String[] entry = ledgerRows.get(i);
            boolean completed = "true".equals(entry[3]);
            ListRow row = new ListRow(entry[0], entry[1], entry[2],
                    completed ? Theme.SUCCESS : Theme.MUTED, i < ledgerRows.size() - 1, true);
            row.setBounds(0, Theme.px(i * 68), Theme.px(CONTENT_W), Theme.px(68));
            ledger.add(row);
        }
    }

    private void stat(int i, String value, String label, String note, Color accent) {
        StatCard c = new StatCard(value, label, note, accent);
        int w = 392, gap = 20;
        c.setBounds(Theme.px(MARGIN + (2 - i) * (w + gap)), Theme.px(436), Theme.px(w), Theme.px(116));
        add(c);
    }

    private static class Balance extends JPanel {
        private final String amount, caption, note;

        Balance(String amount, String caption, String note) {
            this.amount = amount;
            this.caption = caption;
            this.note = note;
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Ui.roundRect(g2, Theme.NAVY, 0, 0, w, h, Theme.fx(16));
            Ui.text(g2, caption, Theme.regular(13), new Color(0xA9BFE2), w - Theme.px(40), Theme.px(46), Ui.RIGHT, true);
            Ui.text(g2, amount, Theme.bold(44), Color.WHITE, w - Theme.px(40), Theme.px(108), Ui.RIGHT, true);
            Ui.text(g2, note, Theme.regular(12), new Color(0xE6EDF7), w - Theme.px(40), Theme.px(146), Ui.RIGHT, true);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}