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

public class ReviewScreen extends JPanel {

    public interface Actions {
        default void submit() {}
        default void submit(ReviewScreen from, int rating, String comment) { submit(); }
        void back();
    }

    private FlatButton submitBtn;
    private JLabel errorLabel;
    private int selectedRating = 5;

    /** شاشة مراجعة بيانات الفني (Onboarding step 6/6) */
    public ReviewScreen(Actions actions) {
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("راجع بياناتك قبل الإرسال", 6, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("المراجعة والإرسال", Theme.medium(12), Theme.INK, 1155, 101, 91, 18, JLabel.RIGHT));

        String[][] summary = summary();
        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(summary.length * 52 + 8));
        add(card);
        for (int i = 0; i < summary.length; i++) {
            card.add(ScreenKit.label(summary[i][0] + ": " + summary[i][1], Theme.medium(15), Theme.INK,
                    40, i * 52 + 16, 780, 24, JLabel.RIGHT));
            if (i < summary.length - 1) {
                JPanel line = new JPanel();
                line.setBackground(Theme.LINE);
                line.setBounds(Theme.px(20), Theme.px(i * 52 + 52), Theme.px(800), 1);
                card.add(line);
            }
        }

        FlatButton submit = new FlatButton("إرسال للمراجعة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        submit.setBounds(Theme.px(300), Theme.px(672), Theme.px(160), Theme.px(48));
        submit.addActionListener(e -> actions.submit());
        add(submit);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(672), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(ScreenKit.label("لما تبعت، فريق التوثيق بيراجع البيانات. بتقدر تعدّل في أي وقت لحد ما تتبعت.",
                Theme.regular(12), Theme.MUTED, 300, 736, 840, 20, JLabel.RIGHT));
    }

    /** شاشة تقييم العميل للفني (ClientApp) */
    public ReviewScreen(RequestDto request, Actions actions) {
        setLayout(null);
        setOpaque(false);

        String title = request != null && request.title != null ? request.title : "تقييم الخدمة";
        add(ScreenKit.label("تقييم الخدمة", Theme.bold(24), Theme.INK, 728, 120, 412, 34, JLabel.RIGHT));
        add(ScreenKit.label(title, Theme.regular(15), Theme.MUTED, 300, 160, 840, 24, JLabel.RIGHT));

        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(205), Theme.px(840), Theme.px(380));
        add(card);

        card.add(ScreenKit.label("التقييم (من 1 إلى 5):", Theme.medium(15), Theme.INK, 40, 28, 760, 24, JLabel.RIGHT));
        JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingBox.setSelectedItem(5);
        ratingBox.setFont(Theme.medium(15));
        ratingBox.setBounds(Theme.px(680), Theme.px(62), Theme.px(120), Theme.px(40));
        ratingBox.addActionListener(e -> selectedRating = (Integer) ratingBox.getSelectedItem());
        card.add(ratingBox);

        card.add(ScreenKit.label("تعليقك على الخدمة:", Theme.medium(15), Theme.INK, 40, 120, 760, 24, JLabel.RIGHT));
        JTextArea commentArea = new JTextArea();
        commentArea.setFont(Theme.regular(14));
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JScrollPane scroll = new JScrollPane(commentArea);
        scroll.setBounds(Theme.px(40), Theme.px(154), Theme.px(760), Theme.px(150));
        card.add(scroll);

        errorLabel = ScreenKit.label("", Theme.regular(13), Theme.EMERGENCY, 40, 320, 760, 24, JLabel.RIGHT);
        card.add(errorLabel);

        submitBtn = new FlatButton("إرسال التقييم", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        submitBtn.setBounds(Theme.px(300), Theme.px(615), Theme.px(160), Theme.px(48));
        submitBtn.addActionListener(e -> {
            setBusy(true);
            actions.submit(this, selectedRating, commentArea.getText().trim());
        });
        add(submitBtn);

        FlatButton backBtn = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        backBtn.setBounds(Theme.px(1060), Theme.px(615), Theme.px(80), Theme.px(48));
        backBtn.addActionListener(e -> actions.back());
        add(backBtn);
    }

    private ReviewScreen() {
        setLayout(null);
        setOpaque(false);
    }

    public static ReviewScreen sent(String title, int rating, String comment, Actions actions) {
        ReviewScreen s = new ReviewScreen();
        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(200), Theme.px(840), Theme.px(260));
        s.add(card);

        card.add(ScreenKit.label("تم إرسال تقييمك بنجاح (" + rating + " / 5)",
                Theme.bold(22), Theme.SUCCESS, 40, 40, 760, 34, JLabel.RIGHT));
        card.add(ScreenKit.label(title != null ? title : "",
                Theme.medium(15), Theme.INK, 40, 92, 760, 26, JLabel.RIGHT));
        card.add(ScreenKit.label(comment != null ? comment : "",
                Theme.regular(14), Theme.MUTED, 40, 130, 760, 50, JLabel.RIGHT));

        FlatButton backBtn = new FlatButton("رجوع لطلباتي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        backBtn.setBounds(Theme.px(300), Theme.px(490), Theme.px(180), Theme.px(48));
        backBtn.addActionListener(e -> actions.back());
        s.add(backBtn);
        return s;
    }

    public void setBusy(boolean busy) {
        if (submitBtn != null) submitBtn.setEnabled(!busy);
    }

    public void showError(String message) {
        if (errorLabel != null) errorLabel.setText(message != null ? message : "حدث خطأ");
    }

    public static Path2D.Float starPath(float cx, float cy, float outerRadius) {
        float innerRadius = outerRadius * 0.42f;
        Path2D.Float path = new Path2D.Float();
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            float r = (i % 2 == 0) ? outerRadius : innerRadius;
            float x = cx + (float) (Math.cos(angle) * r);
            float y = cy + (float) (Math.sin(angle) * r);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.closePath();
        return path;
    }

    private static String[][] summary() {
        return new String[][]{
                {"الاسم", State.I.name},
                {"الاختصاص", State.I.specialtiesLine()},
                {"نطاق التغطية", State.I.coverageLine()},
                {"طلبات الطوارئ", State.I.emergencyOptIn ? "مفتوح لطلبات الطوارئ" : "مقفول"},
                {"البطاقة الشخصية", State.I.cardMask},
                {"المستندات", State.I.docsLine()},
                {"الشهادات", State.I.certificates.isEmpty()
                        ? "مفيش" : State.join(State.I.certificates, " · ")},
        };
    }
}