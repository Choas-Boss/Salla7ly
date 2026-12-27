package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * "09 Emergency": the four emergency screens, all measured from the Figma frames.
 *   banner()  - the red "your emergency is active" card on the home page
 *   safety()  - "if your life is in danger, call the emergency numbers first"
 *   form()    - the emergency request form
 *   waiting() - "posted, waiting for the nearest technician"
 * The screen only draws; sending the request is the caller's job.
 */
public class EmergencyScreen extends JPanel {

    public interface Actions {
        void followEmergency();                                  // banner button
        void acknowledge();                                      // safety "فهمت، كمل"
        void submit(EmergencyScreen from, String description);   // form
        void back();                                             // form "رجوع", waiting "رجوع لطلباتي"
    }

    public static final String DEFAULT_DESCRIPTION = "المحبس اتكسر والمياه بتغرق المطبخ دلوقتي ومحتاج فني فوراً.";
    private static final Color GREEN = new Color(0x1F8A5B);
    private static final Color GREEN_BG = new Color(0xECFDF3);

    private final Actions actions;
    private JTextArea description;
    private JLabel error;
    private FlatButton send;

    private EmergencyScreen(Actions actions) {
        this.actions = actions;
        setLayout(null);
        setOpaque(false);
    }

    /* ---------------- 1) the red banner on the home page ---------------- */

    public static EmergencyScreen banner(String title, Actions actions) {
        EmergencyScreen s = new EmergencyScreen(actions);
        RoundPanel card = box(s, 112, 101, 1216, 111, Theme.SURFACE, Theme.EMERGENCY, 12);

        WarnCircle icon = new WarnCircle();
        icon.setBounds(Theme.px(1146), Theme.px(33), Theme.px(44), Theme.px(44));
        card.add(icon);

        Pill chip = new Pill("طوارئ · مستنى رد فني", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
        chip.setBounds(Theme.px(970), Theme.px(26), Theme.px(164), Theme.px(26));
        card.add(chip);

        lab(card, title, Theme.bold(20), Theme.INK, 400, 58, 734, 27, JLabel.RIGHT);

        FlatButton follow = btn(card, "متابعة الطوارئ", FlatButton.Variant.DANGER, 15, 26, 33, 134, 44);
        follow.addActionListener(e -> actions.followEmergency());
        return s;
    }

    /* ---------------- 2) safety notice ---------------- */

    public static EmergencyScreen safety(Actions actions) {
        EmergencyScreen s = new EmergencyScreen(actions);
        RoundPanel card = box(s, 432, 101, 576, 264, Theme.SURFACE, Theme.EMERGENCY, 16);
        lab(card, "لو فيه خطر على حياتك، اتصل بالطوارئ الأول", Theme.bold(23), Theme.EMERGENCY, 34, 34, 508, 36, JLabel.RIGHT);

        RoundPanel numbers = box(card, 34, 86, 508, 80, Theme.EMERGENCY_BG, null, 8);
        String[][] n = {{"122 — النجدة", "12", "12"}, {"123 — الإسعاف", "258", "12"},
                        {"180 — الحماية المدنية", "12", "44"}, {"129 — طوارئ الغاز", "258", "44"}};
        for (String[] r : n) {
            lab(numbers, r[0], Theme.regular(16), Theme.INK, Integer.parseInt(r[1]), Integer.parseInt(r[2]), 238, 24, JLabel.LEFT);
        }

        FlatButton ok = btn(card, "فهمت، كمل", FlatButton.Variant.DANGER, 16, 34, 182, 508, 48);
        ok.addActionListener(e -> actions.acknowledge());
        return s;
    }

    /* ---------------- 3) the request form ---------------- */

    public static EmergencyScreen form(Actions actions) {
        final EmergencyScreen s = new EmergencyScreen(actions);
        s.breadcrumb(new String[]{"الرئيسية", "طوارئ"});

        RoundPanel head = box(s, 300, 135, 840, 104, Theme.SURFACE, Theme.LINE, 12);
        lab(head, "طلب طوارئ", Theme.bold(26), Theme.INK, 25, 25, 790, 36, JLabel.RIGHT);
        Pill chip = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
        chip.setBounds(Theme.px(25), Theme.px(30), Theme.px(74), Theme.px(26));
        head.add(chip);
        box(head, 25, 73, 790, 6, Theme.EMERGENCY, null, 3);     // fill first: it must sit above the track
        box(head, 25, 73, 790, 6, Theme.PAGE, null, 3);

        RoundPanel note = box(s, 300, 263, 840, 107, Theme.EMERGENCY_BG, Theme.EMERGENCY, 12);
        lab(note, "أقرب فني متاح دلوقتي", Theme.bold(20), Theme.EMERGENCY, 26, 24, 788, 27, JLabel.RIGHT);
        s.description = new JTextArea(DEFAULT_DESCRIPTION);
        s.description.setLineWrap(true);
        s.description.setWrapStyleWord(true);
        s.description.setOpaque(false);
        s.description.setBorder(null);
        s.description.setFont(Theme.regular(16));
        s.description.setForeground(Theme.INK);
        s.description.setCaretColor(Theme.INK);
        s.description.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        s.description.setBounds(Theme.px(26), Theme.px(56), Theme.px(788), Theme.px(44));
        note.add(s.description);

        s.send = btn(s, "انشر طلب الطوارئ", FlatButton.Variant.DANGER, 15, 300, 406, 169, 48);
        s.send.addActionListener(e -> s.submit());
        FlatButton back = btn(s, "رجوع", FlatButton.Variant.SECONDARY, 15, 1060, 406, 80, 48);
        back.addActionListener(e -> actions.back());

        s.error = lab(s, " ", Theme.regular(12), Theme.EMERGENCY, 300, 462, 840, 18, JLabel.RIGHT);
        return s;
    }

    /* ---------------- 4) waiting for the nearest technician ---------------- */

    public static EmergencyScreen waiting(String title, Actions actions) {
        EmergencyScreen s = new EmergencyScreen(actions);
        s.breadcrumb(new String[]{"الرئيسية", "طلباتي", "تفاصيل الطلب"});

        RoundPanel toast = box(s, 336, 135, 768, 50, GREEN_BG, GREEN, 12);
        Tick tick = new Tick();
        tick.setBounds(Theme.px(724), Theme.px(16), Theme.px(18), Theme.px(18));
        toast.add(tick);
        lab(toast, "تم نشر طلب الطوارئ", Theme.medium(14), GREEN, 24, 14, 692, 22, JLabel.RIGHT);

        RoundPanel card = box(s, 336, 201, 768, 215, Theme.SURFACE, Theme.LINE, 12);
        Wrench w = new Wrench();
        w.setBounds(Theme.px(354), Theme.px(26), Theme.px(60), Theme.px(60));
        card.add(w);
        lab(card, "مستنيين رد أقرب فني متاح", Theme.bold(22), Theme.INK, 0, 102, 768, 30, JLabel.CENTER);
        lab(card, title + " — هنبلغك أول ما يوصلك عرض.", Theme.regular(14), Theme.MUTED, 0, 142, 768, 22, JLabel.CENTER);

        FlatButton back = btn(s, "رجوع لطلباتي", FlatButton.Variant.SECONDARY, 15, 978, 444, 126, 51);
        back.addActionListener(e -> actions.back());
        return s;
    }

    /* ---------------- behaviour (form) ---------------- */

    public void setBusy(boolean busy) {
        if (send == null) return;
        send.setEnabled(!busy);
        send.setText(busy ? "جاري النشر..." : "انشر طلب الطوارئ");
    }

    public void showError(String message) {
        if (error != null) error.setText(message == null || message.isEmpty() ? " " : message);
    }

    private void submit() {
        showError(" ");
        String text = description.getText().trim();
        if (text.length() < 5) {
            showError("اكتب وصف مختصر للمشكلة");
            return;
        }
        setBusy(true);
        actions.submit(this, text);
    }

    /* ---- accessors used by headless checks ---- */

    public void setDescription(String t) { if (description != null) description.setText(t); }
    public void clickSend() { if (send != null) send.doClick(); }
    public String errorText() { return error == null ? "" : error.getText(); }

    /* ---------------- helpers ---------------- */

    private void breadcrumb(String[] crumbs) {
        // right to left: first crumb at the right edge of the 1216 wide content area
        int right = 1328;
        for (int i = 0; i < crumbs.length; i++) {
            boolean last = i == crumbs.length - 1;
            int w = crumbs[i].length() * 9 + 12;
            lab(this, crumbs[i], Theme.medium(12), last ? Theme.INK : Theme.MUTED, right - w, 101, w, 18, JLabel.RIGHT);
            right -= w + 8;
            if (!last) {
                lab(this, "‹", Theme.regular(14), new Color(0xB6BECC), right - 12, 101, 12, 18, JLabel.CENTER);
                right -= 20;
            }
        }
    }

    private static JLabel lab(JComponent parent, String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(l);
        return l;
    }

    private static RoundPanel box(JComponent parent, int x, int y, int w, int h, Color fill, Color border, float radius) {
        RoundPanel p = new RoundPanel(fill, border, radius);
        p.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(p);
        return p;
    }

    private static FlatButton btn(JComponent parent, String text, FlatButton.Variant v, float fs, int x, int y, int w, int h) {
        FlatButton b = new FlatButton(text, v, Theme.R_CTRL, fs);
        b.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(b);
        return b;
    }

    /* ---------------- drawn icons ---------------- */

    private static class WarnCircle extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.EMERGENCY_BG);
            g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
            float s = Math.min(getWidth(), getHeight()) * 0.5f;
            Ui.warn(g2, (getWidth() - s) / 2f, (getHeight() - s) / 2f, s, Theme.EMERGENCY);
            g2.dispose();
        }
    }

    private static class Tick extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float s = Math.min(getWidth(), getHeight());
            g2.setColor(GREEN);
            g2.setStroke(new BasicStroke(Math.max(1.6f, s * 0.11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D.Float p = new Path2D.Float();
            p.moveTo(s * 0.18f, s * 0.54f);
            p.lineTo(s * 0.42f, s * 0.76f);
            p.lineTo(s * 0.84f, s * 0.26f);
            g2.draw(p);
            g2.dispose();
        }
    }

    private static class Wrench extends JComponent {
        @Override protected void paintComponent(Graphics g) {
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