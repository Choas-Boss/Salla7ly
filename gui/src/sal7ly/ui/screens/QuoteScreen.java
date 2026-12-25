package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * "P02 · Send a quote" and "P03 · Emergency quote".
 * The same offer form in two skins: a normal quote and an emergency quote with
 * an arrival time. Nothing is sent anywhere - submitting validates the fields
 * and shows what would be posted.
 */
public class QuoteScreen extends JPanel {

    public interface Actions {
        void cancel();

        /**
         * The offer as the technician just sent it: price in pounds, arrival in
         * minutes, and the note. The app stores it so it shows up in عروضي.
         */
        default void submitted(String price, String eta, String note) {
        }
    }

    private final JTextField price = field();
    private final JTextField eta = field();
    private final JTextField note = field();
    private final JLabel totalValue = new JLabel("—");

    private final boolean emergency;
    private final String requestTitle;
    private final Actions actions;

    public QuoteScreen(boolean emergency, String requestTitle, Actions actions) {
        this.emergency = emergency;
        this.requestTitle = requestTitle;
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        // ---- breadcrumb ----
        add(label("لوحة الفني", Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(label("شغلي والأرباح", Theme.medium(12), Theme.INK, 1180, 101, 80, 18, JLabel.RIGHT));

        // ---- heading ----
        add(label(emergency ? "ابعت عرض طوارئ" : "ابعت عرض سعر",
                Theme.bold(36), Theme.INK, 112, 135, 1216, 49, JLabel.RIGHT));
        add(label(emergency ? "حدد وقت وصولك المتوقع قبل ما تبعت العرض."
                        : "راجع تفاصيل الطلب وحدد سعر المصنعية والقطعة قبل الإرسال.",
                Theme.regular(16), Theme.MUTED, 112, 188, 1216, 24, JLabel.RIGHT));

        // ---- request summary ----
        add(label("تفاصيل الطلب", Theme.bold(20), Theme.INK, 137, 253, 334, 27, JLabel.RIGHT));
        add(label(requestTitle, Theme.bold(20), Theme.INK, 137, 292, 334, 27, JLabel.RIGHT));
        add(label(emergency ? "سباكة · مدينة السادات · 0.9 كم" : "سباكة · مدينة السادات · 1.8 كم",
                Theme.regular(16), Theme.MUTED, 137, 331, 334, 24, JLabel.RIGHT));

        JTextArea description = new JTextArea(emergency
                ? "المحبس اتكسر والمياه بتغرق المطبخ دلوقتي."
                : "في تنقيط مياه مستمر من خرطوم الصرف تحت حوض المطبخ.");
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setBorder(null);
        description.setFont(Theme.regular(16));
        description.setForeground(Theme.MUTED);
        description.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        description.setBounds(Theme.px(137), Theme.px(380), Theme.px(334), Theme.px(52));
        add(description);

        // ---- offer form ----
        add(label("تفاصيل العرض", Theme.bold(20), Theme.INK, 537, 253, emergency ? 690 : 766, 27, JLabel.RIGHT));

        if (emergency) {
            Pill p = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            p.setBounds(Theme.px(1254), Theme.px(253), Theme.px(74), Theme.px(26));
            add(p);
        }

        price.setToolTipText("مثال: 280");
        eta.setToolTipText("مثال: 45");
        note.setToolTipText("أي تفاصيل تانية عن الشغل");

        addField("السعر (ج.م)", price, 292, 319);
        addField(emergency ? "وقت الوصول المتوقع (دقيقة)" : "وقت الوصول (دقيقة)", eta, 379, 406);
        addField("ملاحظة (اختياري)", note, 466, 493);

        price.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
        });

        add(label("إجمالي العرض", Theme.regular(16), Theme.MUTED, 1150, 570, 150, 24, JLabel.RIGHT));
        totalValue.setText("—");
        totalValue.setFont(Theme.bold(16));
        totalValue.setForeground(Theme.NAVY);
        totalValue.setHorizontalAlignment(JLabel.RIGHT);
        totalValue.setBounds(Theme.px(1010), Theme.px(570), Theme.px(130), Theme.px(24));
        add(totalValue);

        FlatButton send = new FlatButton(emergency ? "ابعت عرض الطوارئ" : "ابعت عرضك",
                FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
        send.setBounds(Theme.px(1160), Theme.px(610), Theme.px(168), Theme.px(50));
        send.addActionListener(e -> submit());
        add(send);

        FlatButton back = new FlatButton("إلغاء", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        back.setBounds(Theme.px(1030), Theme.px(610), Theme.px(120), Theme.px(50));
        back.addActionListener(e -> actions.cancel());
        add(back);
    }

    private void addField(String labelText, JTextField input, int labelY, int boxY) {
        add(label(labelText, Theme.medium(15), Theme.INK, 537, labelY, 766, 23, JLabel.RIGHT));
        RoundPanel box = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        box.setBounds(Theme.px(537), Theme.px(boxY), Theme.px(766), Theme.px(48));
        input.setBounds(Theme.px(14), 0, box.getWidth() - Theme.px(28), box.getHeight());
        box.add(input);
        add(box);
    }

    private static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(Theme.regular(16));
        f.setForeground(Theme.INK);
        f.setOpaque(false);
        f.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        f.setMargin(new Insets(0, 0, 0, 0));
        f.setHorizontalAlignment(JTextField.RIGHT);
        f.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return f;
    }

    private void recalc() {
        String v = price.getText().trim();
        totalValue.setText(v.isEmpty() ? "—" : v + " ج.م");
    }

    /** Fills the form; used by the screenshots and by the self-test. */
    public void setOffer(String priceValue, String etaValue, String noteValue) {
        price.setText(priceValue);
        eta.setText(etaValue);
        note.setText(noteValue);
        recalc();
    }

    /** Accepts Arabic-Indic digits and the Arabic decimal separator, so ٢٨٠ works like 280. */
    static String normalizeDigits(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (char c : raw.toCharArray()) {
            if (c >= '\u0660' && c <= '\u0669') {
                out.append((char) ('0' + (c - '\u0660')));
            } else if (c >= '\u06F0' && c <= '\u06F9') {
                out.append((char) ('0' + (c - '\u06F0')));
            } else if (c == '\u066B' || c == ',') {
                out.append('.');
            } else {
                out.append(c);
            }
        }
        return out.toString().trim();
    }

    /** null when the form can be sent, otherwise the message to show the technician. */
    public String validationError() {
        String p = price.getText().trim();
        String t = eta.getText().trim();
        if (p.isEmpty() || t.isEmpty()) {
            return "اكتب السعر ووقت الوصول بأرقام قبل الإرسال.";
        }
        double value;
        int minutes;
        try {
            value = Double.parseDouble(normalizeDigits(p));
            minutes = Integer.parseInt(normalizeDigits(t).replaceAll("[^0-9]", ""));
        } catch (Exception ex) {
            return "اكتب السعر ووقت الوصول بأرقام قبل الإرسال.";
        }
        if (value <= 0 || minutes <= 0) {
            return "السعر ووقت الوصول لازم يكونوا أكبر من صفر.";
        }
        return null;
    }

    private void submit() {
        String error = validationError();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "بيانات ناقصة", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double value = Double.parseDouble(normalizeDigits(price.getText().trim()));
        int minutes = Integer.parseInt(normalizeDigits(eta.getText().trim()).replaceAll("[^0-9]", ""));
        actions.submitted(String.valueOf((int) value), String.valueOf(minutes), note.getText().trim());
        JOptionPane.showMessageDialog(this,
                "العرض جاهز للإرسال:\n\n"
                        + requestTitle + "\n"
                        + "السعر: " + (int) value + " ج.م\n"
                        + "وقت الوصول: " + minutes + " دقيقة\n\n"
                        + "ده موك: العرض مش بيتبعت للسيرفر لحد ما الـAPI يتربط.",
                "تم تجهيز العرض", JOptionPane.INFORMATION_MESSAGE);
        actions.cancel();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // request summary card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(228), Theme.px(384), Theme.px(225), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(112), Theme.px(228),
                Theme.px(384), Theme.px(225), Theme.fx(12));
        // divider inside it
        g2.setColor(Theme.LINE);
        g2.fillRect(Theme.px(137), Theme.px(367), Theme.px(334), Math.max(1, Theme.px(1)));
        // offer form card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(512), Theme.px(228), Theme.px(816), Theme.px(458), Theme.fx(12));
        Ui.roundBorder(g2, emergency ? Theme.EMERGENCY : Theme.LINE, Math.max(1f, Theme.fx(1)),
                Theme.px(512), Theme.px(228), Theme.px(816), Theme.px(458), Theme.fx(12));
        g2.dispose();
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
}
