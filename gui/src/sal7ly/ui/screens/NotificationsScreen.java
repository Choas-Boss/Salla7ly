package sal7ly.ui.screens;

import sal7ly.api.NotificationDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;

import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * "الإشعارات" - what the bell in the top bar opens.
 *
 * The rows come from GET /api/notifications; unread ones carry a dot and darker text.
 * Opening one marks it read (POST /api/notifications/{id}/read) and goes to the screen
 * it is about. Built in one of three states by the caller, like RequestsScreen.
 */
public class NotificationsScreen extends BaseScreen {

    public interface Actions {
        void open(NotificationDto notification);

        void markAllRead();

        default void retry() { }
    }

    private enum Mode { DATA, LOADING, ERROR }

    private static final int ROW_H = 96;

    private final Actions actions;
    private final Mode mode;
    private final String error;
    private final List<NotificationDto> notifications;

    private Card card;

    public NotificationsScreen(List<NotificationDto> notifications, Actions actions) {
        this(notifications, Mode.DATA, null, actions);
    }

    private NotificationsScreen(List<NotificationDto> notifications, Mode mode, String error, Actions actions) {
        this.notifications = notifications == null ? new ArrayList<NotificationDto>() : new ArrayList<NotificationDto>(notifications);
        this.mode = mode;
        this.error = error;
        this.actions = actions;

        breadcrumb("لوحة الفني", "الإشعارات");
        heading("الإشعارات", "كل اللي حصل في حسابك، من الأحدث للأقدم.");

        int unread = unread();
        add(right(mode == Mode.DATA
                        ? (unread == 0 ? "كل الإشعارات مقروءة" : unreadLine(unread))
                        : "بنحدّث إشعاراتك...",
                Theme.medium(14), unread == 0 ? Theme.MUTED : Theme.NAVY,
                MARGIN, 240, CONTENT_W, 24));

        FlatButton all = new FlatButton("تعليم الكل كمقروء", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        all.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(186), Theme.px(40));
        all.setEnabled(mode == Mode.DATA && unread > 0);
        all.addActionListener(e -> {
            if (actions != null) {
                actions.markAllRead();
            }
        });
        add(all);

        int height;
        if (mode == Mode.DATA && notifications.isEmpty()) {
            height = 150;
        } else if (mode != Mode.DATA) {
            height = mode == Mode.LOADING ? 120 : 170;
        } else {
            height = notifications.size() * ROW_H + 8;
        }

        card = new Card();
        card.setBounds(Theme.px(MARGIN), Theme.px(292), Theme.px(CONTENT_W), Theme.px(height));
        add(card);

        if (mode == Mode.LOADING) {
            card.add(label("جاري تحميل الإشعارات...", Theme.bold(20), Theme.INK, 24, 28, CONTENT_W - 48, 27, JLabel.RIGHT));
            card.add(label("ثواني وهتظهر كل الإشعارات.", Theme.regular(15), Theme.MUTED, 24, 66, CONTENT_W - 48, 24, JLabel.RIGHT));
        } else if (mode == Mode.ERROR) {
            card.add(label("تعذر تحميل الإشعارات", Theme.bold(20), Theme.INK, 24, 28, CONTENT_W - 48, 27, JLabel.RIGHT));
            card.add(label(error == null ? "حاول تاني." : error, Theme.regular(15), Theme.MUTED, 24, 66, CONTENT_W - 48, 24, JLabel.RIGHT));
            FlatButton retry = new FlatButton("حاول تاني", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
            retry.setBounds(Theme.px(24), Theme.px(104), Theme.px(140), Theme.px(44));
            retry.addActionListener(e -> actions.retry());
            card.add(retry);
        } else if (notifications.isEmpty()) {
            card.add(label("مفيش إشعارات لسه", Theme.bold(20), Theme.INK, 24, 28, CONTENT_W - 48, 27, JLabel.RIGHT));
            card.add(label("أول ما يحصل حاجة على حسابك، هتلاقيها هنا.", Theme.regular(15), Theme.MUTED,
                    24, 66, CONTENT_W - 48, 24, JLabel.RIGHT));
        } else {
            for (int i = 0; i < notifications.size(); i++) {
                addRow(notifications.get(i), i, i < notifications.size() - 1);
            }
        }
    }

    public static NotificationsScreen loading(Actions actions) {
        return new NotificationsScreen(new ArrayList<NotificationDto>(), Mode.LOADING, null, actions);
    }

    public static NotificationsScreen error(String message, Actions actions) {
        return new NotificationsScreen(new ArrayList<NotificationDto>(), Mode.ERROR, message, actions);
    }

    private void addRow(final NotificationDto note, int index, boolean divider) {
        final int y = index * ROW_H;

        JLabel title = label(note.title() == null ? "إشعار" : note.title(),
                note.isRead() ? Theme.medium(16) : Theme.bold(16), Theme.INK,
                24, y + 18, CONTENT_W - 60, 24, JLabel.RIGHT);
        title.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        title.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (actions != null) actions.open(note);
            }
        });
        card.add(title);

        JLabel body = label(note.body() == null ? "" : note.body(),
                Theme.regular(14), Theme.MUTED,
                24, y + 46, CONTENT_W - 60, 22, JLabel.RIGHT);
        card.add(body);

        JLabel time = label(note.createdAt() == null ? "" : note.createdAt(),
                Theme.regular(12), Theme.MUTED,
                24, y + 68, CONTENT_W - 60, 20, JLabel.RIGHT);
        card.add(time);

        if (!note.isRead()) {
            Dot dot = new Dot();
            dot.setBounds(Theme.px(CONTENT_W - 34), Theme.px(y + 34), Theme.px(10), Theme.px(10));
            card.add(dot);
        }

        if (divider) {
            Divider line = new Divider();
            line.setBounds(Theme.px(24), Theme.px(y + ROW_H - 1), Theme.px(CONTENT_W - 48), 1);
            card.add(line);
        }
    }

    /** The header line; here the number is part of the sentence, so two takes the dual. */
    static String unreadLine(int n) {
        if (n == 1) return "عندك إشعار واحد مش مقروء";
        if (n == 2) return "عندك إشعارين مش مقروءين";
        if (n >= 3 && n <= 10) return "عندك " + n + " إشعارات مش مقروءة";
        return "عندك " + n + " إشعار مش مقروء";
    }

    private int unread() {
        int n = 0;
        for (NotificationDto note : notifications) {
            if (!note.isRead()) n++;
        }
        return n;
    }

    /** How many notifications are on screen; used by the self-test. */
    public int visibleRows() {
        return notifications.size();
    }

    public boolean isLoading() {
        return mode == Mode.LOADING;
    }

    public boolean isErrorState() {
        return mode == Mode.ERROR;
    }

    public String errorMessage() {
        return error;
    }

    private static final class Dot extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.NAVY);
            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static final class Divider extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            g.setColor(Theme.LINE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
