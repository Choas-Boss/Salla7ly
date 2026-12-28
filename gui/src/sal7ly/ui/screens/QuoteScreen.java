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

        default void send(long requestId, double price, int minutes, String note) { }
    }

    private final JTextField price = field();
    private final JTextField eta = field();
    private final JTextField part = field();
    private final JLabel totalValue = new JLabel("—");

    private final boolean emergency;
    private final sal7ly.model.Models.OpenRequestFeedItemDto request;
    private final Actions actions;

    /** Sample data, used by SelfTest and Shot. */
    public QuoteScreen(boolean emergency, String title, Actions actions) {
        this(new sal7ly.model.Models.OpenRequestFeedItemDto(
                0, title, 0, "", 0, "", "", emergency, ""), actions);
    }

    public QuoteScreen(sal7ly.model.Models.OpenRequestFeedItemDto request, Actions actions) {
        this.emergency = request.isEmergency();
        this.request = request;
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        add(label("لوحة الفني", Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(label(emergency ? "عرض طوارئ" : "عرض سعر", Theme.medium(12), Theme.INK, 1150, 101, 90, 18, JLabel.RIGHT));

        add(label(emergency ? "ابعت عرض طوارئ" : "ابعت عرض سعر",
                Theme.bold(36), Theme.INK, 112, 135, 1216, 49, JLabel.RIGHT));
        add(label(emergency ? "حدد وقت وصولك المتوقع قبل ما تبعت العرض."
                        : "راجع تفاصيل الطلب وحدد سعر المصنعية والقطعة قبل الإرسال.",
                Theme.regular(16), Theme.MUTED, 112, 188, 1216, 24, JLabel.RIGHT));

        // ---- request summary ----
        add(label("تفاصيل الطلب", Theme.bold(20), Theme.INK, 969, 253, 334, 27, JLabel.RIGHT));
        add(label(request.title(), Theme.bold(20), Theme.INK, 969, 292, 334, 27, JLabel.RIGHT));
        add(label(request.categoryNameEn() + " · " + request.cityNameEn(),
                Theme.regular(16), Theme.MUTED, 969, 331, 334, 24, JLabel.RIGHT));

        JTextArea description = new JTextArea(request.description() == null ? "" : request.description());
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setBorder(null);
        description.setFont(Theme.regular(16));
        description.setForeground(Theme.MUTED);
        description.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        description.setBounds(Theme.px(969), Theme.px(380), Theme.px(334), Theme.px(52));
        add(description);

        add(label("تفاصيل العرض", Theme.bold(20), Theme.INK, 137, 253, 766, 27, JLabel.RIGHT));

        if (emergency) {
            Pill p = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            p.setBounds(Theme.px(137), Theme.px(253), Theme.px(74), Theme.px(26));
            add(p);
        }

        price.setToolTipText("مثال: 200");
        part.setToolTipText("سيبها فاضية لو مفيش قطعة");
        eta.setToolTipText("بالدقايق، مثال: 60");

        addField("المصنعية (ج.م)", price, 292, 319);
        addField("قطعة الغيار (ج.م) - اختياري", part, 379, 406);
        addField("وقت الوصول المتوقع (دقيقة)", eta, 466, 493);

        javax.swing.event.DocumentListener sum = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { recalc(); }
        };
        price.getDocument().addDocumentListener(sum);
        part.getDocument().addDocumentListener(sum);

        add(label("إجمالي العرض", Theme.regular(16), Theme.MUTED, 753, 570, 150, 24, JLabel.RIGHT));
        totalValue.setFont(Theme.bold(16));
        totalValue.setForeground(Theme.NAVY);
        totalValue.setBounds(Theme.px(137), Theme.px(570), Theme.px(200), Theme.px(24));
        add(totalValue);

        FlatButton send = new FlatButton("ابعت العرض", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
        send.setBounds(Theme.px(753), Theme.px(610), Theme.px(150), Theme.px(50));
        send.addActionListener(e -> submit());
        add(send);

        FlatButton back = new FlatButton("رجوع للطلبات", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        back.setBounds(Theme.px(583), Theme.px(610), Theme.px(158), Theme.px(50));
        back.addActionListener(e -> actions.cancel());
        add(back);
    }

    private void addField(String labelText, JTextField input, int labelY, int boxY) {
        add(label(labelText, Theme.medium(15), Theme.INK, 137, labelY, 766, 23, JLabel.RIGHT));
        RoundPanel box = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        box.setBounds(Theme.px(137), Theme.px(boxY), Theme.px(766), Theme.px(48));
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
        try {
            double total = amount(price) + amount(part);
            totalValue.setText(total == 0 ? "—" : new java.text.DecimalFormat("0.##").format(total) + " ج.م");
        } catch (NumberFormatException ex) {
            totalValue.setText("—");
        }
    }

    /** Fills the form; used by the screenshots and by the self-test. */
    public void setOffer(String priceValue, String etaValue, String noteValue) {
        price.setText(priceValue);
        eta.setText(etaValue);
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
    private static String clean(JTextField f) {
        return normalizeDigits(f.getText())
                .replaceAll("ج\\.?م", "")
                .replaceAll("[\\s\\p{Cf}]", "");
    }

    private static double amount(JTextField f) {
        String v = clean(f);
        return v.isEmpty() ? 0 : Double.parseDouble(v);
    }

    public String validationError() {
        String number = "\\d+(\\.\\d+)?";
        if (!clean(price).matches(number)) {
            return "خانة المصنعية مش رقم: [" + price.getText() + "]";
        }
        if (!clean(part).isEmpty() && !clean(part).matches(number)) {
            return "خانة قطعة الغيار مش رقم: [" + part.getText() + "]";
        }
        if (!clean(eta).matches("\\d{1,5}")) {
            return "خانة وقت الوصول لازم دقايق بس: [" + eta.getText() + "]";
        }
        if (amount(price) <= 0 || Integer.parseInt(clean(eta)) <= 0) {
            return "السعر ووقت الوصول لازم يكونوا أكبر من صفر.";
        }
        return null;
    }

    private void submit() {
        String error = validationError();
        if (error != null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this, error);
            return;
        }
        double value = amount(price) + amount(part);
        int minutes = Integer.parseInt(clean(eta));
        actions.send(request.id(), value, minutes, amount(part) > 0 ? "منها قطعة غيار: " + part.getText().trim() + " ج.م" : "");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // request summary card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(944), Theme.px(228), Theme.px(384), Theme.px(225), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(944), Theme.px(228),
                Theme.px(384), Theme.px(225), Theme.fx(12));
        // divider inside it
        g2.setColor(Theme.LINE);
        g2.fillRect(Theme.px(969), Theme.px(367), Theme.px(334), Math.max(1, Theme.px(1)));
        // offer form card
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(228), Theme.px(816), Theme.px(458), Theme.fx(12));
        Ui.roundBorder(g2, emergency ? Theme.EMERGENCY : Theme.LINE, Math.max(1f, Theme.fx(1)),
                Theme.px(112), Theme.px(228), Theme.px(816), Theme.px(458), Theme.fx(12));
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
