package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Logo;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/** One entry point for the three applications (Client, Technician, Admin). */
public class Launcher {

    private static final Color EMERGENCY_COLOR = new Color(0xD9, 0x48, 0x2B);
    private static final Color ICON_BOX_BG     = new Color(0xEB, 0xF2, 0xFA);
    private static final Color OUTLINE_HOVER   = new Color(0xF1, 0xF5, 0xF9);

    public static void main(String[] args) {
        if (args.length > 0) {
            switch (args[0]) {
                case "client" -> ClientApp.main(args);
                case "tech" -> App.main(args);
                case "admin" -> AdminApp.main(args);
                default -> System.out.println("Use: client, tech or admin");
            }
            return;
        }
        ClientApp.main(args);
    }

    /** Opens the role chooser window (Client, Technician, Admin). */
    public static void showChooser() {
        Theme.load();
        JFrame frame = new JFrame("صلحلي");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImages(Logo.appIcons());

        Runnable launchClient = () -> launch(frame, ClientApp::main);
        Runnable launchTech   = () -> launch(frame, App::main);
        Runnable launchAdmin  = () -> launch(frame, AdminApp::main);

        frame.setContentPane(buildChooserPanel(launchClient, launchTech, launchAdmin));

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(1360, Math.max(1020, screen.width - 40));
        int h = Math.min(820, Math.max(640, screen.height - 40));
        frame.setSize(w, h);
        frame.setMinimumSize(new Dimension(1020, 620));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void launch(JFrame chooser, Consumer<String[]> app) {
        chooser.dispose();
        app.accept(new String[0]);
    }

    static JPanel buildChooserPanel(Runnable openClient,
                                    Runnable openTech,
                                    Runnable openAdmin) {
        return buildChooserPanel(openClient, openTech, openAdmin, null);
    }

    static JPanel buildChooserPanel(Runnable openClient,
                                    Runnable openTech,
                                    Runnable openAdmin,
                                    Runnable onHome) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE);

        Runnable homeAction = onHome != null ? onHome : openClient;
        root.add(buildTopNav(openClient, openTech, homeAction), BorderLayout.NORTH);
        root.add(buildHeroContent(openClient, openTech, openAdmin), BorderLayout.CENTER);
        root.add(buildFooter(openClient, openTech, homeAction), BorderLayout.SOUTH);
        return root;
    }

    // ==================== Top Navbar ====================

    private static JPanel buildTopNav(Runnable openClient, Runnable openTech, Runnable onHome) {
        JPanel nav = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.LINE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        nav.setBackground(Theme.SURFACE);
        nav.setPreferredSize(new Dimension(0, 72));
        nav.setBorder(new EmptyBorder(0, 48, 0, 48));

        // Left: action buttons ("انشر طلب صيانة" + "تسجيل الدخول")
        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints ag = new GridBagConstraints();
        ag.gridy = 0;

        FlatButton postBtn = new FlatButton("انشر طلب صيانة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 14);
        postBtn.setPreferredSize(new Dimension(148, 42));
        postBtn.addActionListener(e -> run(openClient));

        OutlineButton loginBtn = new OutlineButton("تسجيل الدخول", Theme.bold(14));
        loginBtn.setPreferredSize(new Dimension(132, 42));
        loginBtn.addActionListener(e -> run(openClient));

        ag.insets = new Insets(0, 0, 0, 10);
        actions.add(postBtn, ag);
        ag.insets = new Insets(0, 0, 0, 0);
        actions.add(loginBtn, ag);

        // Center: navigation links (RTL order: right -> left)
        JPanel links = new JPanel(new GridBagLayout());
        links.setOpaque(false);
        GridBagConstraints lg = new GridBagConstraints();
        lg.gridy = 0;
        lg.insets = new Insets(0, 8, 0, 8);
        links.add(navLink("الأسئلة الشائعة", Theme.MUTED, openClient), lg);
        links.add(navLink("للفنيين", Theme.MUTED, openTech), lg);
        links.add(navLink("المتجر", Theme.MUTED, openClient), lg);
        links.add(navLink("الطوارئ", EMERGENCY_COLOR, openClient), lg);
        links.add(navLink("الأقسام", Theme.MUTED, openClient), lg);
        links.add(navLink("إزاي بيشتغل", Theme.MUTED, onHome), lg);

        // Right: crisp clickable Logo component (uses stepped halving downscale)
        JPanel brandWrap = new JPanel(new GridBagLayout());
        brandWrap.setOpaque(false);
        Logo headerLogo = new Logo(34);
        headerLogo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        headerLogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                run(onHome);
            }
        });
        brandWrap.add(headerLogo);

        nav.add(actions, BorderLayout.WEST);
        nav.add(links, BorderLayout.CENTER);
        nav.add(brandWrap, BorderLayout.EAST);
        return nav;
    }

    // ==================== Center Content ====================

    private static JPanel buildHeroContent(Runnable openClient, Runnable openTech, Runnable openAdmin) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.PAGE);
        wrapper.setBorder(new EmptyBorder(32, 40, 32, 40));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Pill badge: "نوع الحساب"
        Pill badge = new Pill("نوع الحساب", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        badge.setHorizontalAlignment(JLabel.CENTER);
        Dimension badgeSize = new Dimension(98, 28);
        badge.setPreferredSize(badgeSize);
        badge.setMinimumSize(badgeSize);
        badge.setMaximumSize(badgeSize);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Main heading
        JLabel title = new JLabel("هتستخدم صلحلي إزاي؟", SwingConstants.CENTER);
        title.setFont(Theme.bold(36));
        title.setForeground(Theme.INK);
        title.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel subtitle = new JLabel(
                "اختار المسار المناسب ليك: تطلب خدمة صيانة، تقدّمها، أو تدير النظام.",
                SwingConstants.CENTER
        );
        subtitle.setFont(Theme.regular(16));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3 Cards row (visual LTR order: Admin [left], Tech [middle], Client [right])
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardsRow.setOpaque(false);
        cardsRow.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        cardsRow.setMaximumSize(new Dimension(1188, 248));
        cardsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardsRow.add(roleCard(
                "حساب أدمن",
                "أدر المستخدمين والطلبات وتابع أداء النظام.",
                "دخول كأدمن",
                IconType.ADMIN,
                openAdmin
        ));
        cardsRow.add(roleCard(
                "حساب فني",
                "سجّل كفني وقدّم خدمات الصيانة للعملاء.",
                "سجّل كفني",
                IconType.TECHNICIAN,
                openTech
        ));
        cardsRow.add(roleCard(
                "حساب عادي (عميل)",
                "اطلب فني للصيانة وتابع طلباتك.",
                "كمّل كعميل",
                IconType.CUSTOMER,
                openClient
        ));

        content.add(badge);
        content.add(Box.createVerticalStrut(14));
        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(42));
        content.add(cardsRow);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        wrapper.add(content, gbc);

        return wrapper;
    }

    private static RoundPanel roleCard(String titleText,
                                       String descText,
                                       String buttonText,
                                       IconType iconType,
                                       Runnable onClick) {
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setLayout(new BorderLayout(0, 22));
        card.setBorder(new EmptyBorder(26, 22, 26, 22));
        card.setPreferredSize(new Dimension(380, 238));

        // Top: icon badge flush right
        JPanel iconRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        iconRow.setOpaque(false);
        iconRow.add(new IconBadge(iconType));

        // Middle: title + description flush right on 1 clean line
        JPanel textGroup = new JPanel(new GridBagLayout());
        textGroup.setOpaque(false);
        GridBagConstraints tg = new GridBagConstraints();
        tg.gridx = 0;
        tg.weightx = 1.0;
        tg.fill = GridBagConstraints.HORIZONTAL;
        tg.anchor = GridBagConstraints.EAST;

        JLabel titleLabel = new JLabel(titleText, SwingConstants.RIGHT);
        titleLabel.setFont(Theme.bold(20));
        titleLabel.setForeground(Theme.INK);
        titleLabel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JLabel descLabel = new JLabel(descText, SwingConstants.RIGHT);
        descLabel.setFont(Theme.regular(14));
        descLabel.setForeground(Theme.MUTED);
        descLabel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        tg.gridy = 0;
        tg.insets = new Insets(0, 0, 8, 0);
        textGroup.add(titleLabel, tg);

        tg.gridy = 1;
        tg.insets = new Insets(0, 0, 0, 0);
        textGroup.add(descLabel, tg);

        JPanel upper = new JPanel(new BorderLayout(0, 20));
        upper.setOpaque(false);
        upper.add(iconRow, BorderLayout.NORTH);
        upper.add(textGroup, BorderLayout.CENTER);

        FlatButton button = new FlatButton(buttonText, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        button.setPreferredSize(new Dimension(0, 46));
        button.addActionListener(e -> run(onClick));

        card.add(upper, BorderLayout.NORTH);
        card.add(button, BorderLayout.SOUTH);
        return card;
    }

    // ==================== Footer ====================

    private static JPanel buildFooter(Runnable openClient, Runnable openTech, Runnable onHome) {
        JPanel footer = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.LINE);
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        footer.setBackground(Theme.SURFACE);
        footer.setPreferredSize(new Dimension(0, 68));
        footer.setBorder(new EmptyBorder(0, 48, 0, 48));

        // Left: copyright
        JLabel copy = new JLabel("© 2026 صلحلي");
        copy.setFont(Theme.regular(12));
        copy.setForeground(Theme.MUTED);
        copy.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        // Center: footer links
        JPanel links = new JPanel(new GridBagLayout());
        links.setOpaque(false);
        GridBagConstraints flg = new GridBagConstraints();
        flg.gridy = 0;
        flg.insets = new Insets(0, 8, 0, 8);
        links.add(footerLink("سياسة الخصوصية", openClient), flg);
        links.add(footerLink("انضم كفني", openTech), flg);
        links.add(footerLink("متجر قطع الغيار", openClient), flg);
        links.add(footerLink("طلباتي", openClient), flg);
        links.add(footerLink("الرئيسية", onHome), flg);

        // Right: tagline + crisp clickable Logo component
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        JLabel tagline = new JLabel("سوق خدمات الصيانة وقطع الغيار الموثّق في مصر");
        tagline.setFont(Theme.regular(12));
        tagline.setForeground(Theme.MUTED);
        tagline.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 14);
        right.add(tagline, gbc);

        gbc.insets = new Insets(0, 0, 0, 0);
        Logo footerLogo = new Logo(26);
        footerLogo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footerLogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                run(onHome);
            }
        });
        right.add(footerLogo, gbc);

        footer.add(copy, BorderLayout.WEST);
        footer.add(links, BorderLayout.CENTER);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // ==================== Buttons & Links ====================

    private static JButton navLink(String text, Color color, Runnable action) {
        return linkButton(text, Theme.bold(13), color, action);
    }

    private static JButton footerLink(String text, Runnable action) {
        return linkButton(text, Theme.regular(12), Theme.MUTED, action);
    }

    private static JButton linkButton(String text, Font font, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(font);
        b.setForeground(color);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        b.setMargin(new Insets(4, 8, 4, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        b.addActionListener(e -> run(action));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setForeground(color.equals(EMERGENCY_COLOR) ? EMERGENCY_COLOR.darker() : Theme.NAVY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setForeground(color);
            }
        });
        return b;
    }

    private static void run(Runnable r) {
        if (r != null) r.run();
    }

    private static class OutlineButton extends JButton {
        private boolean hovered = false;

        OutlineButton(String text, Font font) {
            super(text);
            setFont(font);
            setForeground(Theme.INK);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);

            int r = Math.round(Theme.R_CTRL);
            g2.setColor(hovered ? OUTLINE_HOVER : Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
            g2.setColor(Theme.LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);

            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    // ==================== Vector Icons ====================

    private enum IconType { CUSTOMER, TECHNICIAN, ADMIN }

    private static class IconBadge extends JComponent {
        private final IconType type;

        IconBadge(IconType type) {
            this.type = type;
            Dimension d = new Dimension(46, 46);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            int s = Math.min(getWidth(), getHeight());
            g2.setColor(ICON_BOX_BG);
            g2.fillRoundRect(0, 0, s, s, 12, 12);

            switch (type) {
                case CUSTOMER -> drawUserIcon(g2, s, Theme.NAVY);
                case TECHNICIAN -> drawWrenchIcon(g2, s, Theme.NAVY);
                case ADMIN -> drawShieldIcon(g2, s, Theme.NAVY);
            }
            g2.dispose();
        }
    }

    private static void drawUserIcon(Graphics2D g2, int s, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(s * 0.048f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double cx = s / 2.0;

        double headR = s * 0.11;
        g2.draw(new Ellipse2D.Double(cx - headR, s * 0.25, headR * 2, headR * 2));

        Path2D shoulders = new Path2D.Double();
        shoulders.moveTo(cx - s * 0.20, s * 0.72);
        shoulders.curveTo(cx - s * 0.20, s * 0.52, cx + s * 0.20, s * 0.52, cx + s * 0.20, s * 0.72);
        g2.draw(shoulders);
    }

    private static void drawWrenchIcon(Graphics2D g2, int s, Color color) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setColor(color);
        g.translate(s / 2.0, s / 2.0);
        g.rotate(Math.toRadians(-45));

        double len = s * 0.26;
        g.fill(new RoundRectangle2D.Double(-s * 0.055, -s * 0.02, s * 0.11, len * 1.15, s * 0.06, s * 0.06));

        Area head = new Area(new Ellipse2D.Double(-s * 0.14, -len * 1.15, s * 0.28, s * 0.28));
        head.subtract(new Area(new RoundRectangle2D.Double(-s * 0.05, -len * 1.25, s * 0.10, s * 0.17, 2, 2)));
        g.fill(head);
        g.dispose();
    }

    private static void drawShieldIcon(Graphics2D g2, int s, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(s * 0.048f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double cx = s / 2.0;

        Path2D shield = new Path2D.Double();
        shield.moveTo(cx, s * 0.23);
        shield.lineTo(s * 0.71, s * 0.31);
        shield.curveTo(s * 0.71, s * 0.56, s * 0.61, s * 0.68, cx, s * 0.76);
        shield.curveTo(s * 0.39, s * 0.68, s * 0.29, s * 0.56, s * 0.29, s * 0.31);
        shield.closePath();
        g2.draw(shield);

        Path2D check = new Path2D.Double();
        check.moveTo(cx - s * 0.09, s * 0.50);
        check.lineTo(cx - s * 0.02, s * 0.57);
        check.lineTo(cx + s * 0.10, s * 0.43);
        g2.draw(check);
    }

    private static void enableAA(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
