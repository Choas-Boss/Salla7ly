package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * "P01 · تفاصيل الطلب" — the technician request-details screen.
 *
 * The screen the dashboard's «التفاصيل» button opens: who the customer is, the
 * device, the problem in their own words, the photos, whether it is an
 * emergency, the address and preferred time, the expected price range, and the
 * technician's two moves (send a quote, or decline).
 *
 * Mock data, real controls: sending the quote routes to the existing
 * QuoteScreen, declining goes back to the dashboard.
 */
public class RequestDetailsScreen extends JPanel {

    public interface Actions {
        void sendOffer(boolean emergency, String requestTitle);

        /**
         * Asks the technician to confirm the decline and answers true only when
         * they do. Declining is not undoable on this screen, so the question is
         * asked before anything happens.
         */
        boolean confirmDecline(String requestTitle);

        void decline(String requestTitle);
    }

    /* ---- the sample request the design shows ---- */
    public static final String TITLE = "تسريب مياه شديد من محبس الغسالة";
    static final String CUSTOMER = "منى إبراهيم";
    static final String DEVICE = "غسالة أوتوماتيك LG";
    static final String PLACE = "مدينة السادات · 1.8 كم";
    static final String POSTED = "قبل 12 دقيقة";
    static final String PRICE_RANGE = "150 – 250 ج.م";
    static final String DESCRIPTION = "«المحبس اللي تحت الحوض اتكسر والمياه بتنقط بسرعة على الأرض. "
            + "جربت أقفل المحبس الرئيسي وبعدها لسه في تنقيط. محتاجة حد ييجي النهاردة لو ينفع.»";
    static final String ADDRESS = "شارع الجيش، مدينة السادات";
    static final String ADDRESS_2 = "أمام مسجد النور، الدور الثالث";
    static final String PREFERRED = "النهاردة · 5:00 – 7:00 م";
    static final String PREFERRED_2 = "يفضّل قبل ما يغمّق";
    static final int PHOTOS = 3;

    private final boolean emergency;
    private final String requestTitle;
    private final Actions actions;

    public RequestDetailsScreen(boolean emergency, String requestTitle, Actions actions) {
        this.emergency = emergency;
        this.requestTitle = requestTitle;
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        // ---- breadcrumb ----
        add(label("لوحة الفني", Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(label("الطلبات الواردة", Theme.medium(12), Theme.MUTED, 1188, 101, 68, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1169, 101, 12, 18, JLabel.CENTER));
        add(label("تفاصيل الطلب", Theme.medium(12), Theme.INK, 1105, 101, 66, 18, JLabel.RIGHT));

        // ---- heading ----
        add(label("تفاصيل الطلب", Theme.bold(36), Theme.INK, 112, 132, 1216, 49, JLabel.RIGHT));
        add(label("راجع طلب العميل وقرر: تبعت عرضك ولا ترفضه.",
                Theme.regular(16), Theme.MUTED, 112, 188, 1216, 24, JLabel.RIGHT));

        // ---- hero: the request at a glance ----
        Pill statePill = emergency
                ? new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 12f, 13f, true)
                : new Pill("طلب صيانة", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        statePill.setBounds(Theme.px(1230), Theme.px(250), Theme.px(74), Theme.px(26));
        add(statePill);

        Pill category = new Pill("سباكة", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        category.setBounds(Theme.px(1144), Theme.px(250), Theme.px(78), Theme.px(26));
        add(category);

        add(label(requestTitle, Theme.bold(24), Theme.INK, 604, 282, 700, 34, JLabel.RIGHT));

        add(label("نطاق السعر المتوقع", Theme.regular(12), Theme.MUTED, 136, 254, 230, 18, JLabel.LEFT));
        add(label(PRICE_RANGE, Theme.bold(26), Theme.NAVY, 136, 276, 230, 34, JLabel.LEFT));
        add(label("العميل حدد النطاق ده", Theme.regular(12), Theme.MUTED, 136, 312, 230, 18, JLabel.LEFT));

        // four facts, right to left
        fact(0, "العميل", CUSTOMER);
        fact(1, "الجهاز", DEVICE);
        fact(2, "الموقع", PLACE);
        fact(3, "وقت النشر", POSTED);

        // ---- the problem, in the customer's words ----
        add(label("وصف المشكلة", Theme.bold(20), Theme.INK, 604, 462, 700, 27, JLabel.RIGHT));
        add(chip("بكلام العميل", 536, 464, 110));

        JTextArea description = new JTextArea(DESCRIPTION);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setBorder(null);
        description.setFont(Theme.regular(17.5f));
        description.setForeground(Theme.INK);
        description.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        description.setBounds(Theme.px(554), Theme.px(516), Theme.px(732), Theme.px(96));
        add(description);

        // ---- photos ----
        add(label("صور العطل", Theme.bold(20), Theme.INK, 604, 686, 700, 27, JLabel.RIGHT));
        add(chip(PHOTOS + " صور", 536, 688, 74));
        for (int i = 0; i < PHOTOS; i++) {
            PhotoTile tile = new PhotoTile(i + 1);
            tile.setBounds(Theme.px(1056 - i * 260), Theme.px(728), Theme.px(248), Theme.px(132));
            add(tile);
        }
        add(label("اضغط على أي صورة تشوفها بالحجم الكامل.",
                Theme.regular(12), Theme.MUTED, 536, 880, 768, 18, JLabel.RIGHT));

        // ---- address and preferred time ----
        add(label("العنوان", Theme.regular(12), Theme.MUTED, 136, 462, 316, 18, JLabel.RIGHT));
        add(label(ADDRESS, Theme.bold(16), Theme.INK, 136, 482, 316, 24, JLabel.RIGHT));
        add(label(ADDRESS_2, Theme.regular(14), Theme.MUTED, 136, 510, 316, 22, JLabel.RIGHT));
        add(label("الوقت المفضل", Theme.regular(12), Theme.MUTED, 136, 560, 316, 18, JLabel.RIGHT));
        add(label(PREFERRED, Theme.bold(16), Theme.INK, 136, 580, 316, 24, JLabel.RIGHT));
        add(label(PREFERRED_2, Theme.regular(14), Theme.MUTED, 136, 608, 316, 22, JLabel.RIGHT));

        // ---- the technician's moves ----
        add(label("إجراءاتك", Theme.bold(20), Theme.INK, 136, 666, 336, 27, JLabel.RIGHT));
        JTextArea note = new JTextArea("ابعت عرضك بالسعر ووقت الوصول، والعميل هو اللي بيختار الفني المناسب.");
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setEditable(false);
        note.setOpaque(false);
        note.setBorder(null);
        note.setFont(Theme.regular(13));
        note.setForeground(Theme.MUTED);
        note.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        note.setBounds(Theme.px(136), Theme.px(700), Theme.px(336), Theme.px(46));
        add(note);

        FlatButton send = new FlatButton("ابعت عرضك", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
        send.setBounds(Theme.px(136), Theme.px(756), Theme.px(336), Theme.px(52));
        send.addActionListener(e -> actions.sendOffer(emergency, requestTitle));
        add(send);

        FlatButton decline = new FlatButton("رفض الطلب", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        decline.setBounds(Theme.px(136), Theme.px(818), Theme.px(336), Theme.px(52));
        decline.addActionListener(e -> {
            if (actions.confirmDecline(requestTitle)) {
                actions.decline(requestTitle);
            }
        });
        add(decline);

        add(label("الرفض مش بيأثر على تقييمك.",
                Theme.regular(12), Theme.MUTED, 136, 878, 336, 18, JLabel.CENTER));
    }

    private void fact(int column, String key, String value) {
        int right = 1304 - column * 292;
        add(label(key, Theme.regular(12), Theme.MUTED, right - 292, 352, 292, 18, JLabel.RIGHT));
        add(label(value, Theme.bold(16), Theme.INK, right - 292, 370, 292, 24, JLabel.RIGHT));
    }

    private RoundPanel chip(String text, int x, int y, int w) {
        RoundPanel box = new RoundPanel(Theme.PAGE, Theme.LINE, Theme.R_CHIP);
        box.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(24));
        JLabel l = new JLabel(text, JLabel.CENTER);
        l.setFont(Theme.regular(12));
        l.setForeground(Theme.MUTED);
        l.setBounds(0, 0, box.getWidth(), box.getHeight());
        box.add(l);
        return box;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // hero card
        Ui.roundRect(g2, emergency ? Theme.EMERGENCY_BG : Theme.SURFACE,
                Theme.px(112), Theme.px(228), Theme.px(1216), Theme.px(196), Theme.fx(16));
        Ui.roundBorder(g2, emergency ? Theme.EMERGENCY : Theme.LINE, Math.max(1f, Theme.fx(1)),
                Theme.px(112), Theme.px(228), Theme.px(1216), Theme.px(196), Theme.fx(16));
        // rule between the title block and the facts
        g2.setColor(emergency ? new Color(0xF0C8C4) : Theme.LINE);
        g2.fillRect(Theme.px(136), Theme.px(340), Theme.px(1168), Math.max(1, Theme.px(1)));

        // description card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(512), Theme.px(440), Theme.px(816), Theme.px(208), Theme.fx(16));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(512), Theme.px(440),
                Theme.px(816), Theme.px(208), Theme.fx(16));
        Ui.roundRect(g2, Theme.PAGE, Theme.px(536), Theme.px(502), Theme.px(768), Theme.px(122), Theme.fx(12));

        // photos card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(512), Theme.px(664), Theme.px(816), Theme.px(244), Theme.fx(16));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(512), Theme.px(664),
                Theme.px(816), Theme.px(244), Theme.fx(16));

        // address card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(440), Theme.px(384), Theme.px(188), Theme.fx(16));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(112), Theme.px(440),
                Theme.px(384), Theme.px(188), Theme.fx(16));
        g2.setColor(Theme.LINE);
        g2.fillRect(Theme.px(136), Theme.px(544), Theme.px(336), Math.max(1, Theme.px(1)));
        pin(g2, Theme.fx(458), Theme.fx(462), Theme.fx(14), Theme.MUTED);
        clock(g2, Theme.fx(458), Theme.fx(560), Theme.fx(14), Theme.MUTED);

        // actions card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(644), Theme.px(384), Theme.px(264), Theme.fx(16));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(112), Theme.px(644),
                Theme.px(384), Theme.px(264), Theme.fx(16));

        g2.dispose();
    }

    private static void pin(Graphics2D g, float x, float y, float s, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Float p = new Path2D.Float();
        p.moveTo(x + s / 2f, y + s);
        p.curveTo(x + s * 0.1f, y + s * 0.62f, x, y + s * 0.46f, x, y + s * 0.34f);
        p.curveTo(x, y + s * 0.12f, x + s * 0.22f, y, x + s / 2f, y);
        p.curveTo(x + s * 0.78f, y, x + s, y + s * 0.12f, x + s, y + s * 0.34f);
        p.curveTo(x + s, y + s * 0.46f, x + s * 0.9f, y + s * 0.62f, x + s / 2f, y + s);
        g.draw(p);
        g.fill(new Ellipse2D.Float(x + s * 0.34f, y + s * 0.22f, s * 0.32f, s * 0.32f));
    }

    private static void clock(Graphics2D g, float x, float y, float s, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Float(x, y, s, s));
        g.draw(new java.awt.geom.Line2D.Float(x + s / 2f, y + s * 0.26f, x + s / 2f, y + s / 2f));
        g.draw(new java.awt.geom.Line2D.Float(x + s / 2f, y + s / 2f, x + s * 0.76f, y + s * 0.64f));
    }

    private JLabel label(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        // slack so a hair of metric drift at a scaled window never clips the text;
        // the alignment anchor keeps the words where the design puts them
        int pad = 20;
        int lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }

    /** One attached photo: a soft tile with the image mark, the order badge and a caption. */
    private static class PhotoTile extends JPanel {
        private final int index;

        PhotoTile(int index) {
            this.index = index;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xEEF2F8));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Math.round(Theme.fx(12) * 2), Math.round(Theme.fx(12) * 2));
            g2.setColor(Theme.LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    Math.round(Theme.fx(12) * 2), Math.round(Theme.fx(12) * 2));

            float s = Theme.fx(24);
            float cx = getWidth() / 2f - s / 2f;
            float cy = getHeight() / 2f - s * 0.9f;
            g2.setColor(new Color(0x93A1B5));
            g2.setStroke(new BasicStroke(Math.max(1f, Theme.fx(1.6f))));
            g2.drawRoundRect(Math.round(cx), Math.round(cy), Math.round(s), Math.round(s * 0.78f),
                    Math.round(Theme.fx(3)), Math.round(Theme.fx(3)));
            g2.draw(new java.awt.geom.Line2D.Float(cx + s * 0.1f, cy + s * 0.62f, cx + s * 0.4f, cy + s * 0.34f));
            g2.draw(new java.awt.geom.Line2D.Float(cx + s * 0.4f, cy + s * 0.34f, cx + s * 0.9f, cy + s * 0.7f));
            g2.fill(new Ellipse2D.Float(cx + s * 0.62f, cy + s * 0.12f, s * 0.16f, s * 0.16f));

            Font cap = Theme.regular(12);
            g2.setFont(cap);
            g2.setColor(new Color(0x7A8798));
            String text = "صورة " + index;
            float tw = Ui.width(text, cap, true);
            g2.setColor(new Color(0x7A8798));
            Ui.text(g2, text, cap, new Color(0x7A8798), getWidth() / 2f, cy + s + Theme.fx(20), Ui.CENTER, true);

            // order badge, top right of the tile
            float bw = Theme.fx(22), bh = Theme.fx(20);
            float bx = getWidth() - bw - Theme.fx(8), by = Theme.fx(8);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh),
                    Math.round(Theme.fx(8)), Math.round(Theme.fx(8)));
            g2.setColor(Theme.LINE);
            g2.drawRoundRect(Math.round(bx), Math.round(by), Math.round(bw) - 1, Math.round(bh) - 1,
                    Math.round(Theme.fx(8)), Math.round(Theme.fx(8)));
            Font nf = Theme.regular(11);
            Ui.text(g2, String.valueOf(index), nf, Theme.MUTED, bx + bw / 2f, by + bh / 2f + Theme.fx(4), Ui.CENTER, false);
            g2.dispose();
        }
    }
}