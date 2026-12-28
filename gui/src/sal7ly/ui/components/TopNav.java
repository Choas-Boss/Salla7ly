package sal7ly.ui.components;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic top navigation bar shared by the Technician and Client apps.
 *
 * Adapts automatically to:
 *  - Mode (Technician vs Client via {@link #clientMode})
 *  - Session state (guest/logged-out onboarding vs signed-in user via {@link #sessionName})
 *  - Current window width (dynamic RTL flow with zero overlap)
 */
public class TopNav extends JPanel {

    public interface Listener {
        void onNavigate(String section);
    }

    private static final Color EMERGENCY_COLOR = new Color(0xD9, 0x48, 0x2B);
    private static final Color EMERGENCY_CHIP  = new Color(0xFD, 0xEE, 0xEB);

    /** Signed-in technician sections (reading order: right -> left). */
    private static final String[][] TECH_SECTIONS = {
            {"incoming", "الطلبات الواردة"},
            {"offers", "عروضي"},
            {"jobs", "شغلي والأرباح"},
            {"emergency", "طلبات الطوارئ"},
            {"account", "حسابي"},
    };

    /** Minimal technician sections shown while logged out (Login / Signup / Recovery). */
    private static final String[][] TECH_GUEST_SECTIONS = {
            {"home", "الرئيسية"},
            {"account", "حسابي"},
    };

    /** Client sections (reading order: right -> left). */
    private static final String[][] CLIENT_SECTIONS = {
            {"home", "الرئيسية"},
            {"orders", "طلباتي"},
            {"emergency", "الطوارئ"},
            {"account", "حسابي"},
    };

    public static boolean clientMode = false;
    public static String sessionName;

    private final String active;
    private final Listener listener;
    private final Runnable onBell;
    private final boolean onboarding;
    private final boolean techGuest;

    private String displayName;
    private String cityText;

    /* children kept so the bar can be placed dynamically on every resize */
    private RoundPanel userChip;
    private JLabel userName;
    private BellButton bell;
    private RoundPanel cityChip;
    private JLabel cityLabel;
    private Logo logo;
    private final List<NavButton> sections = new ArrayList<NavButton>();

    public TopNav(String active, Listener listener) {
        this(active, false, listener, null);
    }

    public TopNav(String active, boolean onboarding, Listener listener) {
        this(active, onboarding, listener, null);
    }

    /**
     * @param onboarding keeps the city chip of the sign-up/auth screens; when logged out
     *                   in Technician mode it shows a minimal guest navbar instead of
     *                   dashboard tabs and placeholder user data.
     * @param onBell     opens the notifications screen, may be null in the headless renderer
     */
    public TopNav(String active, boolean onboarding, Listener listener, Runnable onBell) {
        this.active = active;
        this.listener = listener;
        this.onBell = onBell;
        this.onboarding = onboarding;
        this.techGuest = !clientMode && sessionName == null && onboarding;
        this.displayName = shownUser(this.techGuest);
        this.cityText = resolveCity();

        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(0, Theme.px(69)));

        // Signed-in user chip (clickable -> account when signed in)
        userChip = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        userChip.setLayout(null);
        userName = new JLabel(displayName);
        userName.setFont(Theme.medium(12));
        userName.setForeground(Theme.INK);
        userName.setHorizontalAlignment(JLabel.CENTER);
        userChip.add(userName);

        if (sessionName != null || (!clientMode && !techGuest)) {
            userChip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            userChip.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (listener != null) {
                        listener.onNavigate("account");
                    }
                }
            });
        }
        add(userChip);

        // Notification bell (hidden on technician guest/login screens)
        int unreadCount = (clientMode || sessionName != null || techGuest) ? 0 : State.I.unread();
        bell = new BellButton(unreadCount);
        bell.setVisible(!techGuest);
        bell.addActionListener(e -> {
            if (onBell != null) {
                onBell.run();
            }
        });
        add(bell);

        // Optional city chip on onboarding/auth screens
        if (onboarding && cityText != null && !cityText.isBlank() && !"-".equals(cityText)) {
            cityChip = new RoundPanel(Theme.PAGE, Theme.LINE, 14);
            cityChip.setLayout(null);
            cityLabel = new JLabel(cityText);
            cityLabel.setFont(Theme.medium(12));
            cityLabel.setForeground(Theme.INK);
            cityLabel.setHorizontalAlignment(JLabel.CENTER);
            cityChip.add(cityLabel);
            add(cityChip);
        }

        // Dynamic sections based on mode and authentication state
        String[][] defs;
        if (clientMode) {
            defs = CLIENT_SECTIONS;
        } else if (techGuest) {
            defs = TECH_GUEST_SECTIONS;
        } else {
            defs = TECH_SECTIONS;
        }

        for (String[] s : defs) {
            final String key = s[0];
            boolean isActive = key.equals(active);
            boolean isEmergency = "emergency".equals(key);
            NavButton b = new NavButton(s[1], isActive, isEmergency);
            b.addActionListener(e -> {
                if (listener != null) {
                    listener.onNavigate(key);
                }
            });
            sections.add(b);
            add(b);
        }

        // Clickable wordmark artwork on the right -> navigates home
        logo = new Logo();
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (listener != null) {
                    listener.onNavigate("home");
                }
            }
        });
        add(logo);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                layoutChildren();
            }
        });
        layoutChildren();
    }

    private static String shownUser(boolean isTechGuest) {
        if (sessionName != null && !sessionName.isBlank()) {
            return sessionName;
        }
        if (clientMode || isTechGuest) {
            return "زائر";
        }
        return State.I.name;
    }

    private static String resolveCity() {
        if (clientMode) {
            Long id = Long.getLong("sal7ly.cityId");
            if (id == null) return null;
            if (id == 1) return "القاهرة";
            if (id == 2) return "الجيزة";
            if (id == 3) return "الإسكندرية";
            return null;
        }
        return State.I.city;
    }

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

    /** The sections in the order they are drawn, right to left. */
    public List<String> sectionLabels() {
        List<String> out = new ArrayList<String>();
        for (NavButton b : sections) {
            out.add(b.getText());
        }
        return out;
    }

    /** The chip grows with the name, so a longer name is never cut. */
    private int chipWidth() {
        int text = (int) Math.ceil(Ui.width(displayName, Theme.medium(12), true));
        return Math.max(96, text + 34);
    }

    private int cityChipWidth() {
        if (cityText == null) return 0;
        int text = (int) Math.ceil(Ui.width(cityText, Theme.medium(12), true));
        return Math.max(92, text + 30);
    }

    private int buttonWidth(NavButton b) {
        Font f = Theme.bold(15);
        int text = (int) Math.ceil(Ui.width(b.getText(), f, true));
        return Math.max(72, text + 28);
    }

    @Override
    public void doLayout() {
        layoutChildren();
    }

    /**
     * Dynamic RTL layout:
     *  - Left cluster: user chip + bell
     *  - Right cluster: logo, optional city chip, and sections flowing right -> left
     */
    private void layoutChildren() {
        int w = getWidth() > 0 ? getWidth() : Theme.px(Theme.WIDTH);
        int h = getHeight() > 0 ? getHeight() : Theme.px(69);

        int marginX = Theme.px(48);

        // Left cluster
        int chipW = Theme.px(chipWidth());
        int chipH = Theme.px(32);
        int chipY = (h - chipH) / 2;
        userName.setBounds(0, 0, chipW, chipH);
        userChip.setBounds(marginX, chipY, chipW, chipH);

        int leftLimit = marginX + chipW + Theme.px(12);
        if (bell.isVisible()) {
            int bellS = Theme.px(44);
            bell.setBounds(leftLimit, (h - bellS) / 2, bellS, bellS);
            leftLimit += bellS + Theme.px(16);
        }

        // Right cluster: logo
        int logoW = Theme.px(88);
        int logoH = Theme.px(28);
        int logoX = w - marginX - logoW;
        logo.setBounds(logoX, (h - logoH) / 2, logoW, logoH);

        int rightCursor = logoX - Theme.px(20);

        // Optional city chip next to the logo
        if (cityChip != null) {
            int cw = Theme.px(cityChipWidth());
            int ch = Theme.px(30);
            int cx = rightCursor - cw;
            cityLabel.setBounds(0, 0, cw, ch);
            cityChip.setBounds(cx, (h - ch) / 2, cw, ch);
            rightCursor = cx - Theme.px(20);
        }

        // Navigation buttons centered in the available space
        int btnH = Theme.px(38);
        int btnY = (h - btnH) / 2;
        int gap = Theme.px(8);

        // Calculate total navigation width
        int totalWidth = 0;

        for (NavButton b : sections) {
            totalWidth += Theme.px(buttonWidth(b));
        }

        totalWidth += gap * Math.max(0, sections.size() - 1);

        // Available space between left and right clusters
        int availableWidth = rightCursor - leftLimit;

        // Hide navigation if there is not enough space
        if (totalWidth > availableWidth) {
            for (NavButton b : sections) {
                b.setVisible(false);
            }
            return;
        }

        // Center the navigation group
        int centeredRight = leftLimit + (availableWidth + totalWidth) / 2;
        int cursor = centeredRight;

        for (NavButton b : sections) {
            int bw = Theme.px(buttonWidth(b));
            int bx = cursor - bw;

            b.setVisible(true);
            b.setBounds(bx, btnY, bw, btnH);

            cursor = bx - gap;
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
        private final boolean emergency;
        private boolean hover;

        NavButton(String label, boolean active, boolean emergency) {
            super(label);
            this.active = active;
            this.emergency = emergency;
            setFont(active ? Theme.bold(15) : Theme.medium(15));
            setForeground(resolveForeground());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new Insets(0, 0, 0, 0));
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    setForeground(resolveForeground());
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    setForeground(resolveForeground());
                    repaint();
                }
            });
        }

        private Color resolveForeground() {
            if (emergency) {
                return active || hover ? EMERGENCY_COLOR.darker() : EMERGENCY_COLOR;
            }
            if (active || hover) {
                return Theme.NAVY;
            }
            return Theme.MUTED;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || hover) {
                g2.setColor(emergency ? EMERGENCY_CHIP : Theme.CHIP);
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
