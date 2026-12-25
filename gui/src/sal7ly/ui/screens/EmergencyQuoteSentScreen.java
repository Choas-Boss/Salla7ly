package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import java.awt.Color;

/**
 * "P04 · Emergency quote sent — اتبعت عرض الطوارئ"
 * The confirmation after an emergency offer goes out: what was sent and what
 * happens next.
 */
public class EmergencyQuoteSentScreen extends BaseScreen {

    public interface Actions {
        void viewOffers();

        void backToRequests();
    }

    private static final String[][] SENT = {
            {"الطلب", "تسريب مياه شديد من محبس الغسالة"},
            {"السعر", "280 ج.م"},
            {"الوصول", "خلال 20 دقيقة"},
            {"الملاحظة", "هجيب معايا المحبس الاحتياطي"},
    };

    public EmergencyQuoteSentScreen(Actions actions) {
        breadcrumb("لوحة الفني", "طلبات الطوارئ");
        heading("اتبعت عرض الطوارئ", "العميل بيشوف عرضك دلوقتي. الطلبات الطارئة بترد بسرعة.");

        Card card = new Card();
        card.setBounds(Theme.px(MARGIN), Theme.px(248), Theme.px(CONTENT_W), Theme.px(396));
        add(card);

        Pill chip = new Pill("اتبعت", Theme.EMERGENCY_BG, Theme.EMERGENCY, 13f, 12f, true);
        chip.setBounds(Theme.px(24), Theme.px(24), Theme.px(92), Theme.px(28));
        card.add(chip);

        card.add(label("عرضك وصل للعميل", Theme.bold(22), Theme.INK, 40, 22, 900, 32, JLabel.RIGHT));

        for (int i = 0; i < SENT.length; i++) {
            ListRow row = new ListRow(SENT[i][0], null, SENT[i][1], Theme.INK, i < SENT.length - 1, true);
            row.setBounds(0, Theme.px(72 + i * 54), Theme.px(CONTENT_W), Theme.px(54));
            card.add(row);
        }

        FlatButton offers = new FlatButton("شوف عروضي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        offers.setBounds(Theme.px(40), Theme.px(320), Theme.px(160), Theme.px(48));
        offers.addActionListener(e -> actions.viewOffers());
        card.add(offers);

        FlatButton back = new FlatButton("ارجع للطلبات", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(212), Theme.px(320), Theme.px(160), Theme.px(48));
        back.addActionListener(e -> actions.backToRequests());
        card.add(back);

        add(label("لو العميل قبل، الحجز بيتحول لشغل في تاب الشغل الحالي، وهنبلغك على طول.",
                Theme.regular(12), Theme.MUTED, MARGIN, 664, CONTENT_W, 20, JLabel.RIGHT));
    }
}
