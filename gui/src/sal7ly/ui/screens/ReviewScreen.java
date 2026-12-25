package sal7ly.ui.screens;

import sal7ly.api.RequestDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/**
 * "08 Completion": rate the service (stars + comment) and the "your review was sent" card.
 * The screen only draws and validates; sending the review is the caller's job
 * (see ClientApp), which answers with setBusy / showError.
 */
public class ReviewScreen extends JPanel {

    public interface Actions {
        void submit(ReviewScreen from, int rating, String comment);
        void back();
    }

    private static final Color STAR_ON = new Color(0x2E90FA);
    private static final Color STAR_OFF = new Color(0xC7CEDA);

    private final Actions actions;
    private StarRow stars;
    private HintArea comment;
    private JLabel error;
    private FlatButton send;

    /** The rating form for one completed request. */
    public ReviewScreen(RequestDto request, Actions actions) {
        this.actions = actions;
        init("التقييم");

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        card.setBounds(Theme.px(432), Theme.px(135), Theme.px(576), Theme.px(352));
        card.add(lab("تقييم الخدمة", Theme.bold(22), Theme.INK, 0, 28, 576, 30, JLabel.CENTER));
        card.add(lab(request.title, Theme.regular(14), Theme.MUTED, 0, 64, 576, 22, JLabel.CENTER));

        stars = new StarRow();
        stars.setBounds(Theme.px(194), Theme.px(102), Theme.px(188), Theme.px(34));
        card.add(stars);

        RoundPanel box = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        box.setBounds(Theme.px(32), Theme.px(152), Theme.px(512), Theme.px(96));
        comment = new HintArea("اكتب تعليقك عن الشغل (اختياري)");
        comment.setBounds(Theme.px(14), Theme.px(10), Theme.px(484), Theme.px(76));
        box.add(comment);
        card.add(box);

        error = lab(" ", Theme.regular(12), Theme.EMERGENCY, 32, 256, 512, 18, JLabel.RIGHT);
        card.add(error);

        send = new FlatButton("ابعت التقييم", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        send.setBounds(Theme.px(32), Theme.px(284), Theme.px(512), Theme.px(46));
        send.addActionListener(e -> submit());
        card.add(send);
        add(card);
    }

    /** The "your review was sent" card. */
    public static ReviewScreen sent(String requestTitle, int rating, String commentText, Actions actions) {
        return new ReviewScreen(requestTitle, rating, commentText, actions);
    }

    private ReviewScreen(String requestTitle, int rating, String commentText, final Actions actions) {
        this.actions = actions;
        init("تم إرسال التقييم");

        boolean hasComment = commentText != null && !commentText.isEmpty();
        int buttonY = hasComment ? 164 : 120;
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        card.setBounds(Theme.px(400), Theme.px(135), Theme.px(640), Theme.px(buttonY + 44 + 28));

        card.add(lab("تم إرسال تقييمك", Theme.bold(22), Theme.INK, 32, 26, 576, 30, JLabel.RIGHT));
        card.add(lab(String.valueOf(rating), Theme.bold(18), STAR_ON, 32, 30, 18, 24, JLabel.LEFT));
        StarIcon icon = new StarIcon();
        icon.setBounds(Theme.px(52), Theme.px(33), Theme.px(18), Theme.px(18));
        card.add(icon);

        card.add(lab("تقييمك لخدمة " + requestTitle, Theme.regular(14), Theme.INK, 32, 72, 576, 22, JLabel.RIGHT));
        if (hasComment) {
            JTextArea t = new JTextArea(commentText);
            t.setLineWrap(true);
            t.setWrapStyleWord(true);
            t.setEditable(false);
            t.setFocusable(false);
            t.setOpaque(false);
            t.setBorder(null);
            t.setFont(Theme.regular(14));
            t.setForeground(Theme.MUTED);
            t.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            t.setBounds(Theme.px(32), Theme.px(102), Theme.px(576), Theme.px(48));
            card.add(t);
        }

        FlatButton back = new FlatButton("ارجع لطلباتي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(32), Theme.px(buttonY), Theme.px(576), Theme.px(44));
        back.addActionListener(e -> actions.back());
        card.add(back);
        add(card);
    }

    private void init(String lastCrumb) {
        setLayout(null);
        setOpaque(false);
        add(lab("الرئيسية", Theme.medium(12), Theme.MUTED, 1272, 101, 56, 18, JLabel.RIGHT));
        add(lab("‹", Theme.regular(14), new Color(0xB6BECC), 1253, 101, 12, 18, JLabel.CENTER));
        add(lab("طلباتي", Theme.medium(12), Theme.MUTED, 1198, 101, 50, 18, JLabel.RIGHT));
        add(lab("‹", Theme.regular(14), new Color(0xB6BECC), 1179, 101, 12, 18, JLabel.CENTER));
        add(lab(lastCrumb, Theme.medium(12), Theme.INK, 1030, 101, 144, 18, JLabel.RIGHT));
    }

    /* ---------------- behaviour ---------------- */

    public void setBusy(boolean busy) {
        send.setEnabled(!busy);
        send.setText(busy ? "جاري الإرسال..." : "ابعت التقييم");
    }

    public void showError(String message) {
        error.setText(message == null || message.isEmpty() ? " " : message);
    }

    private void submit() {
        showError(" ");
        if (stars.rating() < 1) {
            showError("اختاري عدد النجوم");
            return;
        }
        setBusy(true);
        actions.submit(this, stars.rating(), comment.getText().trim());
    }

    /* ---- accessors used by headless checks ---- */

    public void setRating(int r) { stars.setRating(r); }
    public void setComment(String c) { comment.setText(c); }
    public void clickSend() { send.doClick(); }
    public String errorText() { return error.getText(); }

    /* ---------------- helpers and widgets ---------------- */

    private static JLabel lab(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        return l;
    }

    static Path2D.Float starPath(float cx, float cy, float r) {
        Path2D.Float p = new Path2D.Float();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            float rr = (i % 2 == 0) ? r : r * 0.45f;
            float x = cx + (float) (Math.cos(ang) * rr);
            float y = cy + (float) (Math.sin(ang) * rr);
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    /** Five clickable stars. */
    private static class StarRow extends JComponent {
        private int rating;
        private int hover;

        StarRow() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) { rating = indexAt(e.getX()); repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e) { hover = 0; repaint(); }
            });
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                public void mouseMoved(java.awt.event.MouseEvent e) { hover = indexAt(e.getX()); repaint(); }
            });
        }

        int rating() { return rating; }
        void setRating(int r) { rating = Math.max(0, Math.min(5, r)); repaint(); }

        private int indexAt(int x) {
            int cell = Theme.px(40);
            int i = x / Math.max(1, cell) + 1;
            return Math.max(1, Math.min(5, i));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float cell = Theme.fx(40);
            float r = Theme.fx(14);
            int shown = hover > 0 ? hover : rating;
            for (int i = 0; i < 5; i++) {
                java.awt.Shape s = starPath(cell * i + cell / 2f - Theme.fx(6), getHeight() / 2f, r);
                if (i < shown) {
                    g2.setColor(STAR_ON);
                    g2.fill(s);
                } else {
                    g2.setColor(STAR_OFF);
                    g2.setStroke(new BasicStroke(Math.max(1.5f, Theme.fx(1.6))));
                    g2.draw(s);
                }
            }
            g2.dispose();
        }
    }

    private static class StarIcon extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(STAR_ON);
            g2.fill(starPath(getWidth() / 2f, getHeight() / 2f, Math.min(getWidth(), getHeight()) / 2f));
            g2.dispose();
        }
    }

    /** Multi-line comment box with a grey hint while empty. */
    private static class HintArea extends JTextArea {
        private final String hint;

        HintArea(String hint) {
            this.hint = hint;
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setFont(Theme.regular(14));
            setForeground(Theme.INK);
            setCaretColor(Theme.INK);
            setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(0xA0A9B8));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getWidth() - fm.stringWidth(hint), fm.getAscent());
                g2.dispose();
            }
        }
    }
}