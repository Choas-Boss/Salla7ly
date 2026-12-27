package sal7ly.ui.screens;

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
 * One offer as the client sees it: what the technician quoted, and where the
 * offer stands. The technician can pull it back or change the numbers, which
 * opens the quote form again.
 */
public class OfferDetailsScreen extends BaseScreen {

    public interface Actions {
        void edit(String title);

        boolean confirmWithdraw(String title);

        void withdraw(String title);

        void back();
    }

    private static final String[][] DETAILS = {
            {"السعر", "280 ج.م"},
            {"وقت الوصول", "45 دقيقة"},
            {"الملاحظة", "السعر شامل المصنعية، والقطعة لو احتجت هتتحدد بعد المعاينة."},
            {"تاريخ الإرسال", "النهاردة · 2:40 م"},
            {"رقم العرض", "OF-2291"},
    };

    private final Actions actions;
    private final String title;

    public OfferDetailsScreen(String title, Actions actions) {
        this.title = title;
        this.actions = actions;

        breadcrumb("عروضي", "تفاصيل العرض");
        heading("عرضك على «" + title + "»", "ده اللي بعته للعميل، وحالة العرض دلوقتي.");

        // ---- what was quoted (right column) ----
        Card details = new Card();
        details.setBounds(Theme.px(568), Theme.px(232), Theme.px(760), Theme.px(420));
        add(details);
        details.add(text("تفاصيل العرض", 24, 22, 400, 30, Theme.bold(20), Theme.INK));
        for (int i = 0; i < DETAILS.length; i++) {
            ListRow row = new ListRow(DETAILS[i][0], null, DETAILS[i][1], Theme.INK, i < DETAILS.length - 1, true);
            row.setBounds(0, Theme.px(64 + i * 70), Theme.px(760), Theme.px(70));
            details.add(row);
        }

        // ---- where it stands (left column) ----
        Card state = new Card();
        state.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(436), Theme.px(300));
        add(state);
        state.add(text("حالة العرض", 24, 22, 300, 30, Theme.bold(20), Theme.INK));

        Pill pill = new Pill("مفتوح", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        pill.setBounds(Theme.px(24), Theme.px(64), Theme.px(74), Theme.px(26));
        state.add(pill);

        Timeline timeline = new Timeline(new String[]{
                "اتبعت للعميل", "العميل شاف العرض", "مستني قرار العميل"}, 2);
        timeline.setBounds(0, Theme.px(104), Theme.px(436), Theme.px(180));
        state.add(timeline);

        FlatButton edit = new FlatButton("عدّل العرض", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        edit.setBounds(Theme.px(MARGIN), Theme.px(556), Theme.px(200), Theme.px(48));
        edit.addActionListener(e -> {
            if (actions != null) {
                actions.edit(title);
            }
        });
        add(edit);

        FlatButton pull = new FlatButton("اسحب العرض", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        pull.setBounds(Theme.px(MARGIN + 216), Theme.px(556), Theme.px(200), Theme.px(48));
        pull.addActionListener(e -> {
            if (actions != null && actions.confirmWithdraw(title)) {
                actions.withdraw(title);
            }
        });
        add(pull);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.GHOST, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(MARGIN), Theme.px(616), Theme.px(120), Theme.px(44));
        back.addActionListener(e -> {
            if (actions != null) {
                actions.back();
            }
        });
        add(back);

        add(label("سحب العرض مش بيأثر على تقييمك، بس العميل مش هيشوفه تاني.",
                Theme.regular(13), Theme.MUTED, 1328, 668, 760, 24, javax.swing.JLabel.RIGHT));
    }

    private javax.swing.JLabel text(String s, int x, int y, int w, int h, java.awt.Font f, Color c) {
        return label(s, f, c, x, y, w, h, javax.swing.JLabel.RIGHT);
    }
}
