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
 */
public class OfferCompareScreen extends JPanel {

    public interface Actions {
        /** العميل داس "عرض التفاصيل" على عرض. */
        void openOffer(OfferDto offer);

        /** رجوع لقائمة طلباتي. */
        void back();
    }

    // ألوان الحالة من Figma (state/success و state/success-surface)
    private static final Color OK    = new Color(0x1F8A5B);
    private static final Color OK_BG = new Color(0xECFDF3);

    // قياسات الكارت من Figma
    private static final double CARD_W = 394.667;
    private static final double CARD_H = 261;
    private static final double GAP    = 16;
    private static final double RIGHT_EDGE = 1328;   // 80 + 32 + 1216
    private static final double TOP    = 187;        // أول صف كروت

    private enum Sort { PRICE, RATING, TIME }

    private final List<OfferDto> offers;
    private final Actions actions;

    private Sort sort = Sort.PRICE;
    private List<OfferDto> shown = new ArrayList<OfferDto>();
    private long cheapestId = -1;

    public OfferCompareScreen(List<OfferDto> offers, Actions actions) {
        this.offers = new ArrayList<OfferDto>(offers);
        this.actions = actions;
        setLayout(null);
        setOpaque(false);
        rebuild();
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
        add(label("مقارنة العروض (" + offers.size() + ")", Theme.bold(26), Theme.INK, 1000, 135, 328, 36, JLabel.RIGHT));

        // أزرار الترتيب: من الشمال أقرب وصول / أعلى تقييم / الأقل سعراً
        add(chip("أقرب وصول", Sort.TIME, 112, 82));
        add(chip("أعلى تقييم", Sort.RATING, 198, 75));
        add(chip("الأقل سعراً", Sort.PRICE, 277, 74));

        if (offers.isEmpty()) {
            add(label("مفيش عروض لسه على الطلب ده.", Theme.bold(20), Theme.INK, 112, 270, 1216, 27, JLabel.CENTER));
            add(label("أول ما فني يبعت عرضه هتلاقيه هنا.", Theme.regular(16), Theme.MUTED, 112, 306, 1216, 24, JLabel.CENTER));
        }

        for (int i = 0; i < shown.size(); i++) {
            addCard(shown.get(i), i);
        }

        revalidate();
        repaint();
    }

    private void breadcrumb() {
        add(label("الرئيسية", Theme.medium(12), Theme.MUTED, 1279, 101, 50, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1262, 101, 12, 18, JLabel.CENTER));

        JLabel requests = label("طلباتي", Theme.medium(12), Theme.MUTED, 1222, 101, 36, 18, JLabel.RIGHT);
        requests.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        requests.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { actions.back(); }
        });
        add(requests);

        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1203, 101, 12, 18, JLabel.CENTER));
        add(label("مقارنة العروض", Theme.medium(12), Theme.INK, 1115, 101, 80, 18, JLabel.RIGHT));
    }

    private void addCard(final OfferDto o, int index) {
        double cx = cardX(index);
        double cy = cardY(index);
        double left = cx + 25;
        double w = CARD_W - 50;                       // عرض المحتوى

        boolean cheapest = o.getId() == cheapestId;
        double y = cy + 25 + (cheapest ? 40 : 0);     // الـ badge بياخد 28 + 12 مسافة

        add(label(o.getTechnicianName(), Theme.bold(20), Theme.INK, left, y, w, 27, JLabel.RIGHT));

        String meta = String.format(Locale.US, "التقييم %.1f · %s", o.getAverageRating(), arrival(o.getEstimatedHours()));
        add(label(meta, Theme.regular(16), Theme.MUTED, left, y + 38, w, 24, JLabel.RIGHT));

        add(label(formatPrice(o) + " ج.م", Theme.bold(26), Theme.NAVY, left, y + 73, w, 36, JLabel.RIGHT));

        double btnY = y + 123;
        if ("Pending".equals(o.getStatus())) {
            FlatButton details = new FlatButton("عرض التفاصيل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
            details.setBounds(Theme.px(left), Theme.px(btnY), Theme.px(w), Theme.px(48));
            details.addActionListener(e -> actions.openOffer(o));
            add(details);
        } else {
            boolean accepted = "Accepted".equals(o.getStatus());
            Pill status = accepted
                    ? new Pill("مقبول", OK_BG, OK, Theme.R_CHIP, 12f, false)
                    : new Pill("مقفول", Theme.CHIP, Theme.MUTED, Theme.R_CHIP, 12f, false);
            status.setBounds(Theme.px(left + w - 74), Theme.px(btnY + 11), Theme.px(74), Theme.px(26));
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

        if (offers.isEmpty()) {
            Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(TOP), Theme.px(1216), Theme.px(200), Theme.fx(Theme.R_CARD));
            Ui.roundBorder(g2, Theme.LINE, stroke, Theme.px(112), Theme.px(TOP), Theme.px(1216), Theme.px(200), Theme.fx(Theme.R_CARD));
        }

        for (int i = 0; i < shown.size(); i++) {
            OfferDto o = shown.get(i);
            int x = Theme.px(cardX(i));
            int y = Theme.px(cardY(i));
            int w = Theme.px(CARD_W);
            int h = Theme.px(CARD_H);

            Ui.roundRect(g2, Theme.SURFACE, x, y, w, h, Theme.fx(Theme.R_CARD));
            Ui.roundBorder(g2, Theme.LINE, stroke, x, y, w, h, Theme.fx(Theme.R_CARD));

            if (o.getId() == cheapestId) {
                int bx = Theme.px(cardX(i) + 25);
                int by = Theme.px(cardY(i) + 25);
                int bw = Theme.px(CARD_W - 50);
                int bh = Theme.px(28);
                Ui.roundRect(g2, OK_BG, bx, by, bw, bh, Theme.fx(14));
                Ui.roundBorder(g2, OK, stroke, bx, by, bw, bh, Theme.fx(14));
                Font f = Theme.medium(12);
                Ui.text(g2, "الأقل سعراً", f, Theme.INK, bx + bw - Theme.px(14),
                        Ui.baselineIn(by, bh, f), Ui.RIGHT, true);
            }
        }
        g2.dispose();
    }

    // ------------------------------------------------------------------
    //  Sorting / formatting
    // ------------------------------------------------------------------

    private Comparator<OfferDto> comparator() {
        switch (sort) {
            case RATING:
                return new Comparator<OfferDto>() {
                    public int compare(OfferDto a, OfferDto b) {
                        return Double.compare(b.getAverageRating(), a.getAverageRating());
                    }
                };
            case TIME:
                return new Comparator<OfferDto>() {
                    public int compare(OfferDto a, OfferDto b) {
                        return Integer.compare(a.getEstimatedHours(), b.getEstimatedHours());
                    }
                };
            default:
                return new Comparator<OfferDto>() {
                    public int compare(OfferDto a, OfferDto b) {
                        return a.getPrice().compareTo(b.getPrice());
                    }
                };
        }
    }

    private long cheapestPendingId() {
        OfferDto best = null;
        for (OfferDto o : offers) {
            if (!"Pending".equals(o.getStatus())) continue;
            if (best == null || o.getPrice().compareTo(best.getPrice()) < 0) best = o;
        }
        return best == null ? -1 : best.getId();
    }

    private static String formatPrice(OfferDto o) {
        return o.getPrice().stripTrailingZeros().toPlainString();
    }

    private static String arrival(int hours) {
        if (hours <= 1) return "بعد ساعة";
        if (hours == 2) return "بعد ساعتين";
        if (hours <= 10) return "بعد " + hours + " ساعات";
        if (hours == 24) return "بعد يوم";
        return "بعد " + hours + " ساعة";
    }

    private static double cardX(int i) { return RIGHT_EDGE - CARD_W - (i % 3) * (CARD_W + GAP); }
    private static double cardY(int i) { return TOP + (i / 3) * (CARD_H + GAP); }

    // ------------------------------------------------------------------
    //  Components
    // ------------------------------------------------------------------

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
                sort = value;
                rebuild();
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