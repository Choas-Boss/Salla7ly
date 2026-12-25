package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * "12 · /onboarding/status — جاري مراجعة بياناتك"
 * What the technician sees after sending the wizard for review.
 */
public class VerificationStatusScreen extends JPanel {

    public interface Actions {
        void nudge();

        void previewUnverified();

        void back();
    }

    public VerificationStatusScreen(Actions actions) {
        setLayout(null);
        setOpaque(false);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("حالة التوثيق", Theme.medium(12), Theme.INK, 1170, 101, 76, 18, JLabel.RIGHT));

        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(160), Theme.px(840), Theme.px(226));
        add(card);

        Pill chip = new Pill("تحت المراجعة", new Color(0xFFF4E5), new Color(0x9A5B00), 9999f, 12f, true);
        chip.setBounds(Theme.px(720), Theme.px(26), Theme.px(100), Theme.px(28));
        card.add(chip);

        card.add(new Progress());
        card.add(ScreenKit.label("جاري مراجعة بياناتك", Theme.bold(26), Theme.INK, 40, 76, 760, 36, JLabel.RIGHT));
        card.add(ScreenKit.label("عادةً المراجعة بتاخد 24 ساعة. هنسنتك إشعار أول ما توافق.",
                Theme.regular(14), Theme.MUTED, 40, 118, 760, 22, JLabel.RIGHT));

        FlatButton nudge = new FlatButton("مطالبة بالموافقة على التوثيق", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 14);
        nudge.setBounds(Theme.px(40), Theme.px(158), Theme.px(246), Theme.px(44));
        nudge.addActionListener(e -> actions.nudge());
        card.add(nudge);

        FlatButton preview = new FlatButton("معاينة شكل الحساب قبل التوثيق", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
        preview.setBounds(Theme.px(300), Theme.px(158), Theme.px(240), Theme.px(44));
        preview.addActionListener(e -> actions.previewUnverified());
        card.add(preview);

        // what the wizard was given, so the choices are visible on the waiting page too
        add(ScreenKit.label("التخصصات: " + State.I.specialtiesLine(), Theme.medium(14), Theme.INK,
                300, 396, 840, 22, JLabel.RIGHT));
        add(ScreenKit.label("نطاق التغطية: " + State.I.coverageLine()
                        + (State.I.emergencyOptIn ? " · بتستقبل طلبات طوارئ" : " · مش بتستقبل طوارئ"),
                Theme.regular(13), Theme.MUTED, 300, 422, 840, 22, JLabel.RIGHT));

        FlatButton back = new FlatButton("رجوع للرئيسية", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(300), Theme.px(466), Theme.px(150), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(ScreenKit.label("العروض بتظهر باسمك الحقيقي بس بعد التوثيق. لحد ساعتها الحساب شغال، بس العملاء مش هيشوفوا علامة التوثيق.",
                Theme.regular(12), Theme.MUTED, 300, 530, 840, 20, JLabel.RIGHT));
    }

    /** The review rail under the chip: half done, the rest waits on the team. */
    private static class Progress extends JPanel {
        Progress() {
            setOpaque(false);
            setBounds(Theme.px(40), Theme.px(64), Theme.px(760), Theme.px(8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.roundRect(g2, Theme.PAGE, 0, 0, getWidth(), getHeight(), Theme.fx(4));
            Ui.roundRect(g2, Theme.NAVY, getWidth() * 0.55f, 0, getWidth() * 0.45f, getHeight(), Theme.fx(4));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
