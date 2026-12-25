package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;

/**
 * "12 · /onboarding/review — راجع بياناتك قبل الإرسال"
 * The last step before review: everything the wizard collected, on one card.
 */
public class ReviewScreen extends JPanel {

    public interface Actions {
        void submit();

        void back();
    }

    /** Everything the wizard collected, read from the one place it is kept. */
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
}
