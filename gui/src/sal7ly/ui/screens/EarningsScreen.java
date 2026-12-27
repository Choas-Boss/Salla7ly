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

/**
 * "شغلي والأرباح — الأرباح" (added screen).
 *
 * The balance the technician can ask for, what the month has brought in, and
 * the ledger behind it. Nothing moves money: the transfer button opens the
 * payout sheet, which is a mock like everything else here.
 */
public class EarningsScreen extends BaseScreen {

    public interface Actions {
        void requestPayout();
    }

    private static final String[][] LEDGER = {
            {"تركيب سخان غاز · منى سعيد", "النهاردة · 6:20 م", "+ 640 ج.م"},
            {"تسليك بالوعة الحمام · أحمد عبد الله", "23 ديسمبر · 4:10 م", "+ 150 ج.م"},
            {"كشف تسريب في الحمام · نهى رمضان", "22 ديسمبر · 1:30 م", "+ 120 ج.م"},
            {"تحويل على حسابك · بنك مصر", "20 ديسمبر · 9:00 ص", "− 2,000 ج.م"},
    };

    public EarningsScreen(Actions actions) {
        breadcrumb("شغلي والأرباح", "الأرباح");
        heading("الأرباح", "كل جنيه كسبته من الشغل، واللي مستني التحويل.");

        Balance balance = new Balance("4,860 ج.م", "الرصيد المتاح للتحويل", "آخر تحويل: 20 ديسمبر");
        balance.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(CONTENT_W), Theme.px(180));
        add(balance);

        FlatButton payout = new FlatButton("اطلب تحويل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        payout.setBounds(Theme.px(MARGIN + 40), Theme.px(288), Theme.px(190), Theme.px(50));
        payout.addActionListener(e -> {
            if (actions != null) {
                actions.requestPayout();
            }
        });
        add(payout);

        stat(0, "3,240", "أرباح الشهر ده", "من 9 شغلانات", Theme.NAVY);
        stat(1, "1,120", "مستحق عند عملاء", "هيتحول بعد ما يقفلوا", Theme.WARNING);
        stat(2, "12,400", "اتحوّل من الأول", "من بداية الحساب", Theme.SUCCESS);

        sectionTitle("آخر الحركات", "كل حركة على رصيدك، بالتاريخ.", 576);
        Card ledger = new Card();
        ledger.setBounds(Theme.px(MARGIN), Theme.px(630), Theme.px(CONTENT_W), Theme.px(LEDGER.length * 68 + 8));
        add(ledger);
        for (int i = 0; i < LEDGER.length; i++) {
            boolean out = LEDGER[i][2].startsWith("−");
            ListRow row = new ListRow(LEDGER[i][0], LEDGER[i][1], LEDGER[i][2],
                    out ? Theme.MUTED : Theme.SUCCESS, i < LEDGER.length - 1, true);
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

    /** The navy balance panel: the figure on the right, the note under it. */
    private static class Balance extends JPanel {
        private final String amount;
        private final String caption;
        private final String note;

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
            int w = getWidth();
            int h = getHeight();
            Ui.roundRect(g2, Theme.NAVY, 0, 0, w, h, Theme.fx(16));
            Ui.text(g2, caption, Theme.regular(13), new Color(0xA9BFE2), w - Theme.px(40),
                    Theme.px(46), Ui.RIGHT, true);
            Ui.text(g2, amount, Theme.bold(44), Color.WHITE, w - Theme.px(40),
                    Theme.px(108), Ui.RIGHT, true);
            Ui.text(g2, note, Theme.regular(12), new Color(0xE6EDF7), w - Theme.px(40),
                    Theme.px(146), Ui.RIGHT, true);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
