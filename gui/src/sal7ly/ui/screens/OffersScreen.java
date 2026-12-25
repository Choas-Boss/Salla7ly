package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StatCard;
import sal7ly.ui.components.Tabs;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * "عروضي — كل العروض اللي بعتها" (added screen).
 *
 * The technician's own offers, newest first, with the state the client has left
 * them in. Filter chips switch the list; every row opens the offer.
 */
public class OffersScreen extends BaseScreen {

    public interface Actions {
        void openOffer(String title);

        void filter(int index);
    }

    private final Actions actions;
    private Card list;
    private int shown;

    public OffersScreen(Actions actions) {
        this.actions = actions;

        breadcrumb("لوحة الفني", "عروضي");
        heading("عروضي", "كل العروض اللي بعتها للعملاء، وحالتها عندهم.");

        stat(0, String.valueOf(count("مفتوح")), "عروض مفتوحة", "مستنية رد العميل", Theme.NAVY);
        stat(1, String.valueOf(count("مقبول")), "عروض مقبولة", "هتظهر في شغلي", Theme.SUCCESS);
        stat(2, String.valueOf(count("مرفوض")), "عروض مرفوضة", "من غير ما تأثر على تقييمك", Theme.EMERGENCY);

        Tabs tabs = new Tabs(new String[]{"الكل", "مفتوحة", "مقبولة", "مرفوضة"}, 0, index -> {
            if (this.actions != null) {
                this.actions.filter(index);
            }
            rebuild(index);
        });
        tabs.setBounds(Theme.px(MARGIN), Theme.px(380), Theme.px(CONTENT_W), Theme.px(38));
        add(tabs);

        rebuild(0);
    }

    /** How many offers sit in one state, so the counters match the list. */
    private static int count(String state) {
        int n = 0;
        for (State.Offer offer : State.I.offers) {
            if (state.equals(offer.state)) {
                n++;
            }
        }
        return n;
    }

    private void stat(int i, String value, String label, String note, Color accent) {
        StatCard c = new StatCard(value, label, note, accent);
        int w = 392, gap = 20;
        int x = MARGIN + (2 - i) * (w + gap);
        c.setBounds(Theme.px(x), Theme.px(232), Theme.px(w), Theme.px(120));
        add(c);
    }

    private void rebuild(int filter) {
        if (list != null) {
            remove(list);
        }
        list = new Card();
        int rowH = 78;
        int y = 0;
        int count = 0;
        for (State.Offer offer : State.I.offers) {
            if (filter > 0 && !matches(filter, offer.state)) {
                continue;
            }
            addRow(offer, y);
            y += rowH;
            count++;
        }
        int height = Math.max(1, y) + 8;
        list.setBounds(Theme.px(MARGIN), Theme.px(440), Theme.px(CONTENT_W), Theme.px(height));
        add(list);
        shown = count;
        revalidate();
        repaint();
    }

    private boolean matches(int filter, String state) {
        switch (filter) {
            case 1: return "مفتوح".equals(state);
            case 2: return "مقبول".equals(state);
            case 3: return "مرفوض".equals(state);
            default: return true;
        }
    }

    private void addRow(State.Offer offer, int y) {
        final String title = offer.title;
        ListRow row = new ListRow(title, offer.meta, null, Theme.MUTED, true);
        row.setBounds(0, Theme.px(y), Theme.px(CONTENT_W), Theme.px(78));
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (actions != null) {
                    actions.openOffer(title);
                }
            }
        });
        list.add(row);

        Color bg = Theme.CHIP, fg = Theme.NAVY;
        if ("مقبول".equals(offer.state)) {
            bg = new Color(0xE8F7F0);
            fg = Theme.SUCCESS;
        } else if ("مرفوض".equals(offer.state)) {
            bg = Theme.EMERGENCY_BG;
            fg = Theme.EMERGENCY;
        }
        Pill pill = new Pill(offer.state, bg, fg, Theme.R_CHIP, 12f, false);
        int pw = (int) Ui.width(offer.state, Theme.medium(12), true) + Theme.px(28);
        pill.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18) + Theme.px(140) + Theme.px(18),
                Theme.px(y + 26), pw, Theme.px(26));
        list.add(pill);

        JLabel price = new JLabel(offer.price);
        price.setFont(Theme.bold(16));
        price.setForeground(Theme.NAVY);
        price.setHorizontalAlignment(JLabel.RIGHT);
        price.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18), Theme.px(y + 28), Theme.px(140), Theme.px(24));
        list.add(price);

        FlatButton open = new FlatButton("التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        open.setBounds(Theme.px(24), Theme.px(y + 21), Theme.px(96), Theme.px(38));
        open.addActionListener(e -> {
            if (actions != null) {
                actions.openOffer(title);
            }
        });
        list.add(open);
    }

    /** How many rows the current filter leaves on screen; used by the self-test. */
    public int visibleRows() {
        return shown;
    }
}
