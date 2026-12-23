package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;
import sal7ly.util.Validators;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * "02 Auth": login, sign up, account recovery and the two code-confirmation
 * screens. One class, five modes, because the five frames in the design are the
 * same white card with different rows.
 *
 * The screen only draws and validates. Talking to the server is the caller's job
 * (see ClientApp): the screen reports what the user typed through Actions, and the
 * caller answers with setBusy / showError.
 */
public class AuthScreen extends JPanel {

    public enum Mode { LOGIN, SIGNUP, RECOVERY, VERIFY_LOGIN, VERIFY_SIGNUP }

    public interface Actions {
        void submitPhone(AuthScreen from, String phone);                 // LOGIN, RECOVERY
        void submitSignup(AuthScreen from, String name, String phone);   // SIGNUP
        void submitCode(AuthScreen from, String code);                   // VERIFY_*
        void goLogin();
        void goAccountType();
        void goSignupForm();
        void goRecovery();
    }

    /* card geometry, in design pixels; the card sits at the top centre of the 1440 frame */
    private static final int CARD_X = 496, CARD_Y = 102, CARD_W = 448, PAD = 24, INNER = 400;

    private final Mode mode;
    private final Actions actions;
    private final HintField name = new HintField("سارة محمود", false);
    private final HintField phone = new HintField("100 555 1234", true);
    private final HintField code = new HintField("123456", false);
    private final CardPanel card = new CardPanel();
    private JLabel error;
    private FlatButton primary;
    private String primaryText;
    private String busyText = "جاري الإرسال...";
    private int y = 24;

    /**
     * @param phoneForCode the number the code was sent to (VERIFY_* only)
     * @param technician   true when signing up as a technician (changes the sign up title)
     * @param devHint      small hint under the code field for the mock, null for the real server
     */
    public AuthScreen(Mode mode, Actions actions, String phoneForCode, boolean technician, String devHint) {
        this.mode = mode;
        this.actions = actions;
        setLayout(null);
        setOpaque(false);
        add(card);

        switch (mode) {
            case LOGIN:
                title("تسجيل الدخول");
                fieldLabel("رقم الموبايل");
                input(phone, "+20");
                error = error();
                primary("ابعت كود التأكيد (OTP)");
                links("معندكش حساب؟ اعمل حساب جديد", new Runnable() { public void run() { actions.goAccountType(); } },
                        "نسيت كلمة السر؟", new Runnable() { public void run() { actions.goRecovery(); } });
                break;
            case SIGNUP:
                title(technician ? "تسجيل حساب فني" : "إنشاء حساب جديد");
                fieldLabel("الاسم بالكامل");
                input(name, null);
                fieldLabel("رقم الموبايل");
                input(phone, "+20");
                error = error();
                primary("إنشاء الحساب");
                links(null, null, "عندك حساب؟ سجّل دخول", new Runnable() { public void run() { actions.goLogin(); } });
                break;
            case RECOVERY:
                title("استعادة الحساب");
                subtitle("اكتب رقم موبايلك وهنبعتلك كود تأكيد (OTP) لتسجيل الدخول.");
                fieldLabel("رقم الموبايل");
                input(phone, "+20");
                error = error();
                primary("ابعت كود الاستعادة");
                links(null, null, "الرجوع لتسجيل الدخول", new Runnable() { public void run() { actions.goLogin(); } });
                break;
            case VERIFY_LOGIN:
            case VERIFY_SIGNUP:
                boolean signup = mode == Mode.VERIFY_SIGNUP;
                title(signup ? "تأكيد رقم الموبايل" : "تأكيد تسجيل الدخول");
                subtitle("اكتب الكود المكوّن من 6 أرقام اللي بعتناه على رقم موبايلك المنتهي بـ " + last4(phoneForCode) + ".");
                fieldLabel("كود التأكيد");
                input(code, null);
                error = error();
                busyText = "جاري التأكيد...";
                primary(signup ? "أكّد الرقم وابدأ" : "أكّد الكود وسجّل الدخول");
                if (devHint != null) {
                    text(devHint, Theme.regular(11), Theme.MUTED, PAD, y - 6, INNER, 16, JLabel.CENTER);
                    y += 18;
                }
                if (signup) {
                    links(null, null, "الرجوع لإنشاء الحساب", new Runnable() { public void run() { actions.goSignupForm(); } });
                } else {
                    links(null, null, "الرجوع لتسجيل الدخول", new Runnable() { public void run() { actions.goLogin(); } });
                }
                break;
        }

        card.setBounds(Theme.px(CARD_X), Theme.px(CARD_Y), Theme.px(CARD_W), Theme.px(y + 16));

        primary.addActionListener(e -> submit());
        for (HintField f : new HintField[]{name, phone, code}) {
            f.addActionListener(e -> primary.doClick());
        }
    }

    /* ---------------- behaviour ---------------- */

    public Mode mode() { return mode; }

    public void setBusy(boolean busy) {
        primary.setEnabled(!busy);
        primary.setText(busy ? busyText : primaryText);
    }

    public void showError(String message) {
        error.setText(message == null || message.isEmpty() ? " " : message);
    }

    private void submit() {
        showError(" ");
        switch (mode) {
            case LOGIN:
            case RECOVERY: {
                String p = phoneOf(phone);
                if (!Validators.isValidPhone(p)) { showError("اكتب رقم موبايل مصري صحيح، مثال: 100 555 1234"); return; }
                setBusy(true);
                actions.submitPhone(this, p);
                break;
            }
            case SIGNUP: {
                String n = name.getText().trim();
                String p = phoneOf(phone);
                if (Validators.isEmpty(n)) { showError("اكتب اسمك بالكامل"); return; }
                if (!Validators.isValidPhone(p)) { showError("اكتب رقم موبايل مصري صحيح، مثال: 100 555 1234"); return; }
                setBusy(true);
                actions.submitSignup(this, n, p);
                break;
            }
            default: {
                String c = digits(code.getText());
                if (!Validators.isValidCode(c)) { showError("الكود 6 أرقام"); return; }
                setBusy(true);
                actions.submitCode(this, c);
            }
        }
    }

    /** What the user typed after the +20 prefix, as a local number: 1005551234 or 01005551234 -> 01005551234. */
    static String phoneOf(JTextField f) {
        String d = digits(f.getText());
        if (d.length() == 12 && d.startsWith("20")) d = d.substring(2);
        if (d.startsWith("0")) d = d.substring(1);
        return "0" + d;
    }

    /** Western digits only; accepts Arabic-Indic digits too. */
    static String digits(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '\u0660' && c <= '\u0669') b.append((char) ('0' + (c - '\u0660')));
            else if (c >= '\u06F0' && c <= '\u06F9') b.append((char) ('0' + (c - '\u06F0')));
            else if (c >= '0' && c <= '9') b.append(c);
        }
        return b.toString();
    }

    private static String last4(String p) {
        return p == null || p.length() < 4 ? "" : p.substring(p.length() - 4);
    }

    /* ---- accessors used by headless checks ---- */

    public void fillPhone(String v) { phone.setText(v); }
    public void fillName(String v) { name.setText(v); }
    public void fillCode(String v) { code.setText(v); }
    public void clickPrimary() { primary.doClick(); }
    public String errorText() { return error.getText(); }

    /* ---------------- card builder (design px, relative to the card) ---------------- */

    private JLabel text(String s, java.awt.Font f, Color c, int x, int yy, int w, int h, int align) {
        JLabel l = new JLabel(s);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        l.setBounds(Theme.px(x), Theme.px(yy), Theme.px(w), Theme.px(h));
        card.add(l);
        return l;
    }

    private void title(String s) {
        text(s, Theme.bold(20), Theme.INK, PAD, y, INNER, 28, JLabel.RIGHT);
        y += 40;
    }

    private void subtitle(String s) {
        JTextArea a = new JTextArea(s);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        a.setOpaque(false);
        a.setBorder(null);
        a.setFont(Theme.regular(12));
        a.setForeground(Theme.MUTED);
        a.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        a.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(36));
        card.add(a);
        y += 46;
    }

    private void fieldLabel(String s) {
        text(s, Theme.medium(13), Theme.INK, PAD, y, INNER, 18, JLabel.RIGHT);
        y += 22;
    }

    private void input(HintField f, String prefix) {
        RoundPanel box = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        box.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(44));
        int fx = 14;
        if (prefix != null) {
            JLabel p = new JLabel(prefix);
            p.setFont(Theme.medium(14));
            p.setForeground(Theme.MUTED);
            p.setBounds(Theme.px(14), 0, Theme.px(36), Theme.px(44));
            box.add(p);
            fx = 56;
        }
        f.setBounds(Theme.px(fx), 0, Theme.px(INNER - fx - 14), Theme.px(44));
        box.add(f);
        card.add(box);
        y += 54;
    }

    private JLabel error() {
        JLabel l = text(" ", Theme.regular(12), Theme.EMERGENCY, PAD, y, INNER, 18, JLabel.RIGHT);
        y += 26;
        return l;
    }

    private void primary(String s) {
        primaryText = s;
        primary = new FlatButton(s, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        primary.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(44));
        card.add(primary);
        y += 56;
    }

    private void links(String leftText, final Runnable leftAction, String rightText, final Runnable rightAction) {
        if (leftText != null) card.add(link(leftText, PAD, 210, JLabel.LEFT, leftAction));
        if (rightText != null) card.add(link(rightText, PAD + INNER - 190, 190, JLabel.RIGHT, rightAction));
        y += 24;
    }

    private FlatButton link(String s, int x, int w, int align, final Runnable action) {
        FlatButton b = new FlatButton(s, FlatButton.Variant.GHOST, 6, 12);
        b.setForeground(Theme.NAVY);
        b.setHorizontalAlignment(align);
        b.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(24));
        b.addActionListener(e -> action.run());
        return b;
    }

    /* ---------------- widgets ---------------- */

    private static class CardPanel extends JPanel {
        CardPanel() {
            setLayout(null);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.roundRect(g2, Theme.SURFACE, 0, 0, getWidth(), getHeight(), Theme.fx(14));
            Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), 0, 0, getWidth(), getHeight(), Theme.fx(14));
            g2.dispose();
        }
    }

    /** Text field with a grey hint while empty. ltr = digits and phone numbers, otherwise Arabic text. */
    private static class HintField extends JTextField {
        private final String hint;
        private final boolean ltr;

        HintField(String hint, boolean ltr) {
            this.hint = hint;
            this.ltr = ltr;
            setFont(Theme.regular(15));
            setForeground(Theme.INK);
            setCaretColor(Theme.INK);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setMargin(new Insets(0, 0, 0, 0));
            setComponentOrientation(ltr ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
            setHorizontalAlignment(ltr ? JTextField.LEFT : JTextField.RIGHT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && hint != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(0xA0A9B8));
                FontMetrics fm = g2.getFontMetrics();
                int base = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                int x = ltr ? 0 : getWidth() - fm.stringWidth(hint);
                g2.drawString(hint, x, base);
                g2.dispose();
            }
        }
    }
}
