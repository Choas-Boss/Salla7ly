package sal7ly.ui.screens;

import sal7ly.api.OfferDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;

import javax.swing.JLabel;
import java.awt.Color;
import java.util.Locale;

/** Confirms an offer on a full screen; with accepted = true it shows the success state. */
public class AcceptOfferScreen extends BaseScreen {

    public AcceptOfferScreen(OfferDto offer, boolean accepted, Runnable primary, Runnable back) {
        breadcrumb("طلباتي", "قبول العرض");
        heading(accepted ? "تم قبول العرض" : "تأكيد قبول العرض",
                accepted ? "الفني اتبلغ، وتقدر تتابع الطلب من طلباتي."
                        : "راجع تفاصيل العرض قبل ما تأكد.");

        Card card = new Card();
        card.setBounds(Theme.px(400), Theme.px(248), Theme.px(640), Theme.px(400));
        add(card);

        String rating = offer.getAverageRating() > 0
                ? String.format(Locale.US, "التقييم %.1f من 5", offer.getAverageRating())
                : "فني جديد، لسه من غير تقييم";
        card.add(label(offer.getTechnicianName(), Theme.bold(26), Theme.INK, 40, 32, 560, 38, JLabel.RIGHT));
        card.add(label(rating, Theme.regular(14), Theme.MUTED, 40, 74, 560, 22, JLabel.RIGHT));

        row(card, "السعر", offer.getPrice().stripTrailingZeros().toPlainString() + " ج.م", 130);
        row(card, "الوصول خلال", offer.getEstimatedHours() + " ساعة", 178);
        String note = offer.getNote() == null || offer.getNote().isBlank() ? "مفيش" : offer.getNote();
        row(card, "ملاحظة الفني", note, 226);

        if (accepted) {
            card.add(label("✔ العرض اتقبل بنجاح", Theme.bold(18), new Color(0x1F8A5B),
                    40, 278, 560, 28, JLabel.RIGHT));
        }

        FlatButton main = new FlatButton(accepted ? "رجوع لطلباتي" : "تأكيد القبول",
                FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        main.setBounds(Theme.px(400), Theme.px(324), Theme.px(200), Theme.px(48));
        main.addActionListener(e -> {
            main.setEnabled(false);
            primary.run();
        });
        card.add(main);

        if (!accepted) {
            FlatButton cancel = new FlatButton("رجوع للعروض", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
            cancel.setBounds(Theme.px(210), Theme.px(324), Theme.px(180), Theme.px(48));
            cancel.addActionListener(e -> back.run());
            card.add(cancel);
        }
    }

    private void row(Card card, String name, String value, int y) {
        card.add(label(name, Theme.regular(15), Theme.MUTED, 400, y, 200, 26, JLabel.RIGHT));
        card.add(label(value, Theme.bold(16), Theme.NAVY, 40, y, 340, 26, JLabel.LEFT));
    }
}