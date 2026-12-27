package sal7ly.ui.screens;

import sal7ly.api.OfferDto;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * "06 · /requests/:id/compare — مقارنة العروض" (Figma node 22:1359)
 * عروض الفنيين على طلب العميل، 3 كروت في الصف، وترتيب بالسعر أو التقييم أو الوصول.
 *
 * زي DashboardScreen: الكروت مرسومة في paintComponent، والنصوص والأزرار
 * Components حقيقية فوقها، وكله بإحداثيات الـ Figma (1440x1024).
 *
 * The screen never calls the API itself. It is built in one of three states by the
 * caller - data, loading or error - and reports what the user did through Actions.
 * The client shell loads it in a SwingWorker and rebuilds it with the result, the
 * same way RequestsScreen does.
 *
 * Sorting: the server sorts too (sortBy=price|time|rating) and its tie-breakers are
 * mirrored here, so a chip click re-orders instantly without another round trip and
 * still ends up in the server's order.
 */
public class OfferCompareScreen extends JPanel {

    public interface Actions {
        /** العميل داس "عرض التفاصيل" على عرض. */
        void openOffer(OfferDto offer);

        /** العميل داس "اقبل العرض". التأكيد والنداء للسيرفر مسؤولية اللي بيستدعي. */
        void accept(OfferDto offer);

        /** رجوع لقائمة طلباتي. */
        void back();

        /** إعادة المحاولة بعد خطأ تحميل. */
        default void retry() { }
    }

    // ألوان الحالة من Figma (state/success و state/success-surface)
    private static final Color OK    = new Color(0x1F8A5B);
    private static final Color OK_BG = new Color(0xECFDF3);
    private static final Color BAD   = new Color(0xB42318);
    private static final Color BAD_BG = new Color(0xFEE4E2);
    private static final Color GOLD  = new Color(0xE9A13B);

    // قياسات الكارت من Figma
    private static final double CARD_W = 394.667;
    private static final double CARD_H = 261;
    private static final double GAP    = 16;
    private static final double RIGHT_EDGE = 1328;   // 80 + 32 + 1216
    private static final double TOP    = 187;        // أول صف كروت

    private enum Mode { DATA, LOADING, ERROR }

    private enum Sort {
        PRICE("price"), RATING("rating"), TIME("time");

        final String key;

        Sort(String key) {
            this.key = key;
        }
    }

    private final List<OfferDto> offers;
    private final Actions actions;
    private final Mode mode;
    private final String error;

    private Sort sort = Sort.PRICE;
    private List<OfferDto> shown = new ArrayList<OfferDto>();
    private long cheapestId = -1;

    public OfferCompareScreen(List<OfferDto> offers, Actions actions) {
        this(offers, Mode.DATA, null, actions);
    }

    private OfferCompareScreen(List<OfferDto> offers, Mode mode, String error, Actions actions) {
        this.offers = offers == null ? new ArrayList<OfferDto>() : new ArrayList<OfferDto>(offers);
        this.actions = actions;
        this.mode = mode;
        this.error = error;
        setLayout(null);
        setOpaque(false);
        rebuild();
    }

    /** The screen while the offers are still being fetched. */
    public static OfferCompareScreen loading(Actions actions) {
        return new OfferCompareScreen(new ArrayList<OfferDto>(), Mode.LOADING, null, actions);
    }

    /** The screen when the fetch failed; the button asks the caller to try again. */
    public static OfferCompareScreen error(String message, Actions actions) {
        return new OfferCompareScreen(new ArrayList<OfferDto>(), Mode.ERROR, message, actions);
    }

    // ------------------------------------------------------------------
    //  Build
    // ------------------------------------------------------------------

    private void rebuild() {
        removeAll();

        shown = new ArrayList<OfferDto>(offers);
        Collections.sort(shown, comparator());
        cheapestId = cheapestPendingId();

        breadcrumb();
        add(label(headline(), Theme.bold(26), Theme.INK, 1000, 135, 328, 36, JLabel.RIGHT));

        // أزرار الترتيب: من الشمال أقرب وصول / أعلى تقييم / الأقل سعراً
        add(chip("أقرب وصول", Sort.TIME, 112, 82));
        add(chip("أعلى تقييم", Sort.RATING, 198, 75));
        add(chip("الأقل سعراً", Sort.PRICE, 277, 74));

        if (mode == Mode.LOADING) {
            add(label("جاري تحميل العروض...", Theme.bold(20), Theme.INK, 112, 262, 1216, 27, JLabel.CENTER));
            add(label("ثواني وهتظهر عروض الفنيين على الطلب ده.", Theme.regular(16), Theme.MUTED,
                    112, 298, 1216, 24, JLabel.CENTER));
        } else if (mode == Mode.ERROR) {
            add(label("تعذر تحميل العروض", Theme.bold(20), Theme.INK, 112, 254, 1216, 27, JLabel.CENTER));
            add(label(error == null ? "حاول تاني." : error, Theme.regular(15), Theme.MUTED,
                    112, 290, 1216, 44, JLabel.CENTER));
            FlatButton retry = new FlatButton("حاول تاني", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            retry.setBounds(Theme.px(112 + 1216 / 2 - 70), Theme.px(342), Theme.px(140), Theme.px(44));
            retry.addActionListener(e -> actions.retry());
            add(retry);
        } else if (offers.isEmpty()) {
            add(label("مفيش عروض لسه على الطلب ده.", Theme.bold(20), Theme.INK, 112, 270, 1216, 27, JLabel.CENTER));
            add(label("أول ما فني يبعت عرضه هتلاقيه هنا.", Theme.regular(16), Theme.MUTED, 112, 306, 1216, 24, JLabel.CENTER));
        }

        for (int i = 0; i < shown.size(); i++) {
            addCard(shown.get(i), i);
        }

        revalidate();
        repaint();
    }

    private String headline() {
        if (mode == Mode.LOADING) return "مقارنة العروض";
        if (mode == Mode.ERROR) return "مقارنة العروض";
        return "مقارنة العروض (" + offers.size() + ")";
    }

    private void breadcrumb() {
        add(label("الرئيسية", Theme.medium(12), Theme.MUTED, 1279, 101, 50, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1274, 101, 12, 18, JLabel.CENTER));

        JLabel requests = label("طلباتي", Theme.medium(12), Theme.MUTED, 1233, 101, 36, 18, JLabel.RIGHT);
        requests.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        requests.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { actions.back(); }
        });
        add(requests);

        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1222, 101, 12, 18, JLabel.CENTER));
        add(label("مقارنة العروض", Theme.medium(12), Theme.INK, 1136, 101, 80, 18, JLabel.RIGHT));
    }

    private void addCard(final OfferDto o, int index) {
        double cx = cardX(index);
        double cy = cardY(index);
        double left = cx + 25;
        double w = CARD_W - 50;                       // عرض المحتوى
        double right = left + w;                      // الحافة اليمنى للمحتوى
        double y = cy + 25;

        boolean cheapest = o.getId() == cheapestId;
        boolean pending = "Pending".equals(o.getStatus());

        // From the Figma frame: the "cheapest" badge has its own row above the name, at the
        // start of the row (right edge in RTL), and the card's content moves down by 40px.
        double rowName  = cheapest ? y + 40  : y;
        double rowMeta  = cheapest ? y + 79  : y + 39;
        double rowPrice = cheapest ? y + 115 : y + 75;

        add(label(o.getTechnicianName(), Theme.bold(20), Theme.INK, left, rowName, w, 27, JLabel.RIGHT));

        if (cheapest) {
            Pill badge = new Pill("الأقل سعراً", OK_BG, OK, Theme.R_CHIP, 12f, false);
            badge.setBounds(Theme.px(right - 84), Theme.px(y), Theme.px(84), Theme.px(28));
            add(badge);
        }

        // التقييم: الرقم، ثم نجمة مرسومة (★ مش في الخط)، ثم وقت الوصول
        add(label(String.format(Locale.US, "%.1f", o.getAverageRating()),
                Theme.regular(16), Theme.MUTED, right - 40, rowMeta, 40, 24, JLabel.RIGHT));
        Star star = new Star();
        star.setBounds(Theme.px(right - 40 - 20), Theme.px(rowMeta + 3), Theme.px(15), Theme.px(15));
        add(star);
        add(label("· " + arrival(o.getEstimatedHours()), Theme.regular(16), Theme.MUTED,
                left, rowMeta, w - 62, 24, JLabel.RIGHT));

        add(label(formatPrice(o) + " ج.م", Theme.bold(26), Theme.NAVY, left, rowPrice, w, 36, JLabel.RIGHT));

        double btnY = cheapest ? y + 163 : y + 123;   // from the frame: 375 on the badge card, 335 on the plain ones
        if (pending) {
            FlatButton details = new FlatButton("عرض التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
            details.setBounds(Theme.px(left), Theme.px(btnY), Theme.px(172), Theme.px(48));
            details.addActionListener(e -> actions.openOffer(o));
            add(details);

            FlatButton accept = new FlatButton("اقبل العرض", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            accept.setBounds(Theme.px(left + 173), Theme.px(btnY), Theme.px(172), Theme.px(48));
            accept.addActionListener(e -> actions.accept(o));
            add(accept);
        } else {
            String[] pill = statusPill(o.getStatus());
            boolean accepted = "Accepted".equals(o.getStatus());
            boolean rejected = "Rejected".equals(o.getStatus());
            Color bg = accepted ? OK_BG : (rejected ? BAD_BG : Theme.CHIP);
            Color fg = accepted ? OK : (rejected ? BAD : Theme.MUTED);
            Pill status = new Pill(pill[0], bg, fg, Theme.R_CHIP, 12f, false);
            status.setHorizontalAlignment(JLabel.CENTER);
            status.setBounds(Theme.px(right - 96), Theme.px(btnY + 9), Theme.px(96), Theme.px(26));
            add(status);
        }
    }

    // ------------------------------------------------------------------
    //  Paint: الكروت والـ badge
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        float stroke = Math.max(1f, Theme.fx(1));

        if (mode != Mode.DATA || offers.isEmpty()) {
            Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(TOP), Theme.px(1216), Theme.px(200), Theme.fx(Theme.R_CARD));
            Ui.roundBorder(g2, Theme.LINE, stroke, Theme.px(112), Theme.px(TOP), Theme.px(1216), Theme.px(200), Theme.fx(Theme.R_CARD));
        }

        for (int i = 0; i < shown.size(); i++) {
            int x = Theme.px(cardX(i));
            int y = Theme.px(cardY(i));
            int w = Theme.px(CARD_W);
            int h = Theme.px(CARD_H);

            Ui.roundRect(g2, Theme.SURFACE, x, y, w, h, Theme.fx(Theme.R_CARD));
            Ui.roundBorder(g2, Theme.LINE, stroke, x, y, w, h, Theme.fx(Theme.R_CARD));
        }
        g2.dispose();
    }

    // ------------------------------------------------------------------
    //  Sorting / formatting
    // ------------------------------------------------------------------

    /**
     * Same order the server produces: price (cheapest, then quickest), time (quickest,
     * then cheapest), rating (highest, then cheapest). A null price or rating sorts last
     * instead of throwing, because the DTO can carry nulls.
     */
    private Comparator<OfferDto> comparator() {
        return new Comparator<OfferDto>() {
            public int compare(OfferDto a, OfferDto b) {
                int primary;
                switch (sort) {
                    case RATING:
                        primary = Double.compare(rating(b), rating(a));
                        break;
                    case TIME:
                        primary = Integer.compare(a.getEstimatedHours(), b.getEstimatedHours());
                        break;
                    default:
                        primary = price(a).compareTo(price(b));
                        break;
                }
                if (primary != 0) return primary;
                return sort == Sort.TIME
                        ? price(a).compareTo(price(b))
                        : Integer.compare(a.getEstimatedHours(), b.getEstimatedHours());
            }
        };
    }

    private static java.math.BigDecimal price(OfferDto o) {
        return o.getPrice() == null ? new java.math.BigDecimal("999999999") : o.getPrice();
    }

    private static double rating(OfferDto o) {
        return o.getAverageRating();
    }

    private long cheapestPendingId() {
        OfferDto best = null;
        for (OfferDto o : offers) {
            if (!"Pending".equals(o.getStatus())) continue;
            if (best == null || price(o).compareTo(price(best)) < 0) best = o;
        }
        return best == null ? -1 : best.getId();
    }

    private static String formatPrice(OfferDto o) {
        return o.getPrice() == null ? "—" : o.getPrice().stripTrailingZeros().toPlainString();
    }

    private static String arrival(int hours) {
        if (hours <= 1) return "بعد ساعة";
        if (hours == 2) return "بعد ساعتين";
        if (hours <= 10) return "بعد " + hours + " ساعات";
        if (hours == 24) return "بعد يوم";
        return "بعد " + hours + " ساعة";
    }

    /** The three statuses the API returns for an offer, plus a readable fallback. */
    private static String[] statusPill(String status) {
        if ("Accepted".equals(status)) return new String[]{"مقبول"};
        if ("Rejected".equals(status)) return new String[]{"مرفوض"};
        if ("Withdrawn".equals(status)) return new String[]{"مسحوب"};
        if ("Pending".equals(status)) return new String[]{"متاح"};
        return new String[]{status == null ? "غير معروف" : status};
    }

    private static double cardX(int i) { return RIGHT_EDGE - CARD_W - (i % 3) * (CARD_W + GAP); }
    private static double cardY(int i) { return TOP + (i / 3) * (CARD_H + GAP); }

    // ------------------------------------------------------------------
    //  State the caller and the self-test can read
    // ------------------------------------------------------------------

    /** Offer ids in the order they are on screen. */
    public List<Long> visibleOfferIds() {
        List<Long> ids = new ArrayList<Long>();
        for (OfferDto o : shown) ids.add(o.getId());
        return ids;
    }

    /** The sort key the API expects for the current order: price, time or rating. */
    public String sortKey() {
        return sort.key;
    }

    /** Re-orders the cards as if the matching chip was clicked. */
    public void selectSort(String key) {
        for (Sort value : Sort.values()) {
            if (value.key.equals(key)) {
                sort = value;
                rebuild();
                return;
            }
        }
    }

    public boolean isEmptyState() {
        return mode == Mode.DATA && offers.isEmpty();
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

    // ------------------------------------------------------------------
    //  Components
    // ------------------------------------------------------------------

    /** نجمة التقييم مرسومة، مش حرف: ★ مش موجود في IBM Plex Sans Arabic. */
    private static final class Star extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float s = Math.min(getWidth(), getHeight());
            g2.setColor(GOLD);
            g2.fill(Ui.starPath(s / 2f, s / 2f, s / 2f));
            g2.dispose();
        }
    }

    /** زرار ترتيب (pill 28px): المختار بخلفية CHIP وحد NAVY، وغيره أبيض بحد LINE. */
    private JComponent chip(final String text, final Sort value, double x, double w) {
        final boolean selected = sort == value;
        JComponent c = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                float r = Theme.fx(14);
                Ui.roundRect(g2, selected ? Theme.CHIP : Theme.SURFACE, 0, 0, getWidth(), getHeight(), r);
                Ui.roundBorder(g2, selected ? Theme.NAVY : Theme.LINE, Math.max(1f, Theme.fx(1)),
                        0, 0, getWidth(), getHeight(), r);
                Font f = Theme.medium(12);
                Ui.text(g2, text, f, Theme.INK, getWidth() / 2f, Ui.baselineIn(0, getHeight(), f), Ui.CENTER, true);
                g2.dispose();
            }
        };
        c.setBounds(Theme.px(x), Theme.px(139), Theme.px(w), Theme.px(28));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                selectSort(value.key);
            }
        });
        return c;
    }

    // نفس helper بتاع DashboardScreen
    private JLabel label(String text, Font f, Color c, double x, double y, double w, double h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        int pad = 20;
        double lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2.0 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }
}
