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
import java.util.List;

/**
 * "13 · /pro/jobs — لوحة الفني: عروضي وشغلي والأرباح"
 */
public class JobsHubScreen extends BaseScreen {

    public interface Actions {
        void openOffers();

        void openJobs();

        void openEarnings();
    }

    /** Compatibility constructor for the UI self-test. */
    public JobsHubScreen(Actions actions) {
        this("0 \u062c.\u0645", 0, 0, List.of(), actions);
    }

    /** cards: each item is {statusLabel, bgHex, fgHex, title, subtitle} */
    public JobsHubScreen(
            String monthEarnings,
            int activeJobsCount,
            int pendingOffersCount,
            List<String[]> cards,
            Actions actions
    ) {
        breadcrumb("\u0644\u0648\u062d\u0629 \u0627\u0644\u0641\u0646\u064a", "\u0634\u063a\u0644\u064a \u0648\u0627\u0644\u0623\u0631\u0628\u0627\u062d");
        banner(
                "\u0644\u0648\u062d\u0629 \u0627\u0644\u0641\u0646\u064a",
                "\u0639\u0631\u0648\u0636\u064a \u0648\u0634\u063a\u0644\u064a \u0648\u0627\u0644\u0623\u0631\u0628\u0627\u062d",
                "\u062a\u0627\u0628\u0639 \u062d\u0627\u0644\u0629 \u0639\u0631\u0648\u0636\u0643\u060c \u0648\u0623\u0631\u0628\u0627\u062d \u0627\u0644\u0634\u0647\u0631\u060c \u0648\u0627\u0644\u0634\u063a\u0644 \u0627\u0644\u0644\u064a \u0645\u0627\u0634\u064a \u0641\u064a \u0645\u0643\u0627\u0646 \u0648\u0627\u062d\u062f.",
                monthEarnings,
                "\u0623\u0631\u0628\u0627\u062d \u0627\u0644\u0634\u0647\u0631"
        );

        sectionTitle(
                "\u0645\u062a\u0627\u0628\u0639\u0629 \u0627\u0644\u0634\u063a\u0644",
                "\u0646\u0638\u0631\u0629 \u0633\u0631\u064a\u0639\u0629 \u0639\u0644\u0649 \u0627\u0644\u0639\u0631\u0648\u0636 \u0648\u0627\u0644\u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0627\u0644\u062d\u0627\u0644\u064a\u0629.",
                360
        );

        StatCard running = new StatCard(
                String.valueOf(activeJobsCount),
                "\u0634\u063a\u0644 \u062d\u0627\u0644\u064a",
                "\u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0645\u0627\u0634\u064a\u0629 \u062f\u0644\u0648\u0642\u062a\u064a",
                Theme.NAVY
        );
        running.setBounds(Theme.px(728), Theme.px(408), Theme.px(288), Theme.px(116));
        add(running);

        StatCard waiting = new StatCard(
                String.valueOf(pendingOffersCount),
                "\u0639\u0631\u0648\u0636 \u0645\u0633\u062a\u0646\u064a\u0629 \u0631\u062f",
                "\u0645\u0633\u062a\u0646\u064a\u0629 \u0631\u062f \u0627\u0644\u0639\u0645\u064a\u0644",
                Theme.WARNING
        );
        waiting.setBounds(Theme.px(1040), Theme.px(408), Theme.px(288), Theme.px(116));
        add(waiting);

        if (cards == null || cards.isEmpty()) {
            Card empty = new Card();
            empty.setBounds(Theme.px(MARGIN), Theme.px(548), Theme.px(CONTENT_W), Theme.px(132));
            empty.add(label(
                    "\u0644\u0627 \u062a\u0648\u062c\u062f \u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0623\u0648 \u0639\u0631\u0648\u0636 \u062d\u0627\u0644\u064a\u0629 \u0628\u0639\u062f.",
                    Theme.regular(15), Theme.MUTED, 20, 52, CONTENT_W - 40, 28, JLabel.CENTER
            ));
            add(empty);
        } else {
            int limit = Math.min(2, cards.size());
            for (int i = 0; i < limit; i++) {
                String[] item = cards.get(i);
                int w = limit == 1 ? CONTENT_W : 588;
                int x = MARGIN + (i == 0 ? 0 : 628);
                Card card = new Card();
                card.setBounds(Theme.px(x), Theme.px(548), Theme.px(w), Theme.px(132));
                add(card);

                Pill pill = new Pill(
                        item[0],
                        new Color(Integer.parseInt(item[1].substring(1), 16)),
                        new Color(Integer.parseInt(item[2].substring(1), 16)),
                        Theme.R_CHIP,
                        12f,
                        false
                );
                pill.setBounds(Theme.px(20), Theme.px(20), Theme.px(120), Theme.px(26));
                card.add(pill);

                card.add(label(item[3], Theme.bold(18), Theme.INK, 20, 54, w - 40, 26, JLabel.RIGHT));
                card.add(label(item[4], Theme.regular(12), Theme.MUTED, 20, 84, w - 40, 20, JLabel.RIGHT));
            }
        }

        FlatButton offers = new FlatButton("\u0639\u0631\u0648\u0636\u064a", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        offers.setBounds(Theme.px(MARGIN), Theme.px(704), Theme.px(130), Theme.px(46));
        offers.addActionListener(e -> {
            if (actions != null) actions.openOffers();
        });
        add(offers);

        FlatButton jobs = new FlatButton("\u0627\u0644\u0634\u063a\u0644 \u0627\u0644\u062d\u0627\u0644\u064a", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 14);
        jobs.setBounds(Theme.px(MARGIN + 146), Theme.px(704), Theme.px(150), Theme.px(46));
        jobs.addActionListener(e -> {
            if (actions != null) actions.openJobs();
        });
        add(jobs);

        FlatButton earnings = new FlatButton("\u0627\u0644\u0623\u0631\u0628\u0627\u062d", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        earnings.setBounds(Theme.px(MARGIN + 312), Theme.px(704), Theme.px(130), Theme.px(46));
        earnings.addActionListener(e -> {
            if (actions != null) actions.openEarnings();
        });
        add(earnings);

        add(label(
                "\u0627\u0644\u0623\u0631\u0642\u0627\u0645 \u0645\u062d\u0633\u0648\u0628\u0629 \u0645\u0646 \u0628\u064a\u0627\u0646\u0627\u062a \u0627\u0644\u0633\u064a\u0631\u0641\u0631 (\u0627\u0644\u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0648\u0627\u0644\u0639\u0631\u0648\u0636).",
                Theme.regular(12), Theme.MUTED, MARGIN, 774, CONTENT_W, 20, JLabel.RIGHT
        ));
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