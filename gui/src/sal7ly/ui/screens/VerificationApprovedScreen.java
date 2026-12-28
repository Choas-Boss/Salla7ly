package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import java.awt.Color;

/** "P01 · Verification approved — تم توثيق حسابك" */
public class VerificationApprovedScreen extends BaseScreen {

    public interface Actions {
        void startReceiving();

        void viewProfile();
    }

    public VerificationApprovedScreen(Actions actions) {
        breadcrumb("حسابي", "حالة التوثيق");
        heading("تم توثيق حسابك", "حالة تسجيلك كمقدّم خدمة.");

        Card card = new Card();
        card.setBounds(Theme.px(385), Theme.px(248), Theme.px(670), Theme.px(232));
        add(card);

        Pill chip = new Pill("تم التوثيق", new Color(0xECFDF3), new Color(0x1F8A5B), 13f, 12f, false);
        chip.setBounds(Theme.px(540), Theme.px(24), Theme.px(100), Theme.px(28));
        card.add(chip);

        card.add(label("أهلاً يا " + State.I.name, Theme.bold(24), Theme.INK,
                30, 70, 610, 36, JLabel.RIGHT));
        card.add(label("تقدر دلوقتي تشوف طلبات الصيانة في منطقتك وتبعت عروضك.",
                Theme.regular(14), Theme.MUTED, 30, 116, 610, 24, JLabel.RIGHT));

        FlatButton start = new FlatButton("روح للطلبات الواردة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        start.setBounds(Theme.px(450), Theme.px(158), Theme.px(190), Theme.px(48));
        start.addActionListener(e -> actions.startReceiving());
        card.add(start);

        FlatButton profile = new FlatButton("تعديل بياناتي", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
        profile.setBounds(Theme.px(30), Theme.px(158), Theme.px(150), Theme.px(48));
        profile.addActionListener(e -> actions.viewProfile());
        card.add(profile);
    }
}