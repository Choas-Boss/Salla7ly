package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.JPanel;

/** "00 · 02 اختيار نوع الحساب": client or technician, before the sign up form. */
public class TypeScreen extends JPanel {

    public interface Actions {
        void chooseRole(String role);   // "Client" or "Technician"
        void goLogin();
    }

    public TypeScreen(Actions actions) {
        setLayout(null);
        setOpaque(false);

        Pill pill = new Pill("نوع الحساب", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        pill.setHorizontalAlignment(JLabel.CENTER);
        pill.setBounds(Theme.px(677), Theme.px(150), Theme.px(86), Theme.px(26));
        add(pill);

        add(center("هتستخدم صلحلي إزاي؟", Theme.bold(36), Theme.INK, 190, 49));
        add(center("اختار المسار المناسب ليك: تطلب خدمة صيانة أو تقدّمها.", Theme.regular(16), Theme.MUTED, 246, 24));

        add(card("حساب فني", "سجّل كفني وقدّم خدمات الصيانة للعملاء.", "سجّل كفني", 328, "Technician", actions));
        add(card("حساب عادي (عميل)", "اطلب فني للصيانة وتابع طلباتك.", "كمّل كعميل", 732, "Client", actions));

        FlatButton login = new FlatButton("عندك حساب؟ سجّل دخول", FlatButton.Variant.GHOST, 6, 13);
        login.setForeground(Theme.NAVY);
        login.setBounds(Theme.px(620), Theme.px(520), Theme.px(200), Theme.px(28));
        login.addActionListener(e -> actions.goLogin());
        add(login);
    }

    private JLabel center(String s, java.awt.Font f, java.awt.Color c, int y, int h) {
        JLabel l = new JLabel(s);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(JLabel.CENTER);
        l.setBounds(0, Theme.px(y), Theme.px(Theme.WIDTH), Theme.px(h));
        return l;
    }

    private RoundPanel card(String title, String desc, String button, int x, final String role, final Actions actions) {
        RoundPanel p = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        p.setBounds(Theme.px(x), Theme.px(310), Theme.px(380), Theme.px(190));

        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(20));
        t.setForeground(Theme.INK);
        t.setHorizontalAlignment(JLabel.RIGHT);
        t.setBounds(Theme.px(24), Theme.px(28), Theme.px(332), Theme.px(28));
        p.add(t);

        JLabel d = new JLabel(desc);
        d.setFont(Theme.regular(14));
        d.setForeground(Theme.MUTED);
        d.setHorizontalAlignment(JLabel.RIGHT);
        d.setBounds(Theme.px(24), Theme.px(66), Theme.px(332), Theme.px(24));
        p.add(d);

        FlatButton b = new FlatButton(button, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        b.setBounds(Theme.px(24), Theme.px(122), Theme.px(332), Theme.px(46));
        b.addActionListener(e -> actions.chooseRole(role));
        p.add(b);
        return p;
    }
}
