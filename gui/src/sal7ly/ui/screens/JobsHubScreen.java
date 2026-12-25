package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StatCard;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * "13 · /pro/jobs — لوحة الفني: عروضي وشغلي والأرباح"
 * The one page that ties the three together: what the month brought in, what is
 * running now, and what is still waiting on a client.
 */
public class JobsHubScreen extends BaseScreen {

    public interface Actions {
        void openOffers();

        void openJobs();

        void openEarnings();
    }

    private static final String[][] WORK = {
            {"مقبول|#ECFDF3|#1F8A5B", "تسريب مياه تحت حوض المطبخ", "سكانة: مدينة السادات، المنطقة الرابعة"},
            {"مستنية رد|#E8F2FE|#002664", "تسريب مياه شديد من محبس الغسالة", "عرض خياري: مدينة السادات"},
    };

    public JobsHubScreen(Actions actions) {
        breadcrumb("لوحة الفني", "شغلي والأرباح");
        banner("لوحة الفني", "عروضي وشغلي والأرباح", "تابع حالة عروضك، وأرباح الشهر، والشغل اللي ماشي في مكان واحد.",
                "4,850 ج.م", "أرباح الشهر");

        sectionTitle("متابعة الشغل", "نظرة سريعة على العروض والشغلانات الحالية.", 360);

        StatCard running = new StatCard("2", "شغل حالي", "شغلانات ماشية دلوقتي", Theme.NAVY);
        running.setBounds(Theme.px(728), Theme.px(408), Theme.px(288), Theme.px(116));
        add(running);

        StatCard waiting = new StatCard("3", "عروض مستنية رد", "مستنية رد العميل", Theme.WARNING);
        waiting.setBounds(Theme.px(1040), Theme.px(408), Theme.px(288), Theme.px(116));
        add(waiting);

        for (int i = 0; i < WORK.length; i++) {
            String[] chip = WORK[i][0].split("\\|");
            Card card = new Card();
            card.setBounds(Theme.px(MARGIN + (i == 0 ? 0 : 628)), Theme.px(548), Theme.px(588), Theme.px(132));
            add(card);

            Pill pill = new Pill(chip[0], new Color(Integer.parseInt(chip[1].substring(1), 16)),
                    new Color(Integer.parseInt(chip[2].substring(1), 16)), Theme.R_CHIP, 12f, false);
            pill.setBounds(Theme.px(20), Theme.px(20), Theme.px(110), Theme.px(26));
            card.add(pill);

            card.add(label(WORK[i][1], Theme.bold(18), Theme.INK, 20, 54, 548, 26, JLabel.RIGHT));
            card.add(label(WORK[i][2], Theme.regular(12), Theme.MUTED, 20, 84, 548, 20, JLabel.RIGHT));
        }

        FlatButton offers = new FlatButton("عروضي", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        offers.setBounds(Theme.px(MARGIN), Theme.px(704), Theme.px(130), Theme.px(46));
        offers.addActionListener(e -> actions.openOffers());
        add(offers);

        FlatButton jobs = new FlatButton("الشغل الحالي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 14);
        jobs.setBounds(Theme.px(MARGIN + 146), Theme.px(704), Theme.px(150), Theme.px(46));
        jobs.addActionListener(e -> actions.openJobs());
        add(jobs);

        FlatButton earnings = new FlatButton("الأرباح", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        earnings.setBounds(Theme.px(MARGIN + 312), Theme.px(704), Theme.px(130), Theme.px(46));
        earnings.addActionListener(e -> actions.openEarnings());
        add(earnings);

        add(label("كل رقم هنا من الشغل المسجل على الجهاز، مفيش أي بيانات من سيرفر لسه.",
                Theme.regular(12), Theme.MUTED, MARGIN, 774, CONTENT_W, 20, JLabel.RIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        paintBanner(g2);
        paintBannerCounter(g2);
        g2.dispose();
    }
}
