package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.ListRow;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StatCard;
import sal7ly.ui.components.Tabs;

import javax.swing.JLabel;
import java.awt.Color;

/**
 * "شغلي — الشغلانات اللي اتقبلت" (added screen).
 *
 * The jobs the technician won: the ones running now, the ones booked for later,
 * and the ones already finished. Every row opens the job.
 */
public class JobsScreen extends BaseScreen {

    public interface Actions {
        void openJob(String title);

        void filter(int index);

        void openEarnings();
    }

    /** service, client + address + time, amount, state */
    static final String[][] JOBS = {
            {"تركيب سخان غاز", "العميل: منى سعيد · منوف · النهاردة 5:00 م", "640 ج.م", "جاري"},
            {"تغيير محبس الغسالة", "العميل: هشام فتحي · مدينة السادات · بكرة 11:00 ص", "195 ج.م", "جاي"},
            {"صيانة طلمبة مياه", "العميل: سارة محمود · سرس الليان · 26 ديسمبر 2:00 م", "420 ج.م", "جاي"},
            {"تسليك بالوعة الحمام", "العميل: أحمد عبد الله · مدينة السادات · 23 ديسمبر", "150 ج.م", "مكتمل"},
            {"كشف تسريب في الحمام", "العميل: نهى رمضان · مدينة السادات · 22 ديسمبر", "120 ج.م", "مكتمل"},
    };

    private final Actions actions;
    private Card list;

    public JobsScreen(Actions actions) {
        this.actions = actions;

        breadcrumb("لوحة الفني", "شغلي");
        heading("شغلي", "الشغلانات اللي اتقبلت عندك، وحالتها دلوقتي.");

        stat(0, "1", "شغل جاري", "مفتوح عند العميل", Theme.NAVY);
        stat(1, "2", "شغل جاي", "متحدد له ميعاد", Theme.WARNING);
        stat(2, "14", "مكتمل الشهر ده", "جاهز للتقييم", Theme.SUCCESS);

        FlatButton money = new FlatButton("الأرباح", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        money.setBounds(Theme.px(MARGIN + CONTENT_W - 150), Theme.px(380), Theme.px(150), Theme.px(38));
        money.addActionListener(e -> {
            if (actions != null) {
                actions.openEarnings();
            }
        });
        add(money);

        Tabs tabs = new Tabs(new String[]{"الكل", "الجارية", "الجاية", "المكتملة"}, 0, index -> {
            if (this.actions != null) {
                this.actions.filter(index);
            }
            rebuild(index);
        });
        tabs.setBounds(Theme.px(MARGIN), Theme.px(380), Theme.px(CONTENT_W), Theme.px(38));
        add(tabs);

        rebuild(0);
    }

    private void stat(int i, String value, String label, String note, Color accent) {
        StatCard c = new StatCard(value, label, note, accent);
        int w = 392, gap = 20;
        c.setBounds(Theme.px(MARGIN + (2 - i) * (w + gap)), Theme.px(232), Theme.px(w), Theme.px(120));
        add(c);
    }

    private void rebuild(int filter) {
        if (list != null) {
            remove(list);
        }
        list = new Card();
        int y = 0;
        for (String[] job : JOBS) {
            if (!matches(filter, job[3])) {
                continue;
            }
            addRow(job, y);
            y += 78;
        }
        list.setBounds(Theme.px(MARGIN), Theme.px(440), Theme.px(CONTENT_W), Theme.px(Math.max(1, y) + 8));
        add(list);
        revalidate();
        repaint();
    }

    private boolean matches(int filter, String state) {
        switch (filter) {
            case 1: return "جاري".equals(state);
            case 2: return "جاي".equals(state);
            case 3: return "مكتمل".equals(state);
            default: return true;
        }
    }

    private void addRow(String[] job, int y) {
        final String title = job[0];
        ListRow row = new ListRow(title, job[1], null, Theme.MUTED, true);
        row.setBounds(0, Theme.px(y), Theme.px(CONTENT_W), Theme.px(78));
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (actions != null) {
                    actions.openJob(title);
                }
            }
        });
        list.add(row);

        Color bg = Theme.CHIP, fg = Theme.NAVY;
        if ("مكتمل".equals(job[3])) {
            bg = new Color(0xE8F7F0);
            fg = Theme.SUCCESS;
        } else if ("جاي".equals(job[3])) {
            bg = new Color(0xFFF5E6);
            fg = Theme.WARNING;
        }
        Pill pill = new Pill(job[3], bg, fg, Theme.R_CHIP, 12f, false);
        int pw = (int) Ui.width(job[3], Theme.medium(12), true) + Theme.px(28);
        pill.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18) + Theme.px(140) + Theme.px(18),
                Theme.px(y + 26), pw, Theme.px(26));
        list.add(pill);

        JLabel amount = new JLabel(job[2]);
        amount.setFont(Theme.bold(16));
        amount.setForeground(Theme.NAVY);
        amount.setHorizontalAlignment(JLabel.RIGHT);
        amount.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18), Theme.px(y + 28),
                Theme.px(140), Theme.px(24));
        list.add(amount);

        FlatButton open = new FlatButton("تفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        open.setBounds(Theme.px(24), Theme.px(y + 21), Theme.px(96), Theme.px(38));
        open.addActionListener(e -> {
            if (actions != null) {
                actions.openJob(title);
            }
        });
        list.add(open);
    }
}
