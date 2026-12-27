package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;

/**
 * "12 · /onboarding/identity — البطاقة الشخصية"
 * Technician national ID, step 3 of the wizard.
 *
 * The number is shown masked, the way the frame shows it, and the note says who
 * can read it. There is no field to type the number into: the design keeps the
 * digits off the screen, and this build does the same.
 */
public class IdentityScreen extends JPanel {

    public interface Actions {
        void next();

        void back();
    }

    public IdentityScreen(Actions actions) {
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("البطاقة الشخصية", 3, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("البطاقة الشخصية", Theme.medium(12), Theme.INK, 1160, 101, 86, 18, JLabel.RIGHT));

        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(126));
        add(card);

        card.add(ScreenKit.label("رقم البطاقة: " + sal7ly.State.I.cardMask, Theme.medium(17), Theme.INK, 40, 26, 780, 26, JLabel.RIGHT));

        card.add(ScreenKit.label("الاسم على البطاقة: " + sal7ly.State.I.cardHolder, Theme.medium(16), Theme.INK, 40, 76, 780, 24, JLabel.RIGHT));

        add(ScreenKit.label("بيانات مشفّرة، والتوثيق بيوصّل بس هو اللي بيقراها.",
                Theme.regular(12), Theme.MUTED, 300, 402, 840, 20, JLabel.RIGHT));

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(470), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> actions.next());
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(470), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);
    }
}