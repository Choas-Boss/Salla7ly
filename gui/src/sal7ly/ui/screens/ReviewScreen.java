
package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.api.RequestDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * ReviewScreen supports two independent flows:
 *
 * 1. Technician onboarding review.
 * 2. Client review submission after a completed repair request.
 */
public class ReviewScreen extends JPanel {

    public interface Actions {

        // Technician onboarding submission.
        default void submit() {
        }

        void back();

        // Client review submission.
        default void submit(ReviewScreen from, int rating, String comment) {
            submit();
        }
    }

    private static final int CARD_X = 300;
    private static final int CARD_WIDTH = 840;

    private static final Color STAR_COLOR = new Color(0xF59E0B);
    private static final Color STAR_EMPTY = new Color(0xD0D5DD);

    private JButton[] starButtons;
    private JTextArea commentArea;
    private JButton submitButton;
    private JLabel messageLabel;

    private int selectedRating = 5;
    private boolean busy;

    // ---------------- Technician onboarding ----------------

    /**
     * Everything the technician collected, read from the shared State.
     */
    private static String[][] summary() {

        return new String[][] {
                {"الاسم", State.I.name},
                {"الاختصاص", State.I.specialtiesLine()},
                {"نطاق التغطية", State.I.coverageLine()},
                {
                        "طلبات الطوارئ",
                        State.I.emergencyOptIn
                                ? "مفتوح لطلبات الطوارئ"
                                : "مقفول"
                },
                {"المستندات", State.I.docsLine()},
                {
                        "الشهادات",
                        State.I.certificates.isEmpty()
                                ? "مفيش"
                                : State.join(State.I.certificates, " · ")
                }
        };
    }

    public ReviewScreen(Actions actions) {

        setLayout(null);
        setOpaque(false);

              StepCard step = new StepCard(
                "راجع بياناتك قبل الإرسال",
                5,
                5
        );

        step.setBounds(
                Theme.px(CARD_X),
                Theme.px(135),
                Theme.px(CARD_WIDTH),
                Theme.px(104)
        );

        add(step);

        add(ScreenKit.label(
                "تسجيل فني",
                Theme.medium(12),
                Theme.MUTED,
                1275, 101, 54, 18,
                JLabel.RIGHT
        ));

        add(ScreenKit.label(
                "‹",
                Theme.regular(14),
                new Color(0xB6BECC),
                1256, 101, 12, 18,
                JLabel.CENTER
        ));

        add(ScreenKit.label(
                "المراجعة والإرسال",
                Theme.medium(12),
                Theme.INK,
                1155, 101, 91, 18,
                JLabel.RIGHT
        ));

        String[][] rows = summary();

        Card card = new Card();

        card.setBounds(
                Theme.px(CARD_X),
                Theme.px(258),
                Theme.px(CARD_WIDTH),
                Theme.px(rows.length * 52 + 8)
        );

        add(card);

        for (int i = 0; i < rows.length; i++) {

            card.add(ScreenKit.label(
                    rows[i][0] + ": " + safe(rows[i][1]),
                    Theme.medium(15),
                    Theme.INK,
                    40,
                    i * 52 + 16,
                    780,
                    24,
                    JLabel.RIGHT
            ));

            if (i < rows.length - 1) {

                JPanel line = new JPanel();

                line.setBackground(Theme.LINE);

                line.setBounds(
                        Theme.px(20),
                        Theme.px(i * 52 + 52),
                        Theme.px(800),
                        1
                );

                card.add(line);
            }
        }

        FlatButton submit = new FlatButton(
                "إرسال للمراجعة",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        submit.setBounds(
                Theme.px(300),
                Theme.px(672),
                Theme.px(160),
                Theme.px(48)
        );

        submit.addActionListener(e -> {
            if (actions != null) {
                actions.submit();
            }
        });

        add(submit);

        FlatButton back = new FlatButton(
                "رجوع",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        back.setBounds(
                Theme.px(1060),
                Theme.px(672),
                Theme.px(80),
                Theme.px(48)
        );

        back.addActionListener(e -> {
            if (actions != null) {
                actions.back();
            }
        });

        add(back);

        add(ScreenKit.label(
                "لما تبعت، فريق التوثيق بيراجع البيانات. بتقدر تعدّل في أي وقت لحد ما تتبعت.",
                Theme.regular(12),
                Theme.MUTED,
                300, 736, 840, 20,
                JLabel.RIGHT
        ));
    }

    // ---------------- Client review ----------------

    /**
     * Client review form for an existing repair request.
     */
    public ReviewScreen(RequestDto request, Actions actions) {

        buildClientReview(
                request == null
                        ? "طلب الصيانة"
                        : safe(request.title),
                actions
        );
    }

    private void buildClientReview(String requestTitle, Actions actions) {

        setLayout(null);
        setOpaque(false);

        add(ScreenKit.label(
                "الرئيسية",
                Theme.medium(12),
                Theme.MUTED,
                1275, 101, 54, 18,
                JLabel.RIGHT
        ));

        add(ScreenKit.label(
                "‹",
                Theme.regular(14),
                new Color(0xB6BECC),
                1256, 101, 12, 18,
                JLabel.CENTER
        ));

        add(ScreenKit.label(
                "تقييم الفني",
                Theme.medium(12),
                Theme.INK,
                1155, 101, 91, 18,
                JLabel.RIGHT
        ));

        add(ScreenKit.label(
                "قيّم تجربتك",
                Theme.bold(34),
                Theme.INK,
                300, 145, CARD_WIDTH, 48,
                JLabel.RIGHT
        ));

        add(ScreenKit.label(
                "رأيك بيساعد العملاء الآخرين على اختيار الفني المناسب.",
                Theme.regular(15),
                Theme.MUTED,
                300, 200, CARD_WIDTH, 28,
                JLabel.RIGHT
        ));

        Card card = new Card();

        card.setBounds(
                Theme.px(CARD_X),
                Theme.px(250),
                Theme.px(CARD_WIDTH),
                Theme.px(360)
        );

        add(card);

        card.add(ScreenKit.label(
                "تقييم الطلب",
                Theme.bold(18),
                Theme.INK,
                32, 24, 776, 30,
                JLabel.RIGHT
        ));

        card.add(ScreenKit.label(
                requestTitle,
                Theme.medium(14),
                Theme.MUTED,
                32, 64, 776, 26,
                JLabel.RIGHT
        ));

        // Rating stars.
        JPanel ratingPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER,
                Theme.px(8),
                0
        ));

        ratingPanel.setOpaque(false);

        starButtons = new JButton[5];

        for (int i = 0; i < 5; i++) {

            final int rating = i + 1;

            JButton star = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    float r = Math.min(getWidth(), getHeight()) * 0.44f;
                    g2.setColor(getForeground());
                    g2.fill(starPath(getWidth() / 2f, getHeight() / 2f, r));
                    g2.dispose();
                }
            };
            star.setPreferredSize(new Dimension(Theme.px(46), Theme.px(46)));
            star.setFocusPainted(false);
            star.setBorderPainted(false);
            star.setContentAreaFilled(false);
            star.setOpaque(false);

            star.setCursor(Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
            ));

            star.addActionListener(e -> {

                if (busy) {
                    return;
                }

                selectedRating = rating;
                updateRatingButtons();
            });

            starButtons[i] = star;
            ratingPanel.add(star);
        }

        ratingPanel.setBounds(
                Theme.px(240),
                Theme.px(110),
                Theme.px(360),
                Theme.px(55)
        );

        card.add(ratingPanel);

        updateRatingButtons();

        card.add(ScreenKit.label(
                "اكتب تعليقك (اختياري)",
                Theme.medium(14),
                Theme.INK,
                32, 180, 776, 25,
                JLabel.RIGHT
        ));

        commentArea = new JTextArea();

        commentArea.setFont(Theme.regular(14));
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setComponentOrientation(
                ComponentOrientation.RIGHT_TO_LEFT
        );

        commentArea.setForeground(Theme.INK);
        commentArea.setBackground(Theme.PAGE);
        commentArea.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JScrollPane commentScroll = new JScrollPane(commentArea);

        commentScroll.setBorder(
                BorderFactory.createLineBorder(Theme.LINE)
        );

        commentScroll.setBounds(
                Theme.px(32),
                Theme.px(210),
                Theme.px(776),
                Theme.px(90)
        );

        card.add(commentScroll);

        messageLabel = ScreenKit.label(
                " ",
                Theme.regular(12),
                Theme.EMERGENCY,
                32, 312, 776, 22,
                JLabel.RIGHT
        );

        card.add(messageLabel);

        submitButton = new JButton();
        // Use the shared styled button component.
        FlatButton submit = new FlatButton(
                "إرسال التقييم",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        submitButton = submit;

        submit.setBounds(
                Theme.px(300),
                Theme.px(650),
                Theme.px(160),
                Theme.px(48)
        );

        submit.addActionListener(e -> {

            if (busy) {
                return;
            }

            setBusy(true);

            if (actions != null) {
                actions.submit(
                        this,
                        selectedRating,
                        commentArea.getText().trim()
                );
            } else {
                setBusy(false);
            }
        });

        add(submit);

        FlatButton back = new FlatButton(
                "رجوع",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        back.setBounds(
                Theme.px(1060),
                Theme.px(650),
                Theme.px(80),
                Theme.px(48)
        );

        back.addActionListener(e -> {

            if (!busy && actions != null) {
                actions.back();
            }
        });

        add(back);
    }

    private void updateRatingButtons() {

        if (starButtons == null) {
            return;
        }

        for (int i = 0; i < starButtons.length; i++) {

            starButtons[i].setForeground(
                    i < selectedRating
                            ? STAR_COLOR : STAR_EMPTY
            );
        }
    }

    // ---------------- Submission states ----------------

    /**
     * Called by ClientApp after the review has been saved successfully.
     */
    public static ReviewScreen sent(
            String requestTitle,
            int rating,
            String comment,
            Actions actions
    ) {

        return new ReviewScreen(
                requestTitle,
                rating,
                comment,
                actions
        );
    }

    private ReviewScreen(
            String requestTitle,
            int rating,
            String comment,
            Actions actions
    ) {

        setLayout(null);
        setOpaque(false);

        add(ScreenKit.label(
                "تقييم الفني",
                Theme.medium(12),
                Theme.INK,
                1155, 101, 91, 18,
                JLabel.RIGHT
        ));

        Card card = new Card();

        card.setBounds(
                Theme.px(CARD_X),
                Theme.px(200),
                Theme.px(CARD_WIDTH),
                Theme.px(300)
        );

        add(card);

        card.add(ScreenKit.label(
                "تم إرسال تقييمك بنجاح",
                Theme.bold(24),
                Theme.NAVY,
                32, 36, 776, 40,
                JLabel.CENTER
        ));

        card.add(ScreenKit.label(
                "شكرًا لمشاركتك رأيك في تجربتك.",
                Theme.regular(15),
                Theme.MUTED,
                32, 90, 776, 26,
                JLabel.CENTER
        ));

        card.add(ScreenKit.label(
                "الطلب: " + safe(requestTitle),
                Theme.medium(14),
                Theme.INK,
                32, 136, 776, 25,
                JLabel.RIGHT
        ));

        final int sentCount = Math.max(0, Math.min(5, rating));
        JComponent sentStars = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                float r = Theme.fx(14), step = Theme.fx(36);
                float sx = (getWidth() - step * 4) / 2f, cy = getHeight() / 2f;
                for (int i = 0; i < 5; i++) {
                    g2.setColor(i < sentCount ? STAR_COLOR : STAR_EMPTY);
                    g2.fill(starPath(sx + i * step, cy, r));
                }
                g2.dispose();
            }
        };
        sentStars.setBounds(Theme.px(32), Theme.px(174), Theme.px(776), Theme.px(36));
        card.add(sentStars);

        if (comment != null && !comment.isBlank()) {

            card.add(ScreenKit.label(
                    "تعليقك: " + comment,
                    Theme.regular(13),
                    Theme.MUTED,
                    32, 224, 776, 38,
                    JLabel.RIGHT
            ));
        }

        FlatButton back = new FlatButton(
                "العودة لطلباتي",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        back.setBounds(
                Theme.px(640),
                Theme.px(550),
                Theme.px(160),
                Theme.px(48)
        );

        back.addActionListener(e -> {

            if (actions != null) {
                actions.back();
            }
        });

        add(back);
    }

    // ---------------- Busy / error handling ----------------

    /**
     * Enables or disables the client review submission button.
     */
    public void setBusy(boolean busy) {

        this.busy = busy;

        if (submitButton != null) {

            submitButton.setEnabled(!busy);

            submitButton.setText(
                    busy
                            ? "جاري الإرسال..."
                            : "إرسال التقييم"
            );
        }

        if (messageLabel != null && busy) {
            messageLabel.setText("جاري إرسال تقييمك...");
            messageLabel.setForeground(Theme.MUTED);
        }
    }

    /**
     * Displays a submission error without closing the review screen.
     */
    public void showError(String message) {

        if (messageLabel != null) {

            messageLabel.setText(
                    message == null || message.isBlank()
                            ? "تعذر إرسال التقييم. حاول مرة أخرى."
                            : message
            );

            messageLabel.setForeground(Theme.EMERGENCY);

            revalidate();
            repaint();

        } else {

            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    message,
                    "خطأ",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ---------------- Shared drawing utility ----------------

    /**
     * Creates a five-point star centered at (centerX, centerY).
     * Used by LandingScreen for its rating artwork.
     */
    public static Shape starPath(
            float centerX,
            float centerY,
            float radius
    ) {

        Path2D.Float path = new Path2D.Float();

        for (int i = 0; i < 10; i++) {

            double angle = -Math.PI / 2.0 + i * Math.PI / 5.0;

            float currentRadius = (i % 2 == 0)
                    ? radius
                    : radius * 0.45f;

            float x = centerX
                    + (float) (Math.cos(angle) * currentRadius);

            float y = centerY
                    + (float) (Math.sin(angle) * currentRadius);

            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }

        path.closePath();

        return path;
    }

    // ---------------- Helpers ----------------

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
