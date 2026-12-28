package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;
import sal7ly.util.Validators;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
 * Authentication screens backed by the real API contract.
 * Login uses phone + password. OTP is used for registration and password reset.
 */
public class AuthScreen extends JPanel {

    public enum Mode {
        LOGIN,
        SIGNUP,
        RECOVERY,
        VERIFY_SIGNUP,
        VERIFY_RECOVERY
    }

    public interface Actions {
        void login(AuthScreen from, String phone, String password);
        void submitSignup(AuthScreen from, String name, String phone, String email, String password);
        void submitRecovery(AuthScreen from, String phone);
        void verifySignup(AuthScreen from, String code);
        void resetPassword(AuthScreen from, String code, String newPassword);
        void resendCode(AuthScreen from);
        void goLogin();
        void goAccountType();
        void goSignupForm();
        void goRecovery();
    }

    private static final int CARD_X = 496;
    private static final int CARD_Y = 102;
    private static final int CARD_W = 448;
    private static final int PAD = 24;
    private static final int INNER = 400;

    private final Mode mode;
    private final Actions actions;

    private final HintField name = new HintField("سارة محمود", false);
    private final HintField phone = new HintField("100 555 1234", true);
    private final HintField email = new HintField("name@example.com", true);
    private final HintField code = new HintField("123456", true);
    private final HintPasswordField password = new HintPasswordField("كلمة المرور");
    private final HintPasswordField newPassword = new HintPasswordField("كلمة المرور الجديدة");

    private final CardPanel card = new CardPanel();
    private JLabel error;
    private FlatButton primary;
    private String primaryText;
    private String busyText = "جاري التنفيذ...";
    private int y = 24;

    /**
     * @param phoneForCode phone number shown in the OTP confirmation subtitle
     * @param technician true when this is a technician registration form
     */
    public AuthScreen(Mode mode, Actions actions, String phoneForCode, boolean technician) {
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
                fieldLabel("كلمة المرور");
                input(password, null);
                error = error();
                primary("تسجيل الدخول");
                links("معندكش حساب؟ اعمل حساب جديد", () -> actions.goAccountType(),
                        "نسيت كلمة السر؟", () -> actions.goRecovery());
                break;

            case SIGNUP:
                title(technician ? "تسجيل حساب فني" : "إنشاء حساب جديد");
                fieldLabel("الاسم بالكامل");
                input(name, null);
                fieldLabel("رقم الموبايل");
                input(phone, "+20");
                fieldLabel("البريد الإلكتروني (اختياري)");
                input(email, null);
                fieldLabel("كلمة المرور");
                input(password, null);
                error = error();
                primary("إنشاء الحساب");
                links(null, null, "عندك حساب؟ سجّل دخول", () -> actions.goLogin());
                break;

            case RECOVERY:
                title("استعادة كلمة المرور");
                subtitle("اكتب رقم موبايلك لإرسال كود استعادة كلمة المرور.");
                fieldLabel("رقم الموبايل");
                input(phone, "+20");
                error = error();
                primary("إرسال كود الاستعادة");
                links(null, null, "الرجوع لتسجيل الدخول", () -> actions.goLogin());
                break;

            case VERIFY_SIGNUP:
                title("تأكيد رقم الموبايل");
                subtitle("اكتب كود التأكيد المكوّن من 6 أرقام المرسل إلى الرقم المنتهي بـ "
                        + last4(phoneForCode) + ".");
                fieldLabel("كود التأكيد");
                input(code, null);
                error = error();
                busyText = "جاري التأكيد...";
                primary("تأكيد الحساب وبدء الاستخدام");
                links("إعادة إرسال الكود", () -> actions.resendCode(this),
                        "الرجوع لإنشاء الحساب", () -> actions.goSignupForm());
                break;

            case VERIFY_RECOVERY:
                title("تعيين كلمة مرور جديدة");
                subtitle("اكتب كود الاستعادة المرسل إلى الرقم المنتهي بـ "
                        + last4(phoneForCode) + "، ثم أدخل كلمة المرور الجديدة.");
                fieldLabel("كود الاستعادة");
                input(code, null);
                fieldLabel("كلمة المرور الجديدة");
                input(newPassword, null);
                error = error();
                busyText = "جاري تحديث كلمة المرور...";
                primary("تغيير كلمة المرور");
                links("إعادة إرسال الكود", () -> actions.resendCode(this),
                        "الرجوع لتسجيل الدخول", () -> actions.goLogin());
                break;
        }

        card.setBounds(Theme.px(CARD_X), Theme.px(CARD_Y), Theme.px(CARD_W), Theme.px(y + 16));
        primary.addActionListener(e -> submit());

        for (JTextField field : new JTextField[]{name, phone, email, code, password, newPassword}) {
            field.addActionListener(e -> primary.doClick());
        }
    }

    // ---------------- behaviour ----------------

    public Mode mode() {
        return mode;
    }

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
            case LOGIN: {
                String p = phoneOf(phone);
                String pass = passwordValue(password);
                if (!Validators.isValidPhone(p)) {
                    showError("اكتب رقم موبايل مصري صحيح، مثال: 100 555 1234");
                    return;
                }
                if (Validators.isEmpty(pass)) {
                    showError("اكتب كلمة المرور");
                    return;
                }
                setBusy(true);
                actions.login(this, p, pass);
                break;
            }

            case SIGNUP: {
                String n = name.getText().trim();
                String p = phoneOf(phone);
                String e = email.getText().trim();
                String pass = passwordValue(password);

                if (Validators.isEmpty(n)) {
                    showError("اكتب اسمك بالكامل");
                    return;
                }
                if (!Validators.isValidPhone(p)) {
                    showError("اكتب رقم موبايل مصري صحيح، مثال: 100 555 1234");
                    return;
                }
                if (!e.isEmpty() && !e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                    showError("اكتب بريدًا إلكترونيًا صحيحًا أو اترك الحقل فارغًا");
                    return;
                }
                String passError = Validators.passwordError(pass);
                if (passError != null) {
                    showError(passError);
                    return;
                }

                setBusy(true);
                actions.submitSignup(this, n, p, e.isEmpty() ? null : e, pass);
                break;
            }

            case RECOVERY: {
                String p = phoneOf(phone);
                if (!Validators.isValidPhone(p)) {
                    showError("اكتب رقم موبايل مصري صحيح، مثال: 100 555 1234");
                    return;
                }
                setBusy(true);
                actions.submitRecovery(this, p);
                break;
            }

            case VERIFY_SIGNUP: {
                String c = digits(code.getText());
                if (!Validators.isValidCode(c)) {
                    showError("الكود لازم يتكوّن من 6 أرقام");
                    return;
                }
                setBusy(true);
                actions.verifySignup(this, c);
                break;
            }

            case VERIFY_RECOVERY: {
                String c = digits(code.getText());
                String pass = passwordValue(newPassword);
                if (!Validators.isValidCode(c)) {
                    showError("كود الاستعادة لازم يتكوّن من 6 أرقام");
                    return;
                }
                if (Validators.isEmpty(pass)) {
                    showError("اكتب كلمة المرور الجديدة");
                    return;
                }
                String passError = Validators.passwordError(pass);
                if (passError != null) {
                    showError(passError);
                    return;
                }
                setBusy(true);
                actions.resetPassword(this, c, pass);
                break;
            }
        }
    }

    private static String passwordValue(JPasswordField field) {
        return new String(field.getPassword());
    }

    /** Returns the local Egyptian phone number, e.g. 01005551234. */
    static String phoneOf(JTextField field) {
        String d = digits(field.getText());
        if (d.length() == 12 && d.startsWith("20")) d = d.substring(2);
        if (d.startsWith("0")) d = d.substring(1);
        return "0" + d;
    }

    /** Western digits only; accepts Arabic-Indic digits too. */
    static String digits(String value) {
        StringBuilder result = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c >= '\u0660' && c <= '\u0669') result.append((char) ('0' + (c - '\u0660')));
            else if (c >= '\u06F0' && c <= '\u06F9') result.append((char) ('0' + (c - '\u06F0')));
            else if (c >= '0' && c <= '9') result.append(c);
        }
        return result.toString();
    }

    private static String last4(String value) {
        return value == null || value.length() < 4 ? "" : value.substring(value.length() - 4);
    }

    // Accessors used by automated UI checks.
    public void fillPhone(String value) { phone.setText(value); }
    public void fillName(String value) { name.setText(value); }
    public void fillEmail(String value) { email.setText(value); }
    public void fillPassword(String value) { password.setText(value); }
    public void fillCode(String value) { code.setText(value); }
    public void fillNewPassword(String value) { newPassword.setText(value); }
    public void clickPrimary() { primary.doClick(); }
    public String errorText() { return error.getText(); }

    // ---------------- card builder ----------------

    private JLabel text(String value, java.awt.Font font, Color color,
                        int x, int yy, int width, int height, int align) {
        JLabel label = new JLabel(value);
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(align);
        label.setBounds(Theme.px(x), Theme.px(yy), Theme.px(width), Theme.px(height));
        card.add(label);
        return label;
    }

    private void title(String value) {
        text(value, Theme.bold(20), Theme.INK, PAD, y, INNER, 28, JLabel.RIGHT);
        y += 40;
    }

    private void subtitle(String value) {
        JTextArea area = new JTextArea(value);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setFont(Theme.regular(12));
        area.setForeground(Theme.MUTED);
        area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        area.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(42));
        card.add(area);
        y += 50;
    }

    private void fieldLabel(String value) {
        text(value, Theme.medium(13), Theme.INK, PAD, y, INNER, 18, JLabel.RIGHT);
        y += 22;
    }

    private void input(JTextField field, String prefix) {
        RoundPanel box = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CTRL);
        box.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(44));
        int fieldX = 14;
        if (prefix != null) {
            JLabel prefixLabel = new JLabel(prefix);
            prefixLabel.setFont(Theme.medium(14));
            prefixLabel.setForeground(Theme.MUTED);
            prefixLabel.setBounds(Theme.px(14), 0, Theme.px(36), Theme.px(44));
            box.add(prefixLabel);
            fieldX = 56;
        }
        field.setBounds(Theme.px(fieldX), 0, Theme.px(INNER - fieldX - 14), Theme.px(44));
        box.add(field);
        card.add(box);
        y += 54;
    }

    private JLabel error() {
        JLabel label = text(" ", Theme.regular(12), Theme.EMERGENCY,
                PAD, y, INNER, 18, JLabel.RIGHT);
        y += 26;
        return label;
    }

    private void primary(String value) {
        primaryText = value;
        primary = new FlatButton(value, FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        primary.setBounds(Theme.px(PAD), Theme.px(y), Theme.px(INNER), Theme.px(44));
        card.add(primary);
        y += 56;
    }

    private void links(String leftText, Runnable leftAction, String rightText, Runnable rightAction) {
        if (leftText != null) card.add(link(leftText, PAD, 210, JLabel.LEFT, leftAction));
        if (rightText != null) card.add(link(rightText, PAD + INNER - 190, 190, JLabel.RIGHT, rightAction));
        y += 24;
    }

    private FlatButton link(String value, int x, int width, int align, Runnable action) {
        FlatButton button = new FlatButton(value, FlatButton.Variant.GHOST, 6, 12);
        button.setForeground(Theme.NAVY);
        button.setHorizontalAlignment(align);
        button.setBounds(Theme.px(x), Theme.px(y), Theme.px(width), Theme.px(24));
        button.addActionListener(e -> action.run());
        return button;
    }

    // ---------------- widgets ----------------

    private static class CardPanel extends JPanel {
        CardPanel() {
            setLayout(null);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.roundRect(g2, Theme.SURFACE, 0, 0, getWidth(), getHeight(), Theme.fx(14));
            Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)),
                    0, 0, getWidth(), getHeight(), Theme.fx(14));
            g2.dispose();
        }
    }

    private static class HintField extends JTextField {
        private final String hint;
        private final boolean leftToRight;

        HintField(String hint, boolean leftToRight) {
            this.hint = hint;
            this.leftToRight = leftToRight;
            setFont(Theme.regular(15));
            setForeground(Theme.INK);
            setCaretColor(Theme.INK);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setMargin(new Insets(0, 0, 0, 0));
            setComponentOrientation(leftToRight
                    ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
            setHorizontalAlignment(leftToRight ? JTextField.LEFT : JTextField.RIGHT);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && hint != null) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(0xA0A9B8));
                FontMetrics metrics = g2.getFontMetrics();
                int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                int x = leftToRight ? 0 : getWidth() - metrics.stringWidth(hint);
                g2.drawString(hint, x, baseline);
                g2.dispose();
            }
        }
    }

    private static class HintPasswordField extends JPasswordField {
        private final String hint;

        HintPasswordField(String hint) {
            this.hint = hint;
            setFont(Theme.regular(15));
            setForeground(Theme.INK);
            setCaretColor(Theme.INK);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setMargin(new Insets(0, 0, 0, 0));
            setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
            setHorizontalAlignment(JTextField.LEFT);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getPassword().length == 0 && hint != null) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(0xA0A9B8));
                FontMetrics metrics = g2.getFontMetrics();
                int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.drawString(hint, 0, baseline);
                g2.dispose();
            }
        }
    }
}