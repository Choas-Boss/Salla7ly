package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.api.ApiClient;
import sal7ly.model.Models.UserInfo;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Logo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

public class AdminFrame extends JFrame {
    public AdminFrame(ApiClient client, UserInfo me) {
        super("Fix It for Me - Admin");

        AdminApi api = new AdminApi(client);
        JPanel root = new JPanel(new BorderLayout(0, Theme.px(20)));
        root.setBackground(Theme.PAGE);
        root.setBorder(new EmptyBorder(Theme.px(24), Theme.px(28), Theme.px(26), Theme.px(28)));

        root.add(header(me), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(Theme.bold(14));
        tabs.setForeground(Theme.INK);
        tabs.setBackground(Theme.PAGE);
        tabs.setBorder(BorderFactory.createEmptyBorder());
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets = new Insets(0, 0, Theme.px(8), 0);
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int placement, int index,
                                              int x, int y, int width, int height, boolean selected) {
                g.setColor(selected ? Theme.SURFACE : Theme.PAGE);
                g.fillRoundRect(x + Theme.px(2), y + Theme.px(2),
                        width - Theme.px(4), height - Theme.px(2), Theme.px(12), Theme.px(12));
            }

            @Override
            protected void paintTabBorder(Graphics g, int placement, int index,
                                          int x, int y, int width, int height, boolean selected) {
                if (selected) {
                    g.setColor(Theme.LINE);
                    g.drawRoundRect(x + Theme.px(2), y + Theme.px(2),
                            width - Theme.px(4), height - Theme.px(2), Theme.px(12), Theme.px(12));
                }
            }

            @Override
            protected void paintContentBorder(Graphics g, int placement, int selectedIndex) {
                // The page panels provide their own card surfaces.
            }

            @Override
            protected Insets getTabInsets(int placement, int index) {
                return new Insets(Theme.px(12), Theme.px(22), Theme.px(12), Theme.px(22));
            }
        });
        tabs.addTab("Verification Queue", new QueuePanel(api));
        tabs.addTab("Users", new UsersPanel(api));
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Theme.px(1050), Theme.px(700)));
        setSize(Theme.px(1360), Theme.px(850));
        setLocationRelativeTo(null);
    }

    private JComponent header(UserInfo me) {
        JPanel outer = new JPanel(new BorderLayout(Theme.px(18), 0));
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(Theme.px(4), Theme.px(2), Theme.px(4), Theme.px(2)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = AdminStyle.label("Admin Dashboard", Theme.bold(27), Theme.INK);
        JLabel subtitle = AdminStyle.label("Manage technician verification and platform users.",
                Theme.regular(13), Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(Theme.px(6)));
        titles.add(subtitle);

        JPanel identity = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.px(12), 0));
        identity.setOpaque(false);
        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel name = AdminStyle.label(me.fullName(), Theme.bold(13), Theme.INK);
        JLabel role = AdminStyle.label("Administrator", Theme.regular(11), Theme.MUTED);
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);
        role.setAlignmentX(Component.RIGHT_ALIGNMENT);
        userText.add(name);
        userText.add(Box.createVerticalStrut(Theme.px(4)));
        userText.add(role);
        Logo logo = new Logo();
        logo.setPreferredSize(new Dimension(Theme.px(75), Theme.px(28)));
        identity.add(userText);
        identity.add(logo);

        outer.add(titles, BorderLayout.WEST);
        outer.add(identity, BorderLayout.EAST);
        return outer;
    }
}
