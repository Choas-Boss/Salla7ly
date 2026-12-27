package sal7ly.ui.screens;

import sal7ly.api.RequestDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

/**
 * "03 Client home: طلباتي". The current request(s) and the previous ones as cards,
 * the empty state, and the loading / error states from "16 Shared states".
 * The screen only draws; loading the list from the server is the caller's job.
 */
public class RequestsScreen extends JPanel {

    public interface Actions {
        void newRequest();
        void openOffers(RequestDto request);
        void trackRequest(RequestDto request);
        void reviewRequest(RequestDto request);
        default void cancelRequest(RequestDto request) { }
        void retry();
    }

    private static final int CARD_H = 97;
    private static final Color DONE_BG = new Color(0xECFDF3);
    private static final Color DONE_FG = new Color(0x1F8A5B);

    private final Actions actions;

    /** The list of requests, or the empty state when the list is empty. */
    public RequestsScreen(List<RequestDto> requests, Actions actions) {
        this.actions = actions;
        init();
        if (requests.isEmpty()) {
            stateCard(true, "مفيش طلبات لسه", "ابدأ بإنشاء طلب صيانة جديد لمتابعة حالته من هنا.",
                    "انشر أول طلب", new Runnable() { public void run() { RequestsScreen.this.actions.newRequest(); } });
        } else {
            list(requests);
        }
    }

    private RequestsScreen(String title, String message, String button, Runnable action) {
        this.actions = null;
        init();
        stateCard(false, title, message, button, action);
    }

    public static RequestsScreen loading() {
        return new RequestsScreen("جاري تحميل طلباتك...", "ثواني وهتظهر طلباتك.", null, null);
    }

    public static RequestsScreen error(String message, final Actions actions) {
        return new RequestsScreen("حصل خطأ", message, "حاول تاني", new Runnable() { public void run() { actions.retry(); } });
    }

    private void init() {
        setLayout(null);
        setOpaque(false);
        add(lab(this, "الرئيسية", Theme.medium(12), Theme.MUTED, 1272, 101, 56, 18, JLabel.RIGHT));
        add(lab(this, "‹", Theme.regular(14), new Color(0xB6BECC), 1253, 101, 12, 18, JLabel.CENTER));
        add(lab(this, "طلباتي", Theme.medium(12), Theme.INK, 1198, 101, 50, 18, JLabel.RIGHT));
    }

    /* ---------------- the list ---------------- */

    private void list(List<RequestDto> requests) {
        List<RequestDto> current = new ArrayList<RequestDto>();
        List<RequestDto> previous = new ArrayList<RequestDto>();
        for (RequestDto r : requests) {
            if ("Completed".equals(r.status) || "Cancelled".equals(r.status)) previous.add(r); else current.add(r);
        }

        add(lab(this, "طلباتي", Theme.bold(36), Theme.INK, 112, 135, 1216, 49, JLabel.RIGHT));
        FlatButton create = new FlatButton("طلب صيانة جديد +", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        create.setBounds(Theme.px(112), Theme.px(140), Theme.px(170), Theme.px(46));
        create.addActionListener(e -> actions.newRequest());
        add(create);

        int y = 211;
        if (!current.isEmpty()) y = section("الطلب الحالي", current, y);
        if (!previous.isEmpty()) section("الطلبات السابقة", previous, y);
    }

    /** Heading plus its cards; returns the y where the next section starts. */
    private int section(String heading, List<RequestDto> items, int y) {
        add(lab(this, heading, Theme.bold(20), Theme.INK, 112, y, 1216, 27, JLabel.RIGHT));
        int cy = y + 49;
        for (RequestDto r : items) {
            add(card(r, cy));
            cy += CARD_H + 14;
        }
        return cy - 14 + 26;
    }

    private RoundPanel card(RequestDto r, int y) {
        boolean done = "Completed".equals(r.status) || "Cancelled".equals(r.status);
        boolean urgent = r.emergency && !done;
        RoundPanel p = urgent ? new RoundPanel(Theme.EMERGENCY_BG, Theme.EMERGENCY, Theme.R_CARD)
                : new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        p.setBounds(Theme.px(112), Theme.px(y), Theme.px(1216), Theme.px(CARD_H));

        p.add(lab(p, r.title, Theme.bold(18), Theme.INK, 20, 18, 1176, 26, JLabel.RIGHT));
        p.add(lab(p, meta(r), Theme.regular(13), Theme.MUTED, 20, 52, 1176, 22, JLabel.RIGHT));

        int lx = 18;
        final RequestDto req = r;

        // الفريم 22:635: زرار «عرض العروض» في صف الكارت، 119x44 على x=25 وy=29،
        // وهو المدخل لشاشة مقارنة العروض.
        if ("Open".equals(r.status)) {
            FlatButton offers = new FlatButton("عرض العروض", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
            offers.setBounds(Theme.px(25), Theme.px(29), Theme.px(119), Theme.px(44));
            offers.addActionListener(e -> actions.openOffers(req));
            p.add(offers);
            lx = 25 + 119 + 12;
        }

        String actionText = null;
        Runnable action = null;
        if ("Open".equals(r.status) || "Assigned".equals(r.status) || "InProgress".equals(r.status)) {
            actionText = "تفاصيل الطلب";
            action = new Runnable() { public void run() { actions.trackRequest(req); } };
        } else if ("Completed".equals(r.status)) {
            actionText = "قيّم الفني";
            action = new Runnable() { public void run() { actions.reviewRequest(req); } };
        }
        if (actionText != null) {
            FlatButton b = new FlatButton(actionText, FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
            b.setBounds(Theme.px(lx), Theme.px(27), Theme.px(124), Theme.px(42));
            final Runnable a = action;
            b.addActionListener(e -> a.run());
            p.add(b);
            lx += 124 + 12;
        }

        if ("Open".equals(r.status)) {
            FlatButton cancel = new FlatButton("إلغاء الطلب", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
            cancel.setForeground(Theme.EMERGENCY);
            cancel.setBounds(Theme.px(lx), Theme.px(27), Theme.px(104), Theme.px(42));
            cancel.addActionListener(e -> actions.cancelRequest(req));
            p.add(cancel);
            lx += 104 + 12;
        }

        String[] st = statusOf(r);
        int pw = Integer.parseInt(st[1]);
        Pill pill = "Completed".equals(r.status)
                ? new Pill(st[0], DONE_BG, DONE_FG, 13f, 12f, false)
                : new Pill(st[0], Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        pill.setHorizontalAlignment(JLabel.CENTER);
        pill.setBounds(Theme.px(lx), Theme.px(35), Theme.px(pw), Theme.px(26));
        p.add(pill);
        lx += pw + 8;

        if (urgent) {
            Pill red = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            red.setBounds(Theme.px(lx), Theme.px(35), Theme.px(74), Theme.px(26));
            p.add(red);
        }
        return p;
    }

    /** {chip text, chip width in design px} */
    static String[] statusOf(RequestDto r) {
        if ("Open".equals(r.status)) return new String[]{"بانتظار فني", "120"};
        if ("Assigned".equals(r.status)) return new String[]{"تم اختيار فني", "120"};
        if ("InProgress".equals(r.status)) return new String[]{"الشغل شغال", "110"};
        if ("Cancelled".equals(r.status)) return new String[]{"ملغي", "70"};
        return new String[]{"خلص", "70"};
    }

    static String meta(RequestDto r) {
        String base = r.category + " · " + r.city;
        return base;
    }

    static String offersWord(int n) {
        if (n == 1) return "وصل عرض واحد";
        if (n == 2) return "وصل عرضين";
        if (n <= 10) return "وصلت " + n + " عروض";
        return "وصل " + n + " عرض";
    }

    /* ---------------- empty / loading / error card ---------------- */

    private void stateCard(boolean icon, String title, String message, String button, final Runnable action) {
        int h = button != null ? 290 : 220;
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setBounds(Theme.px(388), Theme.px(137), Theme.px(664), Theme.px(h));

        int y = 40;
        if (icon) {
            WrenchIcon w = new WrenchIcon();
            w.setBounds(Theme.px(302), Theme.px(y), Theme.px(60), Theme.px(60));
            card.add(w);
            y += 78;
        } else {
            y += 20;
        }
        card.add(lab(card, title, Theme.bold(22), Theme.INK, 0, y, 664, 30, JLabel.CENTER));
        card.add(lab(card, message, Theme.regular(14), Theme.MUTED, 0, y + 40, 664, 22, JLabel.CENTER));
        if (button != null) {
            FlatButton b = new FlatButton(button, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            b.setBounds(Theme.px(262), Theme.px(y + 84), Theme.px(140), Theme.px(46));
            b.addActionListener(e -> action.run());
            card.add(b);
        }
        add(card);
    }

    /* ---------------- helpers ---------------- */

    private static JLabel lab(JPanel parent, String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        return l;
    }

    /** Round chip with a small wrench, the empty state icon from the design. */
    private static class WrenchIcon extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int s = Math.min(getWidth(), getHeight());
            g2.setColor(Theme.CHIP);
            g2.fill(new Ellipse2D.Float(0, 0, s, s));
            g2.setColor(Theme.NAVY);
            g2.setStroke(new BasicStroke(Math.max(2f, s * 0.07f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(s * 0.36f, s * 0.64f, s * 0.60f, s * 0.40f));
            g2.draw(new Ellipse2D.Float(s * 0.54f, s * 0.26f, s * 0.20f, s * 0.20f));
            g2.dispose();
        }
    }
}