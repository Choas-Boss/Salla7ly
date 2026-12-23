package sal7ly.ui.components;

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
 * The product top bar: logo, the four technician sections, notification bell
 * with its count, and the signed-in user chip. Real buttons: clicking a
 * section calls back into the app router.
 */
public class TopNav extends JPanel {

    public interface Listener {
        void onNavigate(String section);
    }

    private static final String[][] SECTIONS = {
            {"incoming", "الطلبات الواردة", "836", "120"},
            {"offers", "عروضي", "754", "74"},
            {"jobs", "شغلي والأرباح", "635", "111"},
            {"account", "حسابي", "557", "70"},
    };

    private static final String[][] ONBOARDING_SECTIONS = {
            {"account", "حسابي", "478", "70"},
            {"store", "متجر قطع الغيار", "556", "121"},
            {"orders", "طلباتي", "685", "69"},
            {"home", "الرئيسية", "762", "79"},
    };

    private final String active;
    private final Listener listener;
    private final boolean onboarding;

    /* children kept so the bar can be placed again whenever the window width changes */
    private RoundPanel userChip;
    private BellButton bell;
    private RoundPanel cityChip;
    private Logo logo;
    private final java.util.List<NavButton> sections = new java.util.ArrayList<NavButton>();
    private final java.util.List<int[]> sectionSlots = new java.util.ArrayList<int[]>();

    public TopNav(String active, Listener listener) {
        this(active, false, listener);
    }

    /** onboarding=true draws the shared onboarding bar (different sections, city chip, another user). */
    public TopNav(String active, boolean onboarding, Listener listener) {
        this.active = active;
        this.listener = listener;
        setLayout(null);
        setOpaque(false);
        setPreferredSize(new Dimension(0, Theme.px(69)));

        this.onboarding = onboarding;

        // signed-in user
        userChip = new RoundPanel(null, Theme.LINE, Theme.R_CTRL);
        JLabel name = new JLabel(onboarding ? "سارة محمود" : "م. أحمد عبد الرحمن");
        name.setFont(Theme.medium(12));
        name.setForeground(Theme.INK);
        name.setHorizontalAlignment(JLabel.CENTER);
        name.setBounds(0, 0, Theme.px(onboarding ? 83 : 119), Theme.px(28));
        userChip.add(name);
        add(userChip);

        // bell + count
        bell = new BellButton();
        add(bell);

        if (onboarding) {
            cityChip = new RoundPanel(Theme.PAGE, Theme.LINE, 14);
            JLabel cityLabel = new JLabel("مدينة السادات");
            cityLabel.setFont(Theme.medium(12));
            cityLabel.setForeground(Theme.INK);
            cityLabel.setHorizontalAlignment(JLabel.CENTER);
            cityLabel.setBounds(0, 0, Theme.px(134), Theme.px(28));
            cityChip.add(cityLabel);
            add(cityChip);
        }

        // sections
        for (String[] s : (onboarding ? ONBOARDING_SECTIONS : SECTIONS)) {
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

        userChip.setBounds(Theme.px(112), Theme.px(20), Theme.px(onboarding ? 83 : 119), Theme.px(28));
        bell.setBounds(Theme.px(243), Theme.px(12), Theme.px(44), Theme.px(44));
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
        BellButton() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("الإشعارات (3)");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.bell(g2, Theme.fx(10), Theme.fx(12), Theme.fx(20), Theme.INK);
            int d = Theme.px(18);
            g2.setColor(Theme.NAVY);
            g2.fillOval(Theme.px(20), Theme.px(6), d, d);
            Font f = Theme.regular(11);
            g2.setFont(f);
            g2.setColor(Color.WHITE);
            String n = "3";
            int tw = (int) Ui.width(n, f, false);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(n, Theme.px(20) + (d - tw) / 2, Theme.px(6) + (d + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}

