package sal7ly.ui.screens;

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
 * "16 · /states/not-verified — لسا غير موثّق"
 * The state the technician's account sits in until the documents are approved.
 */
public class NotVerifiedScreen extends BaseScreen {

    public interface Actions {
        void completeVerification();

        void back();
    }

    public NotVerifiedScreen(Actions actions) {
        breadcrumb("حسابي", "حالة التوثيق");
        heading("حسابك لسا غير موثّق", "الحساب شغال، بس علامة التوثيق بتفرق في العروض اللي بتبعتها.");

        Card card = new Card(new Color(0xFFFAEB), new Color(0xF7DFA6), Theme.R_CARD);
        card.setBounds(Theme.px(MARGIN), Theme.px(248), Theme.px(CONTENT_W), Theme.px(180));
        add(card);

        Pill chip = new Pill("لسا غير موثّق", new Color(0xFEF0C7), new Color(0x9A5B00), 13f, 12f, true);
        chip.setBounds(Theme.px(24), Theme.px(24), Theme.px(130), Theme.px(28));
        card.add(chip);

        card.add(label("لما توثّق حسابك، كل العروض هتظهر باسمك الحقيقي.",
                Theme.bold(22), Theme.INK, 40, 24, 900, 32, JLabel.RIGHT));
        card.add(label("العملاء بيدوروا على الفني الموثّق الأول، والطلبات اللي فيها دفع أونلاين مش بتوصل غير للموثّقين.",
                Theme.regular(13), Theme.MUTED, 40, 66, 900, 22, JLabel.RIGHT));

        FlatButton complete = new FlatButton("كمّل التوثيق", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        complete.setBounds(Theme.px(40), Theme.px(110), Theme.px(150), Theme.px(48));
        complete.addActionListener(e -> actions.completeVerification());
        card.add(complete);

        FlatButton back = new FlatButton("رجوع للرئيسية", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(210), Theme.px(110), Theme.px(150), Theme.px(48));
        back.addActionListener(e -> actions.back());
        card.add(back);

        add(label("التوثيق بياخد خطوتين: بياناتك الأساسية، وبعدها المستندات. عادةً المراجعة بتخلص في 24 ساعة.",
                Theme.regular(12), Theme.MUTED, MARGIN, 450, CONTENT_W, 20, JLabel.RIGHT));
    }
}
