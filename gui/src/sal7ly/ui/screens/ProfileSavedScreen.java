package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ProfileSavedScreen extends JPanel {
    public ProfileSavedScreen(Runnable toProfile, Runnable toHome) {
        setLayout(null);
        setOpaque(false);

        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(190), Theme.px(840), Theme.px(380));
        add(card);

        card.add(ScreenKit.label("✔", Theme.bold(64), Theme.SUCCESS, 40, 50, 760, 90, JLabel.CENTER));
        card.add(ScreenKit.label("تم حفظ التعديلات", Theme.bold(28), Theme.INK, 40, 150, 760, 44, JLabel.CENTER));
        card.add(ScreenKit.label("تم حفظ الملف الشخصي والتغطية.", Theme.regular(16), Theme.MUTED, 40, 204, 760, 28, JLabel.CENTER));

        FlatButton profile = new FlatButton("رجوع لحسابي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        profile.setBounds(Theme.px(220), Theme.px(282), Theme.px(190), Theme.px(48));
        profile.addActionListener(e -> toProfile.run());
        card.add(profile);

        FlatButton home = new FlatButton("الرئيسية", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        home.setBounds(Theme.px(430), Theme.px(282), Theme.px(190), Theme.px(48));
        home.addActionListener(e -> toHome.run());
        card.add(home);
    }
}