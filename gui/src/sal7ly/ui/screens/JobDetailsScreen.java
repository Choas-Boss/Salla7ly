package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.Timeline;

import javax.swing.JOptionPane;
import java.awt.Color;

/**
 * "شغلي — تفاصيل الشغل" (added screen).
 *
 * One accepted job: what was agreed, who the client is, and how far the job has
 * got. The two buttons move the job along; nothing is written to a server.
 */
public class JobDetailsScreen extends BaseScreen {

    public interface Actions {
        void start(String title);

        void finish(String title);

        void back();
    }

    private final Actions actions;
    private final String title;
    private String state;

    /** The five frames the job goes through, in the order the Figma file shows them. */
    static final String[] STAGE_CHIP = {"الحجز متأكد", "في الطريق", "الشغل جاري", "في انتظار تأكيد العميل", "الشغل خلص"};
    static final String[] STAGE_BUTTON = {"أنا في الطريق", "ابدأ الشغل", "خلّص الشغل", "استنى تأكيد العميل", "الشغل اتسجل"};

    private static final String[][] DETAILS = {
            {"الخدمة", "سباكة · تركيب سخان غاز"},
            {"العنوان", "شارع الجيش، مدينة السادات، المنوفية"},
            {"الميعاد", "النهاردة · 5:00 م"},
            {"رقم الحجز", "BK-1042"},
            {"السعر المتفق عليه", "640 ج.م"},
            {"طريقة الدفع", "كاش بعد إتمام الشغل"},
    };

    public JobDetailsScreen(String title, boolean started, Actions actions) {
        this(title, started ? 2 : 0, actions);
    }

    /** @param stage 0 confirmed, 1 on the way, 2 in progress, 3 waiting for the client, 4 done */
    public JobDetailsScreen(String title, int stage, Actions actions) {
        this.title = title;
        this.actions = actions;
        int s = Math.max(0, Math.min(4, stage));
        this.state = STAGE_CHIP[s];

        breadcrumb("شغلي", "تفاصيل الشغل");
        heading(title, "العميل: منى سعيد · منوف · النهاردة 5:00 م");

        Card details = new Card();
        details.setBounds(Theme.px(568), Theme.px(232), Theme.px(760), Theme.px(420));
        add(details);
        details.add(label("تفاصيل الشغل", Theme.bold(20), Theme.INK, 736, 22, 400, 30, javax.swing.JLabel.RIGHT));
        for (int i = 0; i < DETAILS.length; i++) {
            ListRow row = new ListRow(DETAILS[i][0], null, DETAILS[i][1], Theme.INK,
                    i < DETAILS.length - 1, true);
            row.setBounds(0, Theme.px(64 + i * 58), Theme.px(760), Theme.px(58));
            details.add(row);
        }

        Card client = new Card();
        client.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(436), Theme.px(240));
        add(client);
        client.add(label("العميل", Theme.bold(20), Theme.INK, 24, 22, 388, 30, javax.swing.JLabel.RIGHT));
        client.add(label("منى سعيد", Theme.medium(17), Theme.INK, 24, 68, 388, 26, javax.swing.JLabel.RIGHT));
        client.add(label("0100 123 4567", Theme.regular(14), Theme.MUTED, 24, 100, 388, 22,
                javax.swing.JLabel.RIGHT));
        client.add(label("مدينة منوف · 9.4 كم منك", Theme.regular(13), Theme.MUTED, 24, 126, 388, 22,
                javax.swing.JLabel.RIGHT));

        FlatButton call = new FlatButton("اتصل بالعميل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        call.setBounds(Theme.px(24), Theme.px(170), Theme.px(180), Theme.px(44));
        call.addActionListener(e -> sal7ly.ui.components.AppDialog.showMessageDialog(this,
                "الرقم ظاهر في الكارت. الاتصال نفسه مش مربوط بتطبيق المكالمات لسه.",
                "اتصال", JOptionPane.INFORMATION_MESSAGE));
        client.add(call);

        Card status = new Card();
        status.setBounds(Theme.px(MARGIN), Theme.px(492), Theme.px(436), Theme.px(266));
        add(status);
        status.add(label("حالة الشغل", Theme.bold(20), Theme.INK, 412, 22, 300, 30, javax.swing.JLabel.RIGHT));
        Pill pill = new Pill(state, s >= 4 ? new Color(0xECFDF3) : Theme.CHIP,
                s >= 4 ? new Color(0x1F8A5B) : Theme.NAVY, Theme.R_CHIP, 12f, false);
        pill.setBounds(Theme.px(24), Theme.px(28), Theme.px(150), Theme.px(26));
        status.add(pill);
        Timeline timeline = new Timeline(new String[]{"الحجز اتأكد", "في الطريق", "الشغل جاري",
                "في انتظار تأكيد العميل", "الشغل خلص"}, s, 40);
        timeline.setBounds(0, Theme.px(52), Theme.px(436), Theme.px(210));
        status.add(timeline);

        FlatButton primary = new FlatButton(STAGE_BUTTON[s], FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        primary.setBounds(Theme.px(568), Theme.px(676), Theme.px(230), Theme.px(50));
        primary.addActionListener(e -> {
            if (actions == null) {
                return;
            }
            if (s <= 1) {
                actions.start(title);
            } else {
                actions.finish(title);
            }
        });
        add(primary);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.GHOST, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(568), Theme.px(738), Theme.px(120), Theme.px(44));
        back.addActionListener(e -> {
            if (actions != null) {
                actions.back();
            }
        });
        add(back);

        add(label("الشغل والفلوس مبيتحركوش غير لما العميل يأكد الاستلام.",
                Theme.regular(13), Theme.MUTED, 1328, 686, 760, 24, javax.swing.JLabel.RIGHT));
    }
}
