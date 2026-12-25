package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import java.awt.Color;

/**
 * "P01 · Verification approved — تم توثيق حسابك"
 * The state right after the documents are approved.
 */
public class VerificationApprovedScreen extends BaseScreen {

    public interface Actions {
        void startReceiving();

        void viewProfile();
    }

    public VerificationApprovedScreen(Actions actions) {
        breadcrumb("حسابي", "حالة التوثيق");
        heading("تم توثيق حسابك", "من هنا كل عروضك بتظهر باسمك الحقيقي، وعلامة التوثيق جنب اسمك.");

        Card card = new Card(new Color(0xF3FCF7), new Color(0xC4EBD5), Theme.R_CARD);
        card.setBounds(Theme.px(MARGIN), Theme.px(248), Theme.px(CONTENT_W), Theme.px(196));
        add(card);

        Pill chip = new Pill("موثّق", new Color(0xECFDF3), new Color(0x1F8A5B), 13f, 12f, false);
        chip.setBounds(Theme.px(24), Theme.px(26), Theme.px(90), Theme.px(28));
        card.add(chip);

        card.add(label("الحساب اتوثّق", Theme.bold(24), Theme.INK, 40, 26, 900, 34, JLabel.RIGHT));
        card.add(label("المستندات اتقبلت. العملاء بقوا يشوفوا علامة التوثيق على عروضك، والطلبات اللي فيها دفع أونلاين بتوصلك.",
                Theme.regular(14), Theme.MUTED, 40, 70, 1000, 24, JLabel.RIGHT));

        FlatButton start = new FlatButton("ابدأ تستقبل طلبات", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        start.setBounds(Theme.px(40), Theme.px(120), Theme.px(210), Theme.px(48));
        start.addActionListener(e -> actions.startReceiving());
        card.add(start);

        FlatButton profile = new FlatButton("شوف ملفك العام", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        profile.setBounds(Theme.px(262), Theme.px(120), Theme.px(180), Theme.px(48));
        profile.addActionListener(e -> actions.viewProfile());
        card.add(profile);

        add(label("بتقدر تعدّل بياناتك في أي وقت من حسابي، والتوثيق بيفضل زي ما هو.",
                Theme.regular(12), Theme.MUTED, MARGIN, 466, CONTENT_W, 20, JLabel.RIGHT));
    }
}
