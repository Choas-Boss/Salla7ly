package sal7ly;

// import sal7ly.api.ApiClient;
import sal7ly.api.IApiClient;
import sal7ly.api.MockApiClient;
import sal7ly.api.OfferDto;
import sal7ly.api.RequestDto;
import sal7ly.api.Session;
import sal7ly.api.TokenStore;
import sal7ly.ui.Theme;
import sal7ly.ui.screens.AccountSettingsPanel;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.LandingScreen;
import sal7ly.ui.screens.NewRequestPanel;
import sal7ly.ui.screens.OfferCompareScreen;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.LandingScreen;
import sal7ly.ui.screens.RequestsScreen;
import sal7ly.ui.screens.ReviewScreen;
import sal7ly.ui.screens.TypeScreen;
import sal7ly.util.ErrorHandler;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import java.awt.Dimension;
import java.awt.Toolkit;

import java.awt.CardLayout;

import sal7ly.api.OfferDto;
import sal7ly.ui.screens.OfferCompareScreen;
import java.util.List;

/**
 * Client entry point: sign in / sign up with a phone number and a 6 digit code.
 * Run:  java -cp out sal7ly.ClientApp
 *
 * Kept apart from App (the technician mock) so the two files never conflict.
 * It reuses App.compose, so the pages get the same top bar and footer.
 */
public class ClientApp implements AuthScreen.Actions, TypeScreen.Actions {

    private final IApiClient api = new MockApiClient();     // later: new HttpApiClient()
    private final String devHint = "للتجربة: الكود دايماً " + MockApiClient.TEST_CODE;

    private final JFrame frame = new JFrame("صلحلي");
    private final JPanel cards = new JPanel(new java.awt.GridBagLayout());   // keeps the page centred
    private java.util.function.Supplier<JPanel> factory;                      // builds the current screen at the current scale
    private String section = "account";                                       // which top bar item is highlighted
    private boolean fullPage = false;                                         // the screen has its own top bar and footer
    private boolean onLanding = false;                                        // the public home page is a scrolling page
    private javax.swing.JScrollPane landingScroll;
    private double landingRatio = 0;                                          // scroll position kept across window resizes
    private final javax.swing.Timer resizeTimer = new javax.swing.Timer(200, null);

    private String role = "Client";
    private String pendingPhone = "";

    public ClientApp() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(700, 520));
        cards.setBackground(Theme.PAGE);
        frame.setContentPane(cards);
        goLanding();
        frame.pack();

        // refit once the user stops dragging the window edge
        resizeTimer.addActionListener(e -> refit());
        resizeTimer.setRepeats(false);
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { resizeTimer.restart(); }
        });
    }

    private void show(java.util.function.Supplier<JPanel> screen) {
        show(screen, "account");
    }

    private void show(java.util.function.Supplier<JPanel> screen, String activeSection) {
        factory = screen;
        onLanding = false;
        fullPage = false;
        section = activeSection;
        render();
    }

    /** For screens that already draw the top bar and footer. */
    private void showFull(java.util.function.Supplier<JPanel> screen, String activeSection) {
        factory = screen;
        onLanding = false;
        fullPage = true;
        section = activeSection;
        render();
    }

    private void render() {
        if (onLanding) { renderLanding(); return; }
        JPanel page = fullPage ? factory.get()
                : App.compose(factory.get(), section, true, this::onNavigate);
        JPanel page = App.compose(factory.get(), section, true, this::onNavigate);
        cards.removeAll();
        cards.add(page);              // GridBagLayout centres it
        cards.revalidate();
        cards.repaint();
    }

    /** Rebuilds the current screen at the scale that fits the window. */
    private void refit() {
        Dimension d = cards.getSize();
        if (d.width < 100 || d.height < 100) return;     // minimised
        double fit;
        if (onLanding) {
            fit = (d.width - 18) / (double) Theme.WIDTH;  // the home page scrolls, so only the width matters
        } else {
            fit = Math.min(d.width / (double) Theme.WIDTH, d.height / (double) Theme.HEIGHT);
        }
        fit = Math.max(0.5, Math.min(fit, 1.5));
        if (Math.abs(fit - Theme.scale()) < 0.01) return;
        if (onLanding && landingScroll != null) {
            landingRatio = landingScroll.getViewport().getViewPosition().y / (double) Theme.px(LandingScreen.HEIGHT);
        }
        Theme.setScale(fit);
        render();
    }


    /* ---------------- الصفحة الرئيسية ---------------- */

    public void goLanding() {
        onLanding = true;
        landingRatio = 0;
        renderLanding();
    }

    private void renderLanding() {
        LandingScreen screen = new LandingScreen(landingActions);
        screen.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(LandingScreen.HEIGHT)));
        final javax.swing.JScrollPane sp = new javax.swing.JScrollPane(screen,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(Theme.px(60));
        sp.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH) + 18, Theme.px(Theme.HEIGHT)));
        landingScroll = sp;

        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.fill = java.awt.GridBagConstraints.BOTH;
        gc.weightx = 1;
        gc.weighty = 1;
        cards.removeAll();
        cards.add(sp, gc);
        cards.revalidate();
        cards.repaint();

        final int y = (int) Math.round(landingRatio * Theme.px(LandingScreen.HEIGHT));
        SwingUtilities.invokeLater(() -> sp.getViewport().setViewPosition(new java.awt.Point(0, y)));
    }

    private final LandingScreen.Actions landingActions = new LandingScreen.Actions() {
        public void login()            { goLogin(); }
        public void postRequest()      { goLogin(); }
        public void joinAsTechnician() { chooseRole("Technician"); }
        public void emergency()        { goLogin(); }
        public void browseStore()      { later("متجر قطع الغيار", "باقي الفريق"); }
        public void browseCategories() { later("الأقسام", "باقي الفريق"); }
        public void scrollTo(int designY) {
            if (landingScroll != null) {
                landingScroll.getViewport().setViewPosition(new java.awt.Point(0, Theme.px(designY)));
            }
        }
    };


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
        loadRequests();
    }


    private final RequestsScreen.Actions requestActions = new RequestsScreen.Actions() {

        public void newRequest() {
            // one instance, so a window resize does not wipe what the user typed
            NewRequestPanel form = new NewRequestPanel(
                    key -> onNavigate("home".equals(key) ? "orders" : key));
            showFull(() -> form, "orders");
        }

        public void openOffers(RequestDto r) {
            new SwingWorker<List<OfferDto>, Void>() {
                @Override
                protected List<OfferDto> doInBackground() throws Exception {
                    return api.getOffers(r.id);
                }

                @Override
                protected void done() {
                    try {
                        List<OfferDto> offers = get();
                        show(() -> new OfferCompareScreen(
                                offers,
                                new OfferCompareScreen.Actions() {
                                    @Override
                                    public void openOffer(OfferDto offer) {
                                        later("تفاصيل العرض", " الفريق");
                                    }

                                    @Override
                                    public void back() {
                                        loadRequests();
                                    }
                                }
                        ), "orders");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                frame,
                                ErrorHandler.messageOf(ex),
                                "خطأ",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }.execute();
        }

        public void trackRequest(RequestDto r) {
            later("تتبع الطلب", "بسمله");
        }

        public void reviewRequest(RequestDto r) {
            openReview(r);
        }

        public void retry() {
            loadRequests();
        }
    };

    private void loadRequests() {
        show(() -> RequestsScreen.loading(), "orders");
        new SwingWorker<List<RequestDto>, Void>() {
            @Override protected List<RequestDto> doInBackground() throws Exception {
    /* ---------------- طلباتي ---------------- */

    private final RequestsScreen.Actions requestActions =
        new RequestsScreen.Actions() {

    public void newRequest() {
        later("طلب صيانة جديد (4 خطوات)", "هدى");
    }

    public void openOffers(RequestDto r) {

        new SwingWorker<List<OfferDto>, Void>() {

            @Override
            protected List<OfferDto> doInBackground() throws Exception {
                return api.getOffers(r.id);
            }

            @Override
            protected void done() {
                try {
                    List<OfferDto> offers = get();

                    show(() -> new OfferCompareScreen(
                            offers,
                            new OfferCompareScreen.Actions() {

                                @Override
                                public void openOffer(OfferDto offer) {
                                    later("تفاصيل العرض", " الفريق");
                                }

                                @Override
                                public void back() {
                                    loadRequests();
                                }
                            }
                    ), "orders");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "خطأ",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    public void trackRequest(RequestDto r) {
        later("تتبع الطلب", "بسمله");
    }

    public void reviewRequest(RequestDto r) {
        openReview(r);
    }

    public void retry() {
        loadRequests();
    }
};

    private void loadRequests() {
        show(() -> RequestsScreen.loading(), "orders");
        new SwingWorker<java.util.List<RequestDto>, Void>() {
            @Override protected java.util.List<RequestDto> doInBackground() throws Exception {
                return api.getMyRequests();
            }
            @Override protected void done() {
                try {
                    final java.util.List<RequestDto> list = get();
                    show(() -> new RequestsScreen(list, requestActions), "orders");
                } catch (Exception ex) {
                    final String msg = ErrorHandler.messageOf(ex);
                    show(() -> RequestsScreen.error(msg, requestActions), "orders");
                }
            }
        }.execute();
    }


    /* ---------------- التقييم ---------------- */

    private void openReview(final RequestDto r) {
        final ReviewScreen.Actions actions = new ReviewScreen.Actions() {
            public void submit(final ReviewScreen from, final int rating, final String comment) {
                final ReviewScreen.Actions self = this;
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        api.createReview(r.id, rating, comment);
                        return Boolean.TRUE;
                    }
                    @Override protected void done() {
                        try {
                            get();
                            show(() -> ReviewScreen.sent(r.title, rating, comment, self), "orders");
                        } catch (Exception ex) {
                            from.setBusy(false);
                            from.showError(ErrorHandler.messageOf(ex));
                        }
                    }
                }.execute();
            }
            public void back() { loadRequests(); }
        };
        show(() -> new ReviewScreen(r, actions), "orders");
    }

    private void onNavigate(String key) {
        if (TokenStore.get() == null) {                    // not signed in yet
            if ("home".equals(key)) goLanding();
            return;
        }
        if ("orders".equals(key)) {
            loadRequests();
        } else if ("account".equals(key)) {
            // first click opens the settings, a second click offers to sign out
            if (!"account".equals(section)) {
                showFull(() -> new AccountSettingsPanel(this::onNavigate), "account");
                return;
            }
            int pick = JOptionPane.showConfirmDialog(frame, "تسجيل الخروج؟", "حسابي",
                    JOptionPane.YES_NO_OPTION);
            if (pick == JOptionPane.YES_OPTION) {
                TokenStore.clear();
                goLanding();
            }
        } else {
            later("الصفحة دي", "باقي الفريق");
        }
    }

    private void later(String what, String owner) {
        JOptionPane.showMessageDialog(frame, what + " شاشة " + owner + " في الخطة،\nوهتتوصل هنا لما تجهز.",
                "قريباً", JOptionPane.INFORMATION_MESSAGE);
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