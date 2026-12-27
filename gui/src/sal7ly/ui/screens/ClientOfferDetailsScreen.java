package sal7ly.ui.screens;

import sal7ly.api.OfferDto;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * "06 · /requests/:id/offers/:offerId — تفاصيل العرض"
 * (Figma: 22:1571 مع تفصيل السعر، و 52:8855 / 52:9194 بإجمالي بس)
 *
 * الكارت بيكبر حسب عدد بنود تفصيل السعر:
 *   ارتفاع تفصيل السعر = 46 + 32 * عدد البنود   |   ارتفاع الكارت = 290 + ارتفاع تفصيل السعر
 */
public class ClientOfferDetailsScreen extends JPanel {

    public interface Actions {
        /** العميل داس "اقبل العرض ده" (الخطوة الجاية: شاشة تأكيد الحجز). */
        void accept(OfferDto offer);

        /** رجوع لشاشة مقارنة العروض. */
        void backToCompare();

        /** رجوع لقائمة طلباتي (من الـ breadcrumb). */
        void backToRequests();

        /** فتح الملف العام للفني (بيظهر بس لو showProfile = true). */
        void openProfile(OfferDto offer);
    }

    /** بند في تفصيل السعر، زي "سعر الخدمة (المصنعية)" / "200 ج.م". */
    public static final class Row {
        final String label;
        final String amount;
        public Row(String label, String amount) { this.label = label; this.amount = amount; }
    }

    private static final Color GOLD  = new Color(0xE9A13B);   // the rating star
    private static final Color OK    = new Color(0x1F8A5B);   // state/success
    private static final Color OK_BG = new Color(0xECFDF3);   // state/success-surface

    // قياسات الـ Figma
    private static final double CARD_X = 336, CARD_Y = 135, CARD_W = 768;
    private static final double IN_X = 369, IN_W = 702;        // المحتوى جوه الكارت (padding 33)
    private static final double IN_RIGHT = IN_X + IN_W;        // 1071

    private final OfferDto offer;
    private final List<Row> rows;
    private final Actions actions;
    private final boolean showProfile;

    private final double breakdownH;
    private final double breakdownY = CARD_Y + 114;
    private final double cardH;

    public ClientOfferDetailsScreen(OfferDto offer, Actions actions) {
        this(offer, Collections.<Row>emptyList(), actions, false);
    }

    public ClientOfferDetailsScreen(OfferDto offer, List<Row> rows, Actions actions, boolean showProfile) {
        this.offer = offer;
        this.rows = new ArrayList<Row>(rows);
        this.actions = actions;
        this.showProfile = showProfile;
        this.breakdownH = 46 + 32 * this.rows.size();
        this.cardH = 290 + breakdownH;

        setLayout(null);
        setOpaque(false);
        build();
    }

    // ------------------------------------------------------------------

    private void build() {
        breadcrumb();

        // السعر (شمال) والاسم (يمين)
        add(label(formatPrice() + " ج.م", Theme.bold(26), Theme.NAVY, IN_X, 182.5, 300, 36, JLabel.LEFT));
        add(label(offer.getTechnicianName(), Theme.bold(26), Theme.INK, IN_RIGHT - 371, 168, 371, 36, JLabel.RIGHT));

        // تفصيل السعر
        double rowY = breakdownY + 13;
        for (Row r : rows) {
            add(label(r.label, Theme.regular(16), Theme.INK, IN_X, rowY, IN_W, 24, JLabel.RIGHT));
            add(label(r.amount, Theme.regular(16), Theme.INK, IN_X, rowY, 200, 24, JLabel.LEFT));
            rowY += 32;
        }
        double totalY = breakdownY + 13 + 32 * rows.size() + 8;
        add(label("الإجمالي", Theme.bold(16), Theme.NAVY, IN_X, totalY, IN_W, 24, JLabel.RIGHT));
        add(label(formatPrice() + " ج.م", Theme.bold(16), Theme.NAVY, IN_X, totalY, 200, 24, JLabel.LEFT));
// زرار القبول
        double btnY = breakdownY + breakdownH + 16;
        if ("Pending".equals(offer.getStatus())) {
            FlatButton accept = new FlatButton("اقبل العرض ده", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            accept.setBounds(Theme.px(IN_X), Theme.px(btnY), Theme.px(702.86), Theme.px(48));
            accept.addActionListener(e -> actions.accept(offer));
            add(accept);
        } else {
            add(label("العرض ده مش متاح للقبول.", Theme.regular(16), Theme.MUTED, IN_X, btnY + 12, IN_W, 24, JLabel.RIGHT));
        }

        // أزرار التنقل
        double flowY = btnY + 48 + 16 + 12;
        FlatButton back = new FlatButton("رجوع للمقارنة", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        back.setBounds(Theme.px(IN_RIGHT - 130 - (showProfile ? 154 + 12 : 0)), Theme.px(flowY), Theme.px(130), Theme.px(51));
        back.addActionListener(e -> actions.backToCompare());
        add(back);

        if (showProfile) {
            FlatButton profile = new FlatButton("الملف العام للفني", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
            profile.setBounds(Theme.px(IN_RIGHT - 154), Theme.px(flowY), Theme.px(154), Theme.px(51));
            profile.addActionListener(e -> actions.openProfile(offer));
            add(profile);
        }
    }

    private void breadcrumb() {
        add(label("الرئيسية", Theme.medium(12), Theme.MUTED, 1279, 101, 50, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1274, 101, 12, 18, JLabel.CENTER));

        JLabel requests = label("طلباتي", Theme.medium(12), Theme.MUTED, 1232, 101, 36, 18, JLabel.RIGHT);
        requests.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        requests.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { actions.backToRequests(); }
        });
        add(requests);

        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1221, 101, 12, 18, JLabel.CENTER));
        add(label("تفاصيل العرض", Theme.medium(12), Theme.INK, 1135, 101, 80, 18, JLabel.RIGHT));
    }

    // ------------------------------------------------------------------
    //  Paint: الكارت والفواصل والـ badge
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        float stroke = Math.max(1f, Theme.fx(1));

        // الكارت
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(CARD_X), Theme.px(CARD_Y), Theme.px(CARD_W), Theme.px(cardH), Theme.fx(Theme.R_CARD));
        Ui.roundBorder(g2, Theme.LINE, stroke, Theme.px(CARD_X), Theme.px(CARD_Y), Theme.px(CARD_W), Theme.px(cardH), Theme.fx(Theme.R_CARD));

        // الفاصل اللي فوق تفصيل السعر، والفاصل اللي فوق الإجمالي
        g2.setColor(Theme.LINE);
        g2.fillRect(Theme.px(IN_X), Theme.px(breakdownY), Theme.px(IN_W), Math.round(stroke));
        double secondDivider = breakdownY + 13 + 32 * rows.size();
        g2.fillRect(Theme.px(IN_X), Theme.px(secondDivider), Theme.px(IN_W), Math.round(stroke));

        paintBadge(g2, stroke);
        g2.dispose();
    }

    /**
     * badge: «موثّق · 4.9 ★» - من الفريم: 112x28 وحافته اليمين على 1071، جواه علامة
     * التوثيق والتقييم بس. وقت الوصول والملاحظة بيقروا في تفاصيل العرض نفسه.
     */
    private void paintBadge(Graphics2D g2, float stroke) {
        String verified = "موثّق";
        String rating = String.format(Locale.US, "%.1f", offer.getAverageRating());
        Font f = Theme.medium(12);
        int icon = Theme.px(14), pad = Theme.px(12), gap = Theme.px(6);
        int starSize = Theme.px(12);
        int bw = Theme.px(112);
        int bh = Theme.px(28);
        int bx = Theme.px(IN_RIGHT) - bw;
        int by = Theme.px(204);

        Ui.roundRect(g2, OK_BG, bx, by, bw, bh, Theme.fx(14));
        Ui.roundBorder(g2, OK, stroke, bx, by, bw, bh, Theme.fx(14));

        int ix = bx + bw - pad - icon;
        int iy = by + (bh - icon) / 2;
        g2.setColor(OK);
        g2.setStroke(new BasicStroke(Math.max(1f, Theme.fx(1.3)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Float(ix, iy, icon, icon));
        Path2D.Float check = new Path2D.Float();
        check.moveTo(ix + icon * 0.30f, iy + icon * 0.52f);
        check.lineTo(ix + icon * 0.45f, iy + icon * 0.67f);
        check.lineTo(ix + icon * 0.72f, iy + icon * 0.36f);
        g2.draw(check);

        // ★ مش موجود في IBM Plex Sans Arabic، فالنجمة بترسم مش بتتكتب.
        float baseline = Ui.baselineIn(by, bh, f);
        float rightEdge = ix - gap;
        Ui.text(g2, verified, f, Theme.INK, rightEdge, baseline, Ui.RIGHT, true);
        float verifiedW = Ui.width(verified, f, true);
        String sepRating = " · " + rating;
        Ui.text(g2, sepRating, f, Theme.INK, rightEdge - verifiedW, baseline, Ui.RIGHT, true);
        float restW = Ui.width(sepRating, f, true);
        float starCx = rightEdge - verifiedW - restW - Theme.px(4) - starSize / 2f;
        g2.setColor(GOLD);
        g2.fill(Ui.starPath(starCx, baseline - Theme.px(4.5f), starSize / 2f));
    }

    // ------------------------------------------------------------------

    private String formatPrice() {
        return offer.getPrice() == null ? "—" : offer.getPrice().stripTrailingZeros().toPlainString();
    }

    private static String arrival(int hours) {
        if (hours <= 1) return "بعد ساعة";
        if (hours == 2) return "بعد ساعتين";
        if (hours <= 10) return "بعد " + hours + " ساعات";
        if (hours == 24) return "بعد يوم";
        return "بعد " + hours + " ساعة";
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