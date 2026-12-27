package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Account settings. All numbers are design pixels of the 1440x1024 frame. */
public class AccountSettingsPanel extends JPanel {

    private record Account(String fullName, String phone, boolean phoneVerified, String email,
                           String status, String lastCity, int requestCount, List<String> items) {}

    // بيانات ثابتة من الـ seed data (المستخدم رقم 3)
    private static final Account SARA = new Account("سارة محمود", "+201200000003", true,
            "sara@example.com", "active", "القاهرة", 2, List.of("Kitchen sink", "Refrigerator"));

    private final TopNav.Listener router;

    public AccountSettingsPanel(TopNav.Listener router) {
        this.router = router;
        setLayout(null);
        setBackground(Theme.PAGE);
        setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT)));
        show(SARA);
    }

    private void frame() {
        removeAll();
        place(this, new TopNav("account", true, router), 0, 0, 1440, 69);
        place(this, new Footer(), 0, 931, 1440, 93);
        text(this, "الرئيسية", Theme.regular(12), Theme.MUTED, JLabel.RIGHT, 1249, 98, 80, 24);
        text(this, "‹", Theme.regular(12), Theme.MUTED, JLabel.CENTER, 1233, 98, 16, 24);
        text(this, "إعدادات الحساب", Theme.bold(12), Theme.INK, JLabel.RIGHT, 1100, 98, 133, 24);
        text(this, "إعدادات الحساب", Theme.bold(26), Theme.INK, JLabel.RIGHT, 336, 134, 768, 40);
    }

    private void show(Account a) {
        frame();
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);

        value(card, 0, "الاسم", a.fullName(), true);

        label(card, 1, "رقم الموبايل");
        text(card, a.phone(), Theme.regular(15), Theme.INK, JLabel.LEFT, 25, y(1), 160, 28);
        boolean ok = a.phoneVerified();
        place(card, new Pill(ok ? "✓ موثّق" : "غير موثّق",
                        ok ? new Color(0xECFDF3) : Theme.EMERGENCY_BG,
                        ok ? new Color(0x067647) : Theme.EMERGENCY, Theme.R_CHIP, 12, false),
                195, y(1) + 2, 80, 24);

        value(card, 2, "البريد الإلكتروني", a.email() == null ? "غير مضاف" : a.email(), false);
        value(card, 3, "مدينة آخر طلب", a.lastCity() == null ? "—" : a.lastCity(), false);
        value(card, 4, "عدد الطلبات", String.valueOf(a.requestCount()), false);
        value(card, 5, "أجهزة في طلباتك",
                a.items().isEmpty() ? "لا يوجد" : String.join(" · ", a.items()), false);
        value(card, 6, "حالة الحساب", switch (a.status()) {
            case "active" -> "نشط";
            case "suspended" -> "موقوف";
            default -> "محذوف";
        }, false);

        place(this, card, 336, 187, 768, 334);
        refresh();
    }

    private static int y(int row) {
        return 20 + row * 43;
    }

    private void label(JComponent card, int row, String title) {
        text(card, title, Theme.regular(15), Theme.INK, JLabel.RIGHT, 563, y(row), 180, 28);
    }

    private void value(JComponent card, int row, String title, String value, boolean bold) {
        label(card, row, title);
        JLabel l = text(card, value, bold ? Theme.bold(15) : Theme.regular(15), Theme.INK,
                JLabel.LEFT, 25, y(row), 525, 28);
        l.setToolTipText(value);
    }

    private void refresh() {
        revalidate();
        repaint();
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }

    private static JLabel text(JComponent parent, String value, Font font, Color color, int align,
                               int x, int y, int w, int h) {
        JLabel l = new JLabel(value, align);
        l.setFont(font);
        l.setForeground(color);
        place(parent, l, x, y, w, h);
        return l;
    }

    public static void main(String[] args) {
        Theme.load();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        Theme.setScale(Math.min(1.0, Math.min((screen.width - 20) / (double) Theme.WIDTH,
                (screen.height - 50) / (double) Theme.HEIGHT)));
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("صلحلي");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new AccountSettingsPanel(null));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
