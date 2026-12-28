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
import java.util.ArrayList;
import java.util.List;

/**
 * "شغلي — الشغلانات اللي اتقبلت"
 */
public class JobsScreen extends BaseScreen {

    public interface Actions {
        void openJob(String title);

        default void openJobById(long requestId) { }

        void filter(int index);

        void openEarnings();
    }

    /** Kept for compatibility with the UI self-test. */
    static final String[][] JOBS = {};

    private final Actions actions;
    private final List<String[]> rows;
    private Card list;

    /** Compatibility constructor for the UI self-test. */
    public JobsScreen(Actions actions) {
        this(List.of(), actions);
    }

    /** rows: each item is {requestId, title, meta, amount, stateArabic} */
    public JobsScreen(List<String[]> rows, Actions actions) {
        this.actions = actions;
        this.rows = rows == null ? new ArrayList<>() : rows;

        breadcrumb("\u0644\u0648\u062d\u0629 \u0627\u0644\u0641\u0646\u064a", "\u0634\u063a\u0644\u064a");
        heading("\u0634\u063a\u0644\u064a", "\u0627\u0644\u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0627\u0644\u0644\u064a \u0627\u062a\u0642\u0628\u0644\u062a \u0639\u0646\u062f\u0643\u060c \u0648\u062d\u0627\u0644\u062a\u0647\u0627 \u062f\u0644\u0648\u0642\u062a\u064a.");

        stat(0, String.valueOf(countState("\u062c\u0627\u0631\u064a")), "\u0634\u063a\u0644 \u062c\u0627\u0631\u064a", "\u0645\u0641\u062a\u0648\u062d \u0639\u0646\u062f \u0627\u0644\u0639\u0645\u064a\u0644", Theme.NAVY);
        stat(1, String.valueOf(countState("\u062c\u0627\u064a")), "\u0634\u063a\u0644 \u062c\u0627\u064a", "\u0645\u062a\u062d\u062f\u062f \u0644\u0647 \u0645\u064a\u0639\u0627\u062f", Theme.WARNING);
        stat(2, String.valueOf(countState("\u0645\u0643\u062a\u0645\u0644")), "\u0645\u0643\u062a\u0645\u0644", "\u0625\u062c\u0645\u0627\u0644\u064a \u0627\u0644\u0634\u063a\u0644 \u0627\u0644\u0644\u064a \u062e\u0644\u0635", Theme.SUCCESS);

        FlatButton money = new FlatButton("\u0627\u0644\u0623\u0631\u0628\u0627\u062d", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        money.setBounds(Theme.px(MARGIN), Theme.px(380), Theme.px(140), Theme.px(38));
        money.addActionListener(e -> {
            if (actions != null) {
                actions.openEarnings();
            }
        });
        add(money);

        Tabs tabs = new Tabs(new String[]{"\u0627\u0644\u0643\u0644", "\u0627\u0644\u062c\u0627\u0631\u064a\u0629", "\u0627\u0644\u062c\u0627\u064a\u0629", "\u0627\u0644\u0645\u0643\u062a\u0645\u0644\u0629"}, 0, index -> {
            if (this.actions != null) {
                this.actions.filter(index);
            }
            rebuild(index);
        });
        tabs.setBounds(Theme.px(MARGIN + 156), Theme.px(380), Theme.px(CONTENT_W - 156), Theme.px(38));
        add(tabs);

        rebuild(0);
    }

    private int countState(String state) {
        int count = 0;
        for (String[] row : rows) {
            if (state.equals(row[4])) count++;
        }
        return count;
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
        for (String[] job : rows) {
            if (!matches(filter, job[4])) {
                continue;
            }
            addRow(job, y);
            y += 78;
        }
        if (y == 0) {
            list.setBounds(Theme.px(MARGIN), Theme.px(440), Theme.px(CONTENT_W), Theme.px(96));
            list.add(label(
                    "\u0644\u0627 \u062a\u0648\u062c\u062f \u0634\u063a\u0644\u0627\u0646\u0627\u062a \u0641\u064a \u0647\u0630\u0627 \u0627\u0644\u0642\u0633\u0645 \u062d\u0627\u0644\u064a\u064b\u0627.",
                    Theme.regular(15), Theme.MUTED, 20, 34, CONTENT_W - 40, 28, JLabel.CENTER
            ));
        } else {
            list.setBounds(Theme.px(MARGIN), Theme.px(440), Theme.px(CONTENT_W), Theme.px(y + 8));
        }
        add(list);
        revalidate();
        repaint();
    }

    private boolean matches(int filter, String state) {
        return switch (filter) {
            case 1 -> "\u062c\u0627\u0631\u064a".equals(state);
            case 2 -> "\u062c\u0627\u064a".equals(state);
            case 3 -> "\u0645\u0643\u062a\u0645\u0644".equals(state);
            default -> true;
        };
    }

    private void addRow(String[] job, int y) {
        final String title = job[1];
        long parsedId = -1L;
        try {
            parsedId = Long.parseLong(job[0]);
        } catch (NumberFormatException ignored) { }
        final long jobId = parsedId;

        Runnable openAction = () -> {
            if (actions == null) return;
            if (jobId > 0) actions.openJobById(jobId);
            else actions.openJob(title);
        };

        ListRow row = new ListRow(title, job[2], null, Theme.MUTED, true);
        row.setBounds(0, Theme.px(y), Theme.px(CONTENT_W), Theme.px(78));
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openAction.run();
            }
        });
        list.add(row);

        Color bg = Theme.CHIP, fg = Theme.NAVY;
        if ("\u0645\u0643\u062a\u0645\u0644".equals(job[4])) {
            bg = new Color(0xE8F7F0);
            fg = Theme.SUCCESS;
        } else if ("\u062c\u0627\u064a".equals(job[4])) {
            bg = new Color(0xFFF5E6);
            fg = Theme.WARNING;
        }
        Pill pill = new Pill(job[4], bg, fg, Theme.R_CHIP, 12f, false);
        int pw = (int) Ui.width(job[4], Theme.medium(12), true) + Theme.px(28);
        pill.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18) + Theme.px(140) + Theme.px(18),
                Theme.px(y + 26), pw, Theme.px(26));
        list.add(pill);

        JLabel amount = new JLabel(job[3]);
        amount.setFont(Theme.bold(16));
        amount.setForeground(Theme.NAVY);
        amount.setHorizontalAlignment(JLabel.RIGHT);
        amount.setBounds(Theme.px(24) + Theme.px(96) + Theme.px(18), Theme.px(y + 28),
                Theme.px(140), Theme.px(24));
        list.add(amount);

        FlatButton open = new FlatButton("\u062a\u0641\u0627\u0635\u064a\u0644", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        open.setBounds(Theme.px(24), Theme.px(y + 21), Theme.px(96), Theme.px(38));
        open.addActionListener(e -> openAction.run());
        list.add(open);
    }
}