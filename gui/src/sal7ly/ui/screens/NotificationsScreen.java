package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * "الإشعارات" - what the bell in the top bar opens.
 *
 * Every row is a real notification from the shared {@link State}: unread ones
 * carry a dot and darker text, opening one marks it read and takes the
 * technician to the screen the notification is about.
 */
public class NotificationsScreen extends BaseScreen {

    public interface Actions {
        void open(State.Note note);

        void markAllRead();
    }

    private static final int ROW_H = 96;

    public NotificationsScreen(Actions actions) {
        breadcrumb("لوحة الفني", "الإشعارات");
        heading("الإشعارات", "كل اللي حصل في حسابك، من الأحدث للأقدم.");

        final int unread = State.I.unread();
        add(right(unread == 0 ? "كل الإشعارات مقروءة" : "عندك " + unread + " إشعارات مش مقروءة",
                Theme.medium(14), unread == 0 ? Theme.MUTED : Theme.NAVY,
                MARGIN, 240, CONTENT_W, 24));

        FlatButton all = new FlatButton("تعليم الكل كمقروء", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        all.setBounds(Theme.px(MARGIN), Theme.px(232), Theme.px(186), Theme.px(40));
        all.addActionListener(e -> {
            if (actions != null) {
                actions.markAllRead();
            }
        });
        add(all);

        Card card = new Card();
        card.setBounds(Theme.px(MARGIN), Theme.px(292), Theme.px(CONTENT_W),
                Theme.px(State.I.notes.size() * ROW_H + 8));
        add(card);

        for (int i = 0; i < State.I.notes.size(); i++) {
            final State.Note note = State.I.notes.get(i);
            NoteRow row = new NoteRow(note, i < State.I.notes.size() - 1);
            row.setBounds(0, Theme.px(i * ROW_H), Theme.px(CONTENT_W), Theme.px(ROW_H));
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (actions != null) {
                        actions.open(note);
                    }
                }
            });
            card.add(row);
        }

        add(right("دوس على أي إشعار وهو يوديك على الشاشة بتاعته.",
                Theme.regular(12), Theme.MUTED, MARGIN,
                292 + State.I.notes.size() * ROW_H + 28, CONTENT_W, 22));
    }

    /** One notification: dot when unread, title, the line under it and the time. */
    private static class NoteRow extends JPanel {
        private final State.Note note;
        private final boolean divider;
        private boolean hover;

        NoteRow(State.Note note, boolean divider) {
            this.note = note;
            this.divider = divider;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int pad = Theme.px(24);

            if (hover) {
                g2.setColor(Theme.PAGE);
                g2.fillRoundRect(0, 0, w, h, Theme.px(12), Theme.px(12));
            }
            if (divider) {
                g2.setColor(Theme.LINE);
                g2.fillRect(pad, h - 1, w - pad * 2, 1);
            }

            // unread dot on the leading edge
            if (!note.read) {
                g2.setColor(Theme.NAVY);
                int d = Theme.px(9);
                g2.fillOval(pad, (h - d) / 2, d, d);
            }

            java.awt.Font titleFont = note.read ? Theme.medium(16) : Theme.bold(16);
            java.awt.Font bodyFont = Theme.regular(13);
            java.awt.Font timeFont = Theme.regular(12);

            float titleBaseline = Ui.baselineIn(Theme.fx(20), Theme.fx(24), titleFont);
            Ui.text(g2, note.title, titleFont, note.read ? Theme.MUTED : Theme.INK,
                    w - pad, titleBaseline, Ui.RIGHT, true);

            float bodyBaseline = Ui.baselineIn(Theme.fx(50), Theme.fx(22), bodyFont);
            Ui.text(g2, note.body, bodyFont, Theme.MUTED, w - pad, bodyBaseline, Ui.RIGHT, true);

            float timeBaseline = Ui.baselineIn(Theme.fx(50), Theme.fx(22), timeFont);
            Ui.text(g2, note.time, timeFont, Theme.MUTED,
                    pad + (note.read ? 0 : Theme.fx(18)), timeBaseline, Ui.LEFT, true);

            g2.dispose();
        }
    }
}
