package sal7ly.ui.components;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * The product top bar: logo, the four technician sections, the notification bell
 * with its unread count, and the signed-in technician's chip. Real buttons:
 * clicking a section calls back into the app router, clicking the bell opens the
 * notifications screen.
 *
 * The same bar is used on every screen of the provider flow, onboarding and the
 * verification states included, and the name and the unread count both come from
 * the shared {@link State}, so they always match the rest of the app.
 */
public class TopNav extends JPanel {

    public interface Listener {
        void onNavigate(String section);
    }

    /** right edge and width in design coordinates, in reading order: first item on the right */
    private static final String[][] SECTIONS = {
            {"incoming", "الطلبات الواردة", "836", "120"},
            {"offers", "عروضي", "754", "74"},
            {"jobs", "شغلي والأرباح", "635", "111"},
            {"account", "حسابي", "557", "70"},
            {"emergency", "\u0637\u0644\u0628\u0627\u062a \u0627\u0644\u0637\u0648\u0627\u0631\u0626", "419", "130"},
    };

    public static boolean clientMode = false;
    private static final String[][] CLIENT_SECTIONS = {
            {"home", "\u0627\u0644\u0631\u0626\u064a\u0633\u064a\u0629", "866", "90"},
            {"orders", "\u0637\u0644\u0628\u0627\u062a\u064a", "774", "84"},
            {"emergency", "\u0627\u0644\u0637\u0648\u0627\u0631\u0626", "674", "92"},
            {"account", "\u062d\u0633\u0627\u0628\u064a", "588", "78"},
    };

    public static String sessionName;

    private static String shownUser() {
        if (sessionName != null) return sessionName;
        return clientMode ? "\u0632\u0627\u0626\u0631" : State.I.name;
    }

    private static String cityName() {
        Long id = Long.getLong("sal7ly.cityId");
        if (id == null) return "-";
        if (id == 1) return "\u0627\u0644\u0642\u0627\u0647\u0631\u0629";
        if (id == 2) return "\u0627\u0644\u062c\u064a\u0632\u0629";
        if (id == 3) return "\u0627\u0644\u0625\u0633\u0643\u0646\u062f\u0631\u064a\u0629";
        return "-";
    }

    private final String active;
    private final Listener listener;
    private final Runnable onBell;
    private final boolean onboarding;

    /* children kept so the bar can be placed again whenever the window width changes */
    private RoundPanel userChip;
    private JLabel userName;
    private BellButton bell;
    private RoundPanel cityChip;
    private Logo logo;
    private final java.util.List<NavButton> sections = new java.util.ArrayList<NavButton>();
    private final java.util.List<int[]> sectionSlots = new java.util.ArrayList<int[]>();

    public TopNav(String active, Listener listener) {
        this(active, false, listener, null);
    }

    public TopNav(String active, boolean onboarding, Listener listener) {
        this(active, onboarding, listener, null);
    }

    /**
     * @param onboarding keeps the city chip of the sign-up screens; the sections and the
     *                   technician's name are the same everywhere in the provider flow
     * @param onBell     opens the notifications screen, may be null in the headless renderer
     */
    public TopNav(String active, boolean onboarding, Listener listener, Runnable onBell) {
        this.active = active;
        this.listener = listener;
        this.onBell = onBell;
        this.onboarding = onboarding;
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(0, Theme.px(69)));

        // signed-in technician: one name, from the one place the app keeps it
        userChip = new RoundPanel(null, Theme.LINE, Theme.R_CTRL);
        userName = new JLabel(shownUser());
        userName.setFont(Theme.medium(12));
        userName.setForeground(Theme.INK);
        userName.setHorizontalAlignment(JLabel.CENTER);
        userChip.add(userName);
        add(userChip);

        // bell + unread count
        bell = new BellButton(clientMode || sessionName != null ? 0 : State.I.unread());
        bell.addActionListener(e -> {
            if (onBell != null) {
                onBell.run();
            }
        });
        add(bell);

        if (onboarding) {
            cityChip = new RoundPanel(Theme.PAGE, Theme.LINE, 14);
            JLabel cityLabel = new JLabel(clientMode ? cityName() : State.I.city);
            cityLabel.setFont(Theme.medium(12));
            cityLabel.setForeground(Theme.INK);
            cityLabel.setHorizontalAlignment(JLabel.CENTER);
            cityLabel.setBounds(0, 0, Theme.px(134), Theme.px(28));
            cityChip.add(cityLabel);
            add(cityChip);
        }

        // sections, same four on every provider screen
        for (String[] s : (clientMode ? CLIENT_SECTIONS : SECTIONS)) {
            final String key = s[0];
            NavButton b = new NavButton(s[1], key.equals(active));
            b.addActionListener(e -> {
                if (listener != null) {
                    listener.onNavigate(key);
                }
            });
            sections.add(b);
            sectionSlots.add(new int[]{Integer.parseInt(s[2]), Integer.parseInt(s[3])});
            add(b);
        }

        // wordmark artwork, in the design's logo slot (Artwork 75x24 at 1230,22)
        logo = new Logo();
        add(logo);

        // the bar follows the window: place the children again on every width change
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                layoutChildren();
            }
        });
        layoutChildren();
    }

    /** The name the bar is showing right now: the saved one, or what is being typed. */
    private String displayName = shownUser();

    /** Shows a name that has not been saved yet, so the bar keeps up with the field. */
    public void previewName(String name) {
        String next = name == null ? "" : name.trim();
        if (next.isEmpty() || next.equals(displayName)) {
            return;
        }
        displayName = next;
        userName.setText(next);
        layoutChildren();
        repaint();
    }

    /** The name the bar is showing, for the checks. */
    public String shownName() {
        return displayName;
    }

    /** The four sections in the order they are drawn, right to left. */
    public java.util.List<String> sectionLabels() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (NavButton b : sections) {
            out.add(b.getText());
        }
        return out;
    }

    /** The chip grows with the name, so a longer name is never cut. */
    private int chipWidth() {
        int text = (int) Math.ceil(Ui.width(displayName, Theme.medium(12), true));
        return Math.max(119, text + 32);
    }

    @Override
    public void doLayout() {
        layoutChildren();
    }

    /**
     * The bar keeps the design's left cluster against the left edge and its
     * right cluster (sections + wordmark) against the right edge, so it stays
     * correct at any window width instead of drifting off a 1440px canvas.
     */
    private void layoutChildren() {
        int w = getWidth() > 0 ? getWidth() : Theme.px(Theme.WIDTH);
        int chip = chipWidth();

        userName.setBounds(0, 0, Theme.px(chip), Theme.px(28));
        userChip.setBounds(Theme.px(112), Theme.px(20), Theme.px(chip), Theme.px(28));
        bell.setBounds(Theme.px(112 + chip + 12), Theme.px(12), Theme.px(44), Theme.px(44));
        if (cityChip != null) {
            cityChip.setBounds(w - Theme.px(239) - Theme.px(134), Theme.px(20), Theme.px(134), Theme.px(28));
        }
        logo.setBounds(w - Theme.px(135) - Theme.px(75), Theme.px(22), Theme.px(75), Theme.px(24));
        for (int i = 0; i < sections.size(); i++) {
            int[] slot = sectionSlots.get(i);
            int fromRight = Theme.WIDTH - (slot[0] + slot[1]);
            sections.get(i).setBounds(w - Theme.px(fromRight) - Theme.px(slot[1]), Theme.px(14),
                    Theme.px(slot[1]), Theme.px(39));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.LINE);
        g.fillRect(0, getHeight() - 1, getWidth(), 1);
    }

    /* ---------------- inner widgets ---------------- */

    private static class NavButton extends JButton {
        private final boolean active;
        private boolean hover;

        NavButton(String label, boolean active) {
            super(label);
            this.active = active;
            setFont(active ? Theme.bold(15) : Theme.medium(15));
            setForeground(active ? Theme.NAVY : Theme.MUTED);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new java.awt.Insets(0, 0, 0, 0));
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e)  { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hover) {
                g2.setColor(Theme.CHIP);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.px(16), Theme.px(16));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BellButton extends JButton {
        private final int unread;

        BellButton(int unread) {
            this.unread = unread;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(unread == 0 ? "الإشعارات" : "الإشعارات (" + unread + ")");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.bell(g2, Theme.fx(10), Theme.fx(12), Theme.fx(20), Theme.INK);
            if (unread > 0) {
                int d = Theme.px(18);
                g2.setColor(Theme.NAVY);
                g2.fillOval(Theme.px(20), Theme.px(6), d, d);
                Font f = Theme.regular(11);
                g2.setFont(f);
                g2.setColor(Color.WHITE);
                String n = String.valueOf(unread);
                int tw = (int) Ui.width(n, f, false);
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(n, Theme.px(20) + (d - tw) / 2, Theme.px(6) + (d + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
