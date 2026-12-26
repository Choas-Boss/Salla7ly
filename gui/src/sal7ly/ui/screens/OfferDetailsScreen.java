package sal7ly.ui.screens;

import sal7ly.api.MyOfferDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.Timeline;

import java.awt.Color;

/**
 * "عرضي — تفاصيل العرض" (added screen).
 *
 * One of the technician's own offers, from the row GET /api/offers/mine returns: what
 * was quoted, when it went out and where it stands. The technician can pull it back
 * while it is still Pending; editing has no endpoint yet.
 */
public class OfferDetailsScreen extends BaseScreen {

    public interface Actions {
        void edit(MyOfferDto offer);

        boolean confirmWithdraw(MyOfferDto offer);

        void withdraw(MyOfferDto offer);

        void back();
    }

    private final Actions actions;
    private final MyOfferDto offer;

    public OfferDetailsScreen(MyOfferDto offer, Actions actions) {
        this.offer = offer;
        this.actions = actions;

        String title = offer.requestTitle() == null || offer.requestTitle().isBlank()
                ? "طلب #" + offer.requestId()
                : offer.requestTitle();

        breadcrumb("عروضي", "تفاصيل العرض");
        heading("عرضك على «" + title + "»", "ده اللي بعته للعميل، وحالة العرض دلوقتي.");

        String[][] rows = {
                {"السعر", money()},
                {"تاريخ الإرسال", offer.sentAt() == null || offer.sentAt().isBlank() ? "—" : offer.sentAt()},
                {"رقم العرض", "#" + offer.id()},
        };

        // ---- what was quoted (right column) ----
        Card details = new Card();
        details.setBounds(Theme.px(568), Theme.px(232), Theme.px(760), Theme.px(420));
        add(details);
        details.add(text("تفاصيل العرض", 24, 22, 400, 30, Theme.bold(20), Theme.INK));
        for (int i = 0; i < rows.length; i++) {
            ListRow row = new ListRow(rows[i][0], null, rows[i][1], Theme.INK, i < rows.length - 1, true);
            row.setBounds(0, Theme.px(64 + i * 70), Theme.px(760), Theme.px(70));
            details.add(row);
        }

        // ---- where it stands (left column) ----
        Card state = new Card();
        // نفس ارتفاع كارت التفاصيل، فالقاعين على خط واحد
        state.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(436), Theme.px(420));
        add(state);
        state.add(text("حالة العرض", 24, 22, 300, 30, Theme.bold(20), Theme.INK));

        Color bg = Theme.CHIP, fg = Theme.NAVY;
        if ("Accepted".equals(offer.status())) {
            bg = new Color(0xE8F7F0);
            fg = Theme.SUCCESS;
        } else if ("Rejected".equals(offer.status()) || "Withdrawn".equals(offer.status())) {
            bg = Theme.EMERGENCY_BG;
            fg = Theme.EMERGENCY;
        }
        String stateText = OffersScreen.statusArabic(offer.status());
        Pill pill = new Pill(stateText, bg, fg, Theme.R_CHIP, 12f, false);
        pill.setBounds(Theme.px(24), Theme.px(64), Theme.px(Math.max(74, (int) sal7ly.ui.Ui.width(stateText, Theme.medium(12), true) + 24)),
                Theme.px(26));
        state.add(pill);

        Timeline timeline = new Timeline(new String[]{"اتبعت للعميل", stateText}, 1);
        timeline.setBounds(0, Theme.px(104), Theme.px(436), Theme.px(180));
        state.add(timeline);

        boolean pending = "Pending".equals(offer.status());

        FlatButton edit = new FlatButton("عدّل العرض", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        edit.setBounds(Theme.px(MARGIN), Theme.px(676), Theme.px(200), Theme.px(48));
        edit.setEnabled(pending);
        edit.addActionListener(e -> {
            if (actions != null) {
                actions.edit(offer);
            }
        });
        add(edit);

        FlatButton pull = new FlatButton("اسحب العرض", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        pull.setBounds(Theme.px(MARGIN + 216), Theme.px(676), Theme.px(200), Theme.px(48));
        pull.setEnabled(pending);
        pull.addActionListener(e -> {
            if (actions != null && actions.confirmWithdraw(offer)) {
                actions.withdraw(offer);
            }
        });
        add(pull);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.GHOST, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(MARGIN), Theme.px(736), Theme.px(120), Theme.px(44));
        back.addActionListener(e -> {
            if (actions != null) {
                actions.back();
            }
        });
        add(back);

        add(label("سحب العرض مش بيأثر على تقييمك، بس العميل مش هيشوفه تاني.",
                Theme.regular(13), Theme.MUTED, 568, 700, 760, 24, javax.swing.JLabel.RIGHT));
    }

    private String money() {
        return offer.price() == null ? "—" : offer.price().stripTrailingZeros().toPlainString() + " ج.م";
    }

    private javax.swing.JLabel text(String s, int x, int y, int w, int h, java.awt.Font f, Color c) {
        return label(s, f, c, x, y, w, h, javax.swing.JLabel.RIGHT);
    }
}
