package sal7ly.ui.screens;

import sal7ly.api.MyOfferDto;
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
import java.util.ArrayList;
import java.util.List;

/**
 * "عروضي — كل العروض اللي بعتها" (added screen).
 *
 * The technician's own offers from GET /api/offers/mine, newest first, with the state
 * the client has left them in. Filter chips switch the list; every row opens the offer.
 * Built in one of three states by the caller (loading, data, error), like RequestsScreen.
 */
public class OffersScreen extends BaseScreen {

    public interface Actions {
        void openOffer(MyOfferDto offer);

        void filter(int index);

        default void retry() { }
    }

    private enum Mode { DATA, LOADING, ERROR }

    private final Actions actions;
    private final Mode mode;
    private final String error;
    private final List<MyOfferDto> offers;

    private Card list;
    private int shown;

    public OffersScreen(List<MyOfferDto> offers, Actions actions) {
        this(offers, Mode.DATA, null, actions);
    }

    private OffersScreen(List<MyOfferDto> offers, Mode mode, String error, Actions actions) {
        this.offers = offers == null ? new ArrayList<MyOfferDto>() : new ArrayList<MyOfferDto>(offers);
        this.mode = mode;
        this.error = error;
        this.actions = actions;

        breadcrumb("لوحة الفني", "عروضي");
        heading("عروضي", "كل العروض اللي بعتها للعملاء، وحالتها عندهم.");

        int open = count("Pending");
        int accepted = count("Accepted");
        int refused = count("Rejected") + count("Withdrawn");

        stat(0, String.valueOf(open), offerWord(open, "مفتوح", "مفتوحة"),
                "مستنية رد العميل", Theme.NAVY);
        stat(1, String.valueOf(accepted), offerWord(accepted, "مقبول", "مقبولة"),
                "هتظهر في شغلي", Theme.SUCCESS);
        stat(2, String.valueOf(refused), offerWord(refused, "مرفوض", "مرفوضة"),
                "من غير ما تأثر على تقييمك", Theme.EMERGENCY);

        Tabs tabs = new Tabs(new String[]{"الكل", "مفتوحة", "مقبولة", "مقفولة"}, 0, index -> {
            if (this.actions != null) {
                this.actions.filter(index);
            }
            rebuild(index);
        });
        tabs.setBounds(Theme.px(MARGIN), Theme.px(380), Theme.px(CONTENT_W), Theme.px(38));
        add(tabs);

        rebuild(0);
    }

    /** The screen while GET /api/offers/mine is still running. */
    public static OffersScreen loading(Actions actions) {
        return new OffersScreen(new ArrayList<MyOfferDto>(), Mode.LOADING, null, actions);
    }

    /** The screen when the fetch failed; the button asks the caller to try again. */
    public static OffersScreen error(String message, Actions actions) {
        return new OffersScreen(new ArrayList<MyOfferDto>(), Mode.ERROR, message, actions);
    }

    /**
     * The caption under the big numeral, which already carries the count: the noun agrees
     * with a preceding numeral, so 1, 2 and 11 and up take the singular and 3 to 10 take
     * the plural. The dual is only used where the number is part of the sentence.
     */
    static String offerWord(int n, String one, String many) {
        return (n >= 3 && n <= 10) ? "عروض " + many : "عرض " + one;
    }

    /** How many offers sit in one state, so the counters match the list. */
    private int count(String state) {
        int n = 0;
        for (MyOfferDto offer : offers) {
            if (state.equals(offer.status())) {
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

        if (mode == Mode.DATA) {
            for (MyOfferDto offer : offers) {
                if (filter > 0 && !matches(filter, offer.status())) {
                    continue;
                }
                addRow(offer, y);
                y += rowH;
                count++;
            }
        } else {
            int h = mode == Mode.LOADING ? 120 : 170;
            String title = mode == Mode.LOADING ? "جاري تحميل عروضك..." : "تعذر تحميل عروضك";
            String message = mode == Mode.LOADING
                    ? "ثواني وهتظهر كل العروض اللي بعتها."
                    : (error == null ? "حاول تاني." : error);
            list.add(label(title, Theme.bold(20), Theme.INK, MARGIN + 24, 28, CONTENT_W - 48, 27, JLabel.RIGHT));
            list.add(label(message, Theme.regular(15), Theme.MUTED, MARGIN + 24, 66, CONTENT_W - 48, 24, JLabel.RIGHT));
            if (mode == Mode.ERROR) {
                FlatButton retry = new FlatButton("حاول تاني", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
                retry.setBounds(Theme.px(24), Theme.px(104), Theme.px(140), Theme.px(44));
                retry.addActionListener(e -> actions.retry());
                list.add(retry);
            }
            y = h;
            count = 0;
        }

        if (mode == Mode.DATA && count == 0) {
            String title = offers.isEmpty() ? "مفيش عروض لسه" : "مفيش عروض في الحالة دي";
            String message = offers.isEmpty()
                    ? "أول ما تبعت عرض على طلب، هتلاقيه هنا."
                    : "جرّب تبويب تاني فوق.";
            list.add(label(title, Theme.bold(20), Theme.INK, MARGIN + 24, 28, CONTENT_W - 48, 27, JLabel.RIGHT));
            list.add(label(message, Theme.regular(15), Theme.MUTED, MARGIN + 24, 66, CONTENT_W - 48, 24, JLabel.RIGHT));
            y = 120;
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
            case 1: return "Pending".equals(state);
            case 2: return "Accepted".equals(state);
            case 3: return "Rejected".equals(state) || "Withdrawn".equals(state);
            default: return true;
        }
    }

    private void addRow(final MyOfferDto offer, int y) {
        String title = offer.requestTitle() == null || offer.requestTitle().isBlank()
                ? "طلب #" + offer.requestId()
                : offer.requestTitle();
        String meta = offer.sentAt() == null || offer.sentAt().isBlank()
                ? "—"
                : "اتبعت " + offer.sentAt();

        ListRow row = new ListRow(title, meta, null, Theme.MUTED, true);
        row.setBounds(0, Theme.px(y), Theme.px(CONTENT_W), Theme.px(78));
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (actions != null) {
                    actions.openOffer(offer);
                }
            }
        });
        list.add(row);

        String state = statusArabic(offer.status());
        Color bg = Theme.CHIP, fg = Theme.NAVY;
        if ("Accepted".equals(offer.status())) {
            bg = new Color(0xE8F7F0);
            fg = Theme.SUCCESS;
        } else if ("Rejected".equals(offer.status()) || "Withdrawn".equals(offer.status())) {
            bg = Theme.EMERGENCY_BG;
            fg = Theme.EMERGENCY;
        }
        Pill pill = new Pill(state, bg, fg, Theme.R_CHIP, 12f, false);
        int pw = (int) Ui.width(state, Theme.medium(12), true) + Theme.px(28);
        pill.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18) + Theme.px(140) + Theme.px(18),
                Theme.px(y + 26), pw, Theme.px(26));
        list.add(pill);

        JLabel price = new JLabel(money(offer));
        price.setFont(Theme.bold(16));
        price.setForeground(Theme.NAVY);
        price.setHorizontalAlignment(JLabel.RIGHT);
        price.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18), Theme.px(y + 28), Theme.px(140), Theme.px(24));
        list.add(price);

        FlatButton open = new FlatButton("التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        open.setBounds(Theme.px(24), Theme.px(y + 21), Theme.px(96), Theme.px(38));
        open.addActionListener(e -> {
            if (actions != null) {
                actions.openOffer(offer);
            }
        });
        list.add(open);
    }

    static String statusArabic(String status) {
        if ("Accepted".equals(status)) return "مقبول";
        if ("Rejected".equals(status)) return "مرفوض";
        if ("Withdrawn".equals(status)) return "مسحوب";
        if ("Pending".equals(status)) return "مفتوح";
        return status == null ? "غير معروف" : status;
    }

    static String money(MyOfferDto offer) {
        return offer.price() == null ? "—" : offer.price().stripTrailingZeros().toPlainString() + " ج.م";
    }

    /** How many rows the current filter leaves on screen; used by the self-test. */
    public int visibleRows() {
        return shown;
    }

    public boolean isLoading() {
        return mode == Mode.LOADING;
    }

    public boolean isErrorState() {
        return mode == Mode.ERROR;
    }

    public String errorMessage() {
        return error;
    }
}
