package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.util.function.Consumer;

public class ClientConfirmJobScreen extends BaseScreen {

    private static final Color DONE_BG = new Color(0xECFDF3);
    private static final Color DONE_FG = new Color(0x1F8A5B);

    public ClientConfirmJobScreen(String title, String technicianName, String totalText,
                                  boolean alreadyCompleted, Consumer<JButton> onConfirm, Runnable back) {
        breadcrumb("الرئيسية", "إتمام الشغل");

        Card card = new Card();
        card.setBounds(Theme.px(410), Theme.px(190), Theme.px(620), Theme.px(290));
        add(card);

        Pill status = new Pill(alreadyCompleted ? "خلص" : "تم تأكيد الشغل؟",
                DONE_BG, DONE_FG, Theme.R_CHIP, 13f, false);
        status.setHorizontalAlignment(JLabel.CENTER);
        status.setBounds(Theme.px(24), Theme.px(24), Theme.px(572), Theme.px(32));
        card.add(status);

        card.add(label(title, Theme.bold(22), Theme.INK, 24, 72, 572, 34, JLabel.RIGHT));
        String tech = (technicianName == null || technicianName.isBlank()) ? "—" : technicianName;
        card.add(label("الفني: " + tech, Theme.regular(13), Theme.MUTED, 24, 110, 572, 22, JLabel.RIGHT));

        card.add(label("الإجمالي النهائي", Theme.bold(15), Theme.INK, 320, 158, 276, 26, JLabel.RIGHT));
        card.add(label(totalText, Theme.bold(18), Theme.NAVY, 24, 158, 260, 26, JLabel.LEFT));

        FlatButton confirm = new FlatButton(alreadyCompleted ? "قيّم الفني" : "أكّد إن الشغل خلص",
                FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        confirm.setBounds(Theme.px(24), Theme.px(210), Theme.px(572), Theme.px(48));
        confirm.addActionListener(e -> onConfirm.accept(confirm));
        card.add(confirm);

        FlatButton backBtn = new FlatButton("رجوع لطلباتي", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        backBtn.setBounds(Theme.px(640), Theme.px(506), Theme.px(160), Theme.px(44));
        backBtn.addActionListener(e -> back.run());
        add(backBtn);
    }
}