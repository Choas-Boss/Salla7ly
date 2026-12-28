package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;

import javax.swing.JLabel;
import java.awt.Color;

public class OfferSentScreen extends BaseScreen {

    public OfferSentScreen(String title, boolean emergency, Runnable back) {
        breadcrumb("لوحة الفني", emergency ? "عرض طوارئ" : "عرض سعر");
        heading(emergency ? "اتبعت عرض الطوارئ" : "اتبعت عرضك", "تابع حالة العرض من لوحة الفني.");

        Card card = new Card();
        card.setBounds(Theme.px(380), Theme.px(248), Theme.px(680), Theme.px(220));
        add(card);

        card.add(label("✔ تم الإرسال", Theme.bold(14), new Color(0x1F8A5B), 40, 24, 600, 24, JLabel.RIGHT));
        card.add(label(title, Theme.bold(20), Theme.INK, 40, 60, 600, 30, JLabel.RIGHT));
        card.add(label("العرض مستني رد العميل. لو اختار عرضك، الطلب هيظهر في الشغل الحالي.",
                Theme.regular(14), Theme.MUTED, 40, 98, 600, 24, JLabel.RIGHT));

        FlatButton done = new FlatButton("رجوع للطلبات", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        done.setBounds(Theme.px(460), Theme.px(148), Theme.px(180), Theme.px(48));
        done.addActionListener(e -> back.run());
        card.add(done);
    }
}
