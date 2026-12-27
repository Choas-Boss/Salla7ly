package sal7ly.ui.screens;
import sal7ly.api.RequestDto;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
/**
 * Client service rating screen ("تقييم الخدمة") and confirmation state.
 */
public class ReviewScreen extends JPanel {
    public interface Actions {
        void submit(ReviewScreen from, int rating, String comment);
        void back();
    }
    private int rating = 5;
    private FlatButton submitBtn;
    private JLabel errorLabel;
    private JTextArea commentArea;
    private final JButton[] starButtons = new JButton[5];
    public ReviewScreen(RequestDto request, Actions actions) {
        this(request != null ? request.title : "", false, 5, "", actions);
    }
    private ReviewScreen(String title, boolean sentMode, int initialRating, String initialComment, Actions actions) {
        this.rating = initialRating > 0 ? initialRating : 5;
        setLayout(null);
        setOpaque(false);
        add(ScreenKit.label("طلباتي", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("تقييم الخدمة", Theme.medium(12), Theme.INK, 1155, 101, 91, 18, JLabel.RIGHT));
        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(160), Theme.px(840), Theme.px(500));
        add(card);
        if (sentMode) {
            card.add(ScreenKit.label("تم إرسال تقييمك بنجاح", Theme.bold(24), Theme.NAVY, 40, 44, 760, 36, JLabel.RIGHT));
            card.add(ScreenKit.label(title == null || title.isBlank() ? "شكراً لمشاركتك رأيك" : title,
                    Theme.medium(15), Theme.MUTED, 40, 90, 760, 24, JLabel.RIGHT));
            JPanel starsRow = new JPanel(null) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    float cell = getWidth() / 5f;
                    for (int i = 0; i < 5; i++) {
                        g2.setColor(i < rating ? new Color(0xF59E0B) : Theme.LINE);
                        g2.fill(starPath(cell * i + cell / 2f, getHeight() / 2f, Theme.px(16)));
                    }
                    g2.dispose();
                }
            };
            starsRow.setOpaque(false);
            starsRow.setBounds(Theme.px(580), Theme.px(140), Theme.px(220), Theme.px(44));
            card.add(starsRow);
            String shownComment = (initialComment == null || initialComment.isBlank())
                    ? "بدون تعليق إضافي."
                    : initialComment;
            card.add(ScreenKit.label(shownComment, Theme.regular(15), Theme.INK, 40, 206, 760, 80, JLabel.RIGHT));
            FlatButton backBtn = new FlatButton("رجوع لطلباتي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            backBtn.setBounds(Theme.px(40), Theme.px(412), Theme.px(180), Theme.px(48));
            backBtn.addActionListener(e -> actions.back());
            card.add(backBtn);
            return;
        }
        card.add(ScreenKit.label("قيّم الخدمة", Theme.bold(24), Theme.INK, 40, 32, 760, 36, JLabel.RIGHT));
        card.add(ScreenKit.label(title == null || title.isBlank() ? "شاركنا تجربتك مع الفني" : title,
                Theme.regular(14), Theme.MUTED, 40, 74, 760, 22, JLabel.RIGHT));
        for (int i = 0; i < 5; i++) {
            final int starValue = i + 1;
            JButton star = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(starValue <= rating ? new Color(0xF59E0B) : new Color(0xD1D5DB));
                    g2.fill(starPath(getWidth() / 2f, getHeight() / 2f, Math.min(getWidth(), getHeight()) * 0.42f));
                    g2.dispose();
                }
            };
            star.setOpaque(false);
            star.setContentAreaFilled(false);
            star.setBorderPainted(false);
            star.setFocusPainted(false);
            star.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            star.setBounds(Theme.px(540 + (4 - i) * 52), Theme.px(120), Theme.px(44), Theme.px(44));
            star.addActionListener(e -> {
                rating = starValue;
                for (JButton b : starButtons) {
                    if (b != null) b.repaint();
                }
            });
            starButtons[i] = star;
            card.add(star);
        }
        card.add(ScreenKit.label("تعليقك (اختياري)", Theme.medium(14), Theme.INK, 40, 186, 760, 22, JLabel.RIGHT));
        commentArea = new JTextArea();
        commentArea.setFont(Theme.regular(14));
        commentArea.setForeground(Theme.INK);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        commentArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(commentArea);
        scroll.setBounds(Theme.px(40), Theme.px(216), Theme.px(760), Theme.px(130));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(scroll);
        errorLabel = ScreenKit.label("", Theme.regular(13), Theme.EMERGENCY, 40, 358, 760, 22, JLabel.RIGHT);
        card.add(errorLabel);
        submitBtn = new FlatButton("إرسال التقييم", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        submitBtn.setBounds(Theme.px(40), Theme.px(412), Theme.px(180), Theme.px(48));
        submitBtn.addActionListener(e -> {
            showError("");
            setBusy(true);
            actions.submit(this, rating, commentArea.getText().trim());
        });
        card.add(submitBtn);
        FlatButton backBtn = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        backBtn.setBounds(Theme.px(700), Theme.px(412), Theme.px(100), Theme.px(48));
        backBtn.addActionListener(e -> actions.back());
        card.add(backBtn);
    }
    public static ReviewScreen sent(String title, int rating, String comment, Actions actions) {
        return new ReviewScreen(title, true, rating, comment, actions);
    }
    public void setBusy(boolean busy) {
        if (submitBtn != null) {
            submitBtn.setEnabled(!busy);
            submitBtn.setText(busy ? "جاري الإرسال..." : "إرسال التقييم");
        }
    }
    public void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message == null ? "" : message);
        }
    }
    public static Path2D.Float starPath(float cx, float cy, float r) {
        Path2D.Float path = new Path2D.Float();
        float inner = r * 0.42f;
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2.0 + i * Math.PI / 5.0;
            float radius = (i % 2 == 0) ? r : inner;
            float x = cx + (float) (Math.cos(angle) * radius);
            float y = cy + (float) (Math.sin(angle) * radius);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.closePath();
        return path;
    }
}