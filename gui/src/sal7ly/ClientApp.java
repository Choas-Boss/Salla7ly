package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.api.MockApiClient;
import sal7ly.api.Session;
import sal7ly.ui.Theme;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.TypeScreen;
import sal7ly.util.ErrorHandler;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;

/**
 * Client entry point: sign in / sign up with a phone number and a 6 digit code.
 * Run:  java -cp out sal7ly.ClientApp
 *
 * Kept apart from App (the technician mock) so the two files never conflict.
 * It reuses App.compose, so the pages get the same top bar and footer.
 */
public class ClientApp implements AuthScreen.Actions, TypeScreen.Actions {

    private final ApiClient api = new MockApiClient();     // later: new HttpApiClient()
    private final String devHint = "للتجربة: الكود دايماً " + MockApiClient.TEST_CODE;

    private final JFrame frame = new JFrame("صلحلي");
    private final JPanel cards = new JPanel(new java.awt.GridBagLayout());   // keeps the page centred
    private java.util.function.Supplier<JPanel> factory;                      // builds the current screen at the current scale
    private final javax.swing.Timer resizeTimer = new javax.swing.Timer(200, null);

    private String role = "Client";
    private String pendingPhone = "";

    public ClientApp() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(700, 520));
        cards.setBackground(Theme.PAGE);
        frame.setContentPane(cards);
        goLogin();
        frame.pack();

        // refit once the user stops dragging the window edge
        resizeTimer.addActionListener(e -> refit());
        resizeTimer.setRepeats(false);
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { resizeTimer.restart(); }
        });
    }

    private void show(java.util.function.Supplier<JPanel> screen) {
        factory = screen;
        render();
    }

    private void render() {
        JPanel page = App.compose(factory.get(), "account", true, s -> { });
        cards.removeAll();
        cards.add(page);              // GridBagLayout centres it
        cards.revalidate();
        cards.repaint();
    }

    /** Rebuilds the current screen at the scale that fits the window. */
    private void refit() {
        Dimension d = cards.getSize();
        if (d.width < 100 || d.height < 100) return;     // minimised
        double fit = Math.min(d.width / (double) Theme.WIDTH, d.height / (double) Theme.HEIGHT);
        fit = Math.max(0.5, Math.min(fit, 1.5));
        if (Math.abs(fit - Theme.scale()) < 0.01) return;
        Theme.setScale(fit);
        render();
    }

    /* ---------------- navigation ---------------- */

    public void goLogin()       { show(() -> new AuthScreen(AuthScreen.Mode.LOGIN, this, null, false, null)); }
    public void goAccountType() { show(() -> new TypeScreen(this)); }
    public void goRecovery()    { show(() -> new AuthScreen(AuthScreen.Mode.RECOVERY, this, null, false, null)); }
    public void goSignupForm()  { show(() -> new AuthScreen(AuthScreen.Mode.SIGNUP, this, null, "Technician".equals(role), null)); }

    public void chooseRole(String r) {
        role = r;
        goSignupForm();
    }

    private void goVerify(boolean signup) {
        final String phone = pendingPhone;
        show(() -> new AuthScreen(signup ? AuthScreen.Mode.VERIFY_SIGNUP : AuthScreen.Mode.VERIFY_LOGIN,
                this, phone, false, devHint));
    }

    /* ---------------- server calls, always off the UI thread ---------------- */

    private interface Task<T> { T call() throws Exception; }
    private interface Ok<T> { void accept(T value); }

    private <T> void run(final AuthScreen screen, final Task<T> task, final Ok<T> onOk) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                try {
                    T value = get();
                    onOk.accept(value);
                } catch (Exception ex) {
                    screen.setBusy(false);
                    screen.showError(ErrorHandler.messageOf(ex));
                }
            }
        }.execute();
    }

    public void submitPhone(final AuthScreen from, final String phone) {
        final boolean login = from.mode() == AuthScreen.Mode.LOGIN;
        run(from, () -> {
            if (login) api.requestLoginOtp(phone); else api.requestRecoveryOtp(phone);
            return Boolean.TRUE;
        }, ok -> { pendingPhone = phone; goVerify(false); });
    }

    public void submitSignup(final AuthScreen from, final String name, final String phone) {
        run(from, () -> { api.register(name, phone, role); return Boolean.TRUE; },
                ok -> { pendingPhone = phone; goVerify(true); });
    }

    public void submitCode(final AuthScreen from, final String code) {
        run(from, () -> api.verifyOtp(pendingPhone, code), session -> onLoggedIn(session));
    }

    private void onLoggedIn(Session s) {
        // the client dashboard (طلباتي) plugs in here next
        JOptionPane.showMessageDialog(frame, "دخلتي كـ " + s.fullName + " (" + s.role + ")",
                "تم تسجيل الدخول", JOptionPane.INFORMATION_MESSAGE);
        goLogin();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // default look and feel is fine
        }
        SwingUtilities.invokeLater(() -> {
            Theme.load();
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            double fit = Math.min((screen.width * 0.94) / Theme.WIDTH, (screen.height * 0.90) / Theme.HEIGHT);
            Theme.setScale(Math.min(1.0, fit));
            ClientApp app = new ClientApp();
            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}