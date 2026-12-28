package sal7ly.ui.screens;

import sal7ly.model.Models.ReviewDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;
import sal7ly.ui.components.StatCard;
import sal7ly.ui.components.Tabs;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dedicated screen for viewing the technician's client reviews and rating summary
 * outside the profile screen.
 */
public class TechnicianReviewsScreen extends BaseScreen {

    private static final Color STAR_EMPTY = new Color(0xD0D5DD);
    private static final Color GOOD_BG = new Color(0xECFDF3);
    private static final Color GOOD_FG = new Color(0x027A48);
    private static final Color MID_BG = new Color(0xFFFAEB);
    private static final Color MID_FG = new Color(0xB54708);

    private static final DateTimeFormatter ARABIC_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy · hh:mm a", Locale.forLanguageTag("ar-EG"));

    private final List<ReviewDto> allReviews;
    private final JPanel listContainer = new JPanel();
    private final JScrollPane scrollPane;
    private int activeFilter = 0;

    public TechnicianReviewsScreen(List<ReviewDto> reviews, Runnable onRefresh) {
        this.allReviews = reviews == null ? List.of() : new ArrayList<>(reviews);

        breadcrumb("لوحة الفني", "تقييماتي");
        heading("تقييماتي", "آراء العملاء وتقييماتهم لشغلك المنفذ.");

        int total = allReviews.size();
        int fiveStar = 0;
        double sum = 0;
        for (ReviewDto r : allReviews) {
            sum += r.rating();
            if (r.rating() >= 5) {
                fiveStar++;
            }
        }
        String avgText = total == 0 ? "—" : String.format(Locale.US, "%.1f / 5", sum / total);
        String avgNote = total == 0 ? "لا توجد تقييمات بعد" : "من أصل " + total + " تقييم";

        stat(0, avgText, "متوسط التقييم", avgNote, Theme.WARNING);
        stat(1, String.valueOf(total), "إجمالي التقييمات", "تقييمات موثّقة من العملاء", Theme.NAVY);
        stat(2, String.valueOf(fiveStar), "تقييمات 5 نجوم", "نسبة الرضا الممتاز", Theme.SUCCESS);

        if (onRefresh != null) {
            FlatButton refresh = new FlatButton("تحديث", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
            refresh.setBounds(Theme.px(MARGIN), Theme.px(380), Theme.px(110), Theme.px(38));
            refresh.addActionListener(e -> onRefresh.run());
            add(refresh);
        }

        Tabs tabs = new Tabs(
                new String[]{"الكل", "5 نجوم", "4 نجوم", "3 نجوم فأقل"},
                0,
                index -> {
                    activeFilter = index;
                    rebuildList();
                }
        );
        int tabsX = onRefresh != null ? MARGIN + 126 : MARGIN;
        int tabsW = onRefresh != null ? CONTENT_W - 126 : CONTENT_W;
        tabs.setBounds(Theme.px(tabsX), Theme.px(380), Theme.px(tabsW), Theme.px(38));
        add(tabs);

        listContainer.setLayout(null);
        listContainer.setOpaque(false);

        scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(Theme.px(20));
        scrollPane.setBounds(Theme.px(MARGIN), Theme.px(436), Theme.px(CONTENT_W), Theme.px(470));
        add(scrollPane);

        rebuildList();
    }

    private void stat(int i, String value, String label, String note, Color accent) {
        StatCard c = new StatCard(value, label, note, accent);
        int w = 392;
        int gap = 20;
        c.setBounds(Theme.px(MARGIN + (2 - i) * (w + gap)), Theme.px(232), Theme.px(w), Theme.px(120));
        add(c);
    }

    private void rebuildList() {
        listContainer.removeAll();

        List<ReviewDto> filtered = new ArrayList<>();
        for (ReviewDto r : allReviews) {
            if (matchesFilter(r.rating())) {
                filtered.add(r);
            }
        }

        int cardW = CONTENT_W - 18;
        int y = 0;

        if (filtered.isEmpty()) {
            JPanel empty = emptyCard(cardW);
            int h = 200;
            empty.setBounds(0, 0, Theme.px(cardW), Theme.px(h));
            listContainer.add(empty);
            y = h;
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                JPanel card = reviewCard(filtered.get(i), cardW);
                int h = card.getPreferredSize().height;
                card.setBounds(0, Theme.px(y), Theme.px(cardW), h);
                listContainer.add(card);
                y += Math.round(h / Math.max(0.1f, Theme.fx(1f)));
                if (i < filtered.size() - 1) {
                    y += 12;
                }
            }
        }

        listContainer.setPreferredSize(new Dimension(Theme.px(cardW), Theme.px(Math.max(1, y))));
        listContainer.revalidate();
        listContainer.repaint();
    }

    private boolean matchesFilter(int rating) {
        return switch (activeFilter) {
            case 1 -> rating == 5;
            case 2 -> rating == 4;
            case 3 -> rating <= 3;
            default -> true;
        };
    }

    private JPanel emptyCard(int cardW) {
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setLayout(null);

        StarBar stars = new StarBar(0, 22);
        stars.setBounds(Theme.px(cardW / 2 - 70), Theme.px(44), Theme.px(140), Theme.px(28));
        card.add(stars);

        String titleText = allReviews.isEmpty()
                ? "لا توجد تقييمات حتى الآن"
                : "لا توجد تقييمات مطابقة لهذا التصنيف";
        JLabel title = new JLabel(titleText, JLabel.CENTER);
        title.setFont(Theme.bold(18));
        title.setForeground(Theme.INK);
        title.setBounds(Theme.px(40), Theme.px(88), Theme.px(cardW - 80), Theme.px(28));
        card.add(title);

        String subText = allReviews.isEmpty()
                ? "ستظهر هنا آراء العملاء وتقييماتهم فور إكمال الطلبات."
                : "جرّب اختيار تصنيف آخر لعرض باقي التقييمات.";
        JLabel sub = new JLabel(subText, JLabel.CENTER);
        sub.setFont(Theme.regular(13));
        sub.setForeground(Theme.MUTED);
        sub.setBounds(Theme.px(40), Theme.px(122), Theme.px(cardW - 80), Theme.px(22));
        card.add(sub);

        return card;
    }

    private JPanel reviewCard(ReviewDto review, int cardW) {
        String rawComment = review.comment() == null ? "" : review.comment().trim();
        boolean hasComment = !rawComment.isEmpty();
        String commentText = hasComment ? rawComment : "لم يكتب العميل تعليقاً نصياً.";

        int commentLines = Math.max(1, (int) Math.ceil(commentText.length() / 90.0));
        int commentH = Math.max(26, commentLines * 24);
        int cardH = 88 + commentH + 20;

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setLayout(null);
        card.setPreferredSize(new Dimension(Theme.px(cardW), Theme.px(cardH)));

        // Top-left: Rating pill + vector stars
        int clampedRating = Math.max(0, Math.min(5, review.rating()));
        Color pillBg = clampedRating >= 4 ? GOOD_BG : (clampedRating == 3 ? MID_BG : Theme.EMERGENCY_BG);
        Color pillFg = clampedRating >= 4 ? GOOD_FG : (clampedRating == 3 ? MID_FG : Theme.EMERGENCY);

        Pill ratingPill = new Pill(clampedRating + " / 5", pillBg, pillFg, 12f, 12f, false);
        ratingPill.setHorizontalAlignment(JLabel.CENTER);
        ratingPill.setBorder(BorderFactory.createEmptyBorder());
        ratingPill.setBounds(Theme.px(24), Theme.px(20), Theme.px(64), Theme.px(28));
        card.add(ratingPill);

        StarBar stars = new StarBar(clampedRating, 18);
        stars.setBounds(Theme.px(100), Theme.px(22), Theme.px(120), Theme.px(24));
        card.add(stars);

        // Top-right: Request reference + formatted date
        JLabel reqLabel = new JLabel("طلب رقم #" + review.requestId(), JLabel.RIGHT);
        reqLabel.setFont(Theme.bold(15));
        reqLabel.setForeground(Theme.INK);
        reqLabel.setBounds(Theme.px(240), Theme.px(18), Theme.px(cardW - 264), Theme.px(24));
        card.add(reqLabel);

        JLabel dateLabel = new JLabel(formatDate(review.createdAt()), JLabel.RIGHT);
        dateLabel.setFont(Theme.regular(12));
        dateLabel.setForeground(Theme.MUTED);
        dateLabel.setBounds(Theme.px(240), Theme.px(44), Theme.px(cardW - 264), Theme.px(20));
        card.add(dateLabel);

        // Subtle divider
        JPanel divider = new JPanel();
        divider.setBackground(Theme.LINE);
        divider.setBounds(Theme.px(24), Theme.px(74), Theme.px(cardW - 48), 1);
        card.add(divider);

        // Comment body
        JTextArea commentArea = new JTextArea(commentText);
        commentArea.setEditable(false);
        commentArea.setFocusable(false);
        commentArea.setOpaque(false);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBorder(null);
        commentArea.setFont(Theme.regular(14));
        commentArea.setForeground(hasComment ? Theme.INK : Theme.MUTED);
        commentArea.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        commentArea.setBounds(Theme.px(24), Theme.px(88), Theme.px(cardW - 48), Theme.px(commentH));
        card.add(commentArea);

        return card;
    }

    private static String formatDate(String iso) {
        if (iso == null || iso.isBlank()) {
            return "";
        }
        try {
            OffsetDateTime odt = OffsetDateTime.parse(iso.trim());
            return ARABIC_DATE.format(odt.atZoneSameInstant(ZoneId.systemDefault()));
        } catch (Exception ignored) {
            return iso.replace('T', ' ').replaceAll("\\.\\d+.*$", "");
        }
    }

    /** Crisp vector 5-star row painted with Graphics2D (never relies on Unicode star glyphs). */
    private static class StarBar extends JPanel {
        private final int rating;
        private final int starSize;

        StarBar(int rating, int starSize) {
            this.rating = rating;
            this.starSize = starSize;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float size = Theme.fx(starSize);
            float gap = Theme.fx(4);
            float y = (getHeight() - size) / 2f;

            for (int i = 0; i < 5; i++) {
                float x = i * (size + gap);
                g2.setColor(i < rating ? Theme.WARNING : STAR_EMPTY);
                g2.fill(starShape(x + size / 2f, y + size / 2f, size / 2f, size / 4.4f));
            }
            g2.dispose();
        }

        private static Path2D starShape(float cx, float cy, float outerR, float innerR) {
            Path2D path = new Path2D.Float();
            double angle = -Math.PI / 2.0;
            double step = Math.PI / 5.0;
            for (int i = 0; i < 10; i++) {
                float r = (i % 2 == 0) ? outerR : innerR;
                double px = cx + Math.cos(angle) * r;
                double py = cy + Math.sin(angle) * r;
                if (i == 0) {
                    path.moveTo(px, py);
                } else {
                    path.lineTo(px, py);
                }
                angle += step;
            }
            path.closePath();
            return path;
        }
    }
}