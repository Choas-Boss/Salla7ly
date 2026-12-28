package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.api.JobsApi;
import sal7ly.model.Models.*;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.Logo;
import sal7ly.ui.components.TopNav;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.CoverageScreen;
import sal7ly.ui.screens.DocumentsScreen;
import sal7ly.ui.screens.EmergencyRequestsScreen;
import sal7ly.ui.screens.NotVerifiedScreen;
import sal7ly.ui.screens.OffersScreen;
import sal7ly.ui.screens.JobsScreen;
import sal7ly.ui.screens.JobsHubScreen;
import sal7ly.ui.screens.EarningsScreen;
import sal7ly.ui.screens.PortfolioScreen;
import sal7ly.ui.screens.ReviewScreen;
import sal7ly.ui.screens.VerificationStatusScreen;
import sal7ly.ui.screens.VerificationApprovedScreen;
import sal7ly.ui.screens.ProfileScreen;
import sal7ly.ui.screens.TypeScreen;
import sal7ly.ui.screens.JobTrackingScreen;
import sal7ly.util.ErrorHandler;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.List;

/**
 * Technician application.
 * Existing screens are driven by the real API.
 */
public class App implements AuthScreen.Actions, TypeScreen.Actions {

    private static final String API_BASE_URL = System.getProperty(
            "sal7ly.api.baseUrl",
            "http://localhost:5159"
    );

    private static ApiClient shared;

    private final ApiClient api = shared != null ? shared : new ApiClient(API_BASE_URL);

    /** Opens the technician app with a session that is already signed in. */
    static void openSession(ApiClient client, AuthResponse auth) {
        shared = client;
        App app = new App();
        shared = null;
        app.technicianId = auth.user().id();
        TopNav.sessionName = auth.user().fullName();
        app.loadDashboard();
        app.frame.setLocationRelativeTo(null);
        app.frame.setVisible(true);
    }

    // JobsApi uses the existing ApiClient instead of creating another HTTP client.
    private final JobsApi jobsApi = new JobsApi(api);

    private final JFrame frame = new JFrame("صلحلي | لوحة الفني");

    private final JPanel cards = new JPanel(
            new java.awt.CardLayout()
    );

    private JPanel current;

    private String pendingPhone = "";
    private boolean editProfile;

    private long technicianId;
    private List<Long> technicianCategoryIds = List.of();

    public App() {

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImages(Logo.appIcons());
        frame.setMinimumSize(new Dimension(900, 650));
        frame.setContentPane(cards);

        showLogin();
    }

    /**
     * Shared page compositor.
     * Every screen uses the same TopNav and Footer.
     */
    public static JPanel compose(
            JPanel screen,
            String activeSection,
            boolean onboarding,
            TopNav.Listener listener
    ) {

        JPanel page = new JPanel(null);

        page.setBackground(Theme.PAGE);

        screen.setBounds(
                0,
                0,
                Theme.px(Theme.WIDTH),
                Theme.px(Theme.HEIGHT)
        );

        page.add(screen);

        TopNav nav = new TopNav(
                activeSection,
                onboarding,
                listener
        );

        nav.setBounds(
                0,
                0,
                Theme.px(Theme.WIDTH),
                Theme.px(69)
        );

        page.add(nav);

        Footer footer = new Footer();

        footer.setBounds(
                0,
                Theme.px(931),
                Theme.px(Theme.WIDTH),
                Theme.px(93)
        );

        page.add(footer);

        page.setPreferredSize(
                new Dimension(
                        Theme.px(Theme.WIDTH),
                        Theme.px(Theme.HEIGHT)
                )
        );

        return page;
    }

    private void show(
            JPanel screen,
            String activeSection,
            boolean onboarding
    ) {

        JPanel page = compose(
                screen,
                activeSection,
                onboarding,
                this::onNavigate
        );

        if (technicianId == 0 && onboarding) {
            FlatButton backHome = new FlatButton("العودة للرئيسية", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
            backHome.setForeground(Theme.NAVY);
            backHome.setBounds(Theme.px(Theme.WIDTH - 208), Theme.px(88), Theme.px(160), Theme.px(34));
            backHome.addActionListener(e -> openClientApp());
            page.add(backHome);
            page.setComponentZOrder(backHome, 0);
        }

        showPage(page);
    }

    private void showPage(JPanel page) {
        if (current != null) {
            cards.remove(current);
        }

        current = page;

        cards.add(page, "page");

        cards.revalidate();
        cards.repaint();

        if (!frame.isVisible()) {
            frame.pack();
            frame.setLocationRelativeTo(null);
        }
    }

    private void openClientApp() {
        TopNav.clientMode = true;
        TopNav.sessionName = null;
        frame.dispose();
        ClientApp.main(new String[0]);
    }

    private void openAdminApp() {
        TopNav.clientMode = false;
        TopNav.sessionName = null;
        frame.dispose();
        AdminApp.main(new String[0]);
    }

    // ---------------- Authentication screens ----------------

    private void showLogin() {
        technicianId = 0;
        TopNav.sessionName = null;
        show(
                new AuthScreen(
                        AuthScreen.Mode.LOGIN,
                        this,
                        null,
                        true
                ),
                "account",
                true
        );
    }

    private void showSignup() {
        show(
                new AuthScreen(
                        AuthScreen.Mode.SIGNUP,
                        this,
                        null,
                        true
                ),
                "account",
                true
        );
    }

    private void showVerifySignup() {
        show(
                new AuthScreen(
                        AuthScreen.Mode.VERIFY_SIGNUP,
                        this,
                        pendingPhone,
                        true
                ),
                "account",
                true
        );
    }

    private void showRecovery() {
        show(
                new AuthScreen(
                        AuthScreen.Mode.RECOVERY,
                        this,
                        null,
                        true
                ),
                "account",
                true
        );
    }

    private void showVerifyRecovery() {
        show(
                new AuthScreen(
                        AuthScreen.Mode.VERIFY_RECOVERY,
                        this,
                        pendingPhone,
                        true
                ),
                "account",
                true
        );
    }

    // ---------------- Async authentication ----------------

    private interface Task<T> {
        T call() throws Exception;
    }

    private interface Success<T> {
        void accept(T value);
    }

    private interface Failure {
        void accept(Exception ex);
    }

    private <T> void runAuth(
            AuthScreen screen,
            Task<T> task,
            Success<T> success,
            Failure failure
    ) {

        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {

                try {
                    success.accept(get());

                } catch (Exception ex) {

                    screen.setBusy(false);
                    failure.accept(ex);
                }
            }

        }.execute();
    }

    private <T> void runAuth(
            AuthScreen screen,
            Task<T> task,
            Success<T> success
    ) {
        runAuth(screen, task, success, ex -> screen.showError(ErrorHandler.messageOf(ex)));
    }

    // ---------------- AuthScreen.Actions ----------------

    @Override
    public void login(
            AuthScreen from,
            String phone,
            String password
    ) {

        runAuth(
                from,
                () -> api.login(phone, password),
                auth -> acceptTechnicianSession(from, auth),
                ex -> from.showError(ErrorHandler.loginMessageOf(ex))
        );
    }

    private void acceptTechnicianSession(
            AuthScreen from,
            AuthResponse auth
    ) {

        if (auth == null || auth.user() == null) {

            api.clearSession();

            from.setBusy(false);
            from.showError("بيانات الحساب غير مكتملة من السيرفر.");

            return;
        }

        if (!"Technician".equals(auth.user().role())) {

            api.clearSession();

            from.setBusy(false);
            from.showError("هذا التطبيق مخصص لحساب الفني فقط.");

            return;
        }

        technicianId = auth.user().id();
        TopNav.sessionName = auth.user().fullName();

        loadDashboard();
    }

    @Override
    public void submitSignup(
            AuthScreen from,
            String name,
            String phone,
            String email,
            String password
    ) {

        runAuth(
                from,
                () -> {
                    api.register(
                            new RegisterRequest(
                                    name,
                                    phone,
                                    email,
                                    password,
                                    "Technician"
                            )
                    );

                    return Boolean.TRUE;
                },
                ignored -> {
                    pendingPhone = phone;
                    showVerifySignup();
                }
        );
    }

    @Override
    public void submitRecovery(
            AuthScreen from,
            String phone
    ) {

        runAuth(
                from,
                () -> {

                    api.resendOtp(
                            new ResendOtpRequest(
                                    phone,
                                    "ResetPassword"
                            )
                    );

                    return Boolean.TRUE;
                },
                ignored -> {
                    pendingPhone = phone;
                    showVerifyRecovery();
                }
        );
    }

    @Override
    public void verifySignup(
            AuthScreen from,
            String code
    ) {

        runAuth(
                from,
                () -> api.verifyOtp(
                        new VerifyOtpRequest(
                                pendingPhone,
                                code,
                                "Register"
                        )
                ),
                auth -> acceptTechnicianSession(from, auth)
        );
    }

    @Override
    public void resetPassword(
            AuthScreen from,
            String code,
            String newPassword
    ) {

        runAuth(
                from,
                () -> {

                    api.resetPassword(
                            new ResetPasswordRequest(
                                    pendingPhone,
                                    code,
                                    newPassword
                            )
                    );

                    return Boolean.TRUE;
                },
                ignored -> {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "تم تغيير كلمة المرور. سجّل الدخول الآن."
                    );

                    showLogin();
                }
        );
    }

    @Override
    public void resendCode(AuthScreen from) {

        String purpose = from.mode() == AuthScreen.Mode.VERIFY_SIGNUP
                ? "Register"
                : "ResetPassword";

        from.setBusy(true);

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() {

                api.resendOtp(
                        new ResendOtpRequest(
                                pendingPhone,
                                purpose
                        )
                );

                return Boolean.TRUE;
            }

            @Override
            protected void done() {

                from.setBusy(false);

                try {

                    get();

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "تم طلب إرسال كود جديد."
                    );

                } catch (Exception ex) {

                    from.showError(
                            ErrorHandler.messageOf(ex)
                    );
                }
            }

        }.execute();
    }

    @Override
    public void goLogin() {
        showLogin();
    }

    @Override
    public void goAccountType() {
        showPage(Launcher.buildChooserPanel(
                this::openClientApp,
                this::showSignup,
                this::openAdminApp,
                this::openClientApp
        ));
    }

    @Override
    public void goSignupForm() {
        showSignup();
    }

    @Override
    public void goRecovery() {
        showRecovery();
    }

    // ---------------- TypeScreen.Actions ----------------

    @Override
    public void chooseRole(String role) {

        if (!"Technician".equals(role)) {
            openClientApp();
            return;
        }

        showSignup();
    }

    // ---------------- Technician dashboard ----------------

    private void loadDashboard() {

        show(
                new DashboardScreen(
                        List.of(),
                        dashboardActions()
                ),
                "incoming",
                false
        );

        new SwingWorker<PagedResult<OpenRequestFeedItemDto>, Void>() {

            @Override
            protected PagedResult<OpenRequestFeedItemDto> doInBackground() {
                return api.getTechnicianFeed(
                        null,
                        null,
                        null,
                        1,
                        50
                );
            }

            @Override
            protected void done() {

                try {

                    PagedResult<OpenRequestFeedItemDto> result = get();

                    List<OpenRequestFeedItemDto> items =
                            result == null || result.items() == null
                                    ? List.of()
                                    : result.items();

                    show(
                            new DashboardScreen(
                                    items,
                                    dashboardActions()
                            ),
                            "incoming",
                            false
                    );

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل الطلبات الواردة",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }
    private void showQuote(OpenRequestFeedItemDto request) {
        show(new sal7ly.ui.screens.QuoteScreen(request, new sal7ly.ui.screens.QuoteScreen.Actions() {
            @Override public void cancel() { loadDashboard(); }

             public void send(long id, double price, int minutes, String note) {
                new SwingWorker<Object, Void>() {
                    @Override protected Object doInBackground() {
                        return api.request("POST", "/api/offers", java.util.Map.of(
                                "requestId", id,
                                "price", price,
                                "estimatedHours", (minutes + 59) / 60,
                                "note", note), Object.class);
                    }
                    @Override protected void done() {
                        try {
                            get();
                            App.this.show(new sal7ly.ui.screens.OfferSentScreen(
                                            request.title(), request.isEmergency(), () -> loadDashboard()),
                                    "incoming", false);
                        } catch (Exception ex) {
                            sal7ly.ui.components.AppDialog.showMessageDialog(frame, ErrorHandler.messageOf(ex));
                        }
                    }
                }.execute();
            }
        }), "incoming", false);
    }

    private void loadEmergencies() {
        new SwingWorker<PagedResult<OpenRequestFeedItemDto>, Void>() {
            @Override protected PagedResult<OpenRequestFeedItemDto> doInBackground() {
                return api.getTechnicianFeed(null, null, true, 1, 50);
            }
            @Override protected void done() {
                try {
                    PagedResult<OpenRequestFeedItemDto> result = get();
                    List<OpenRequestFeedItemDto> items = result == null || result.items() == null
                            ? List.of() : result.items();
                    show(new EmergencyRequestsScreen(items, new EmergencyRequestsScreen.Actions() {
                        @Override public void sendOffer(String title) { showUnsupportedOffers(); }
                        @Override public void openRequest(String title) { }
                        @Override public void openRequest(OpenRequestFeedItemDto r) { dashboardActions().openRequest(r); }
                        @Override public void back() { loadDashboard(); }
                        @Override public void quote(OpenRequestFeedItemDto r) { showQuote(r); }
                    }), "emergency", false);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                            "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0637\u0644\u0628\u0627\u062a \u0627\u0644\u0637\u0648\u0627\u0631\u0626",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private DashboardScreen.Actions dashboardActions() {

        return new DashboardScreen.Actions() {

            @Override
            public void sendOffer(
                    boolean emergency,
                    String requestTitle
            ) {
                showUnsupportedOffers();
            }
            @Override
            public void openRequest(OpenRequestFeedItemDto request) {
                String message = "رقم الطلب: " + request.id()
                        + "\nالعنوان: " + safe(request.title())
                        + "\nالقسم: " + safe(request.categoryNameEn())
                        + "\nالمدينة: " + safe(request.cityNameEn())
                        + "\nالوصف: " + safe(request.description());
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame, message, "تفاصيل الطلب", JOptionPane.INFORMATION_MESSAGE);
            }
            @Override
            public void quote(OpenRequestFeedItemDto request) {
                showQuote(request);
            }
            @Override
            public void openRequest(String requestTitle) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame, requestTitle, "طلب وارد", JOptionPane.INFORMATION_MESSAGE);
            }

        };
    }

    // ---------------- ProfileScreen ----------------

    private void performLogout() {
        api.clearSession();
        technicianId = 0;
        technicianCategoryIds = List.of();
        pendingPhone = "";
        editProfile = false;
        TopNav.sessionName = null;
        TopNav.clientMode = false;
        State.I.offers.clear();
        Launcher.showChooser();
        frame.dispose();
    }
    private void showProfile() {

        new SwingWorker<TechnicianProfile, Void>() {

            @Override
            protected TechnicianProfile doInBackground() {
                return api.getTechnicianProfile();
            }

            @Override
            protected void done() {

                try {

                    TechnicianProfile profile = get();
                    syncState(profile);
                    if (profile != null && "Verified".equalsIgnoreCase(profile.verificationStatus()) && !editProfile) {
                        show(new sal7ly.ui.screens.VerificationApprovedScreen(
                                new sal7ly.ui.screens.VerificationApprovedScreen.Actions() {
                                    @Override public void startReceiving() { loadDashboard(); }
                                    @Override public void viewProfile() {
                                        editProfile = true;
                                        showProfile();
                                    }
                                }), "account", false);
                        return;
                    }
                    editProfile = false;
                    ProfileScreen.Actions actions = new ProfileScreen.Actions() {

                        @Override
                        public void next(String name, String bio) {
                            showCoverage();
                        }

                        @Override
                        public void back() {
                            loadDashboard();
                        }

                        @Override
                        public void save(
                                String bio,
                                Integer yearsExperience,
                                boolean acceptsEmergencies,
                                List<Long> categoryIds,
                                List<Long> cityIds
                        ) {

                            saveProfile(
                                    bio,
                                    yearsExperience,
                                    acceptsEmergencies,
                                    categoryIds,
                                    cityIds
                            );
                        }

                        @Override
                        public void showReviews() {
                            showTechnicianReviews();
                        }

                        @Override
                        public void logout() {
                            performLogout();
                        }
                    };

                    show(
                            new ProfileScreen(profile, actions),
                            "account",
                            false
                    );

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل الملف الشخصي",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void showTechnicianReviews() {

        new SwingWorker<PagedResult<ReviewDto>, Void>() {

            @Override
            protected PagedResult<ReviewDto> doInBackground() {
                return api.getTechnicianReviews(
                        technicianId,
                        1,
                        100
                );
            }

            @Override
            protected void done() {

                try {

                    PagedResult<ReviewDto> result = get();

                    StringBuilder message = new StringBuilder();

                    if (result == null
                            || result.items() == null
                            || result.items().isEmpty()) {

                        message.append("لا توجد تقييمات حتى الآن.");

                    } else {

                        for (ReviewDto review : result.items()) {

                            message.append("★ ")
                                    .append(review.rating())
                                    .append(" / 5")
                                    .append("\n")
                                    .append(review.comment() == null
                                            ? ""
                                            : review.comment())
                                    .append("\n")
                                    .append(review.createdAt())
                                    .append("\n\n");
                        }
                    }

                    JTextArea area = new JTextArea(
                            message.toString(),
                            14,
                            42
                    );

                    area.setEditable(false);
                    area.setLineWrap(true);
                    area.setWrapStyleWord(true);

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            new javax.swing.JScrollPane(area),
                            "تقييمات الفني",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل التقييمات",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void saveProfile(
            String bio,
            Integer yearsExperience,
            boolean acceptsEmergencies,
            List<Long> categoryIds,
            List<Long> cityIds
    ) {

        new SwingWorker<TechnicianProfile, Void>() {

            @Override
            protected TechnicianProfile doInBackground() {

                TechnicianProfile updated = api.updateTechnicianProfile(
                        new UpdateTechnicianProfileDto(
                                bio,
                                yearsExperience,
                                acceptsEmergencies
                        )
                );

                api.updateTechnicianCoverage(
                        new UpdateCoverageDto(
                                categoryIds,
                                cityIds
                        )
                );

                return updated;
            }

            @Override
            protected void done() {

                try {

                    TechnicianProfile updated = get();
                    syncState(updated);


                    showCoverage();

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر حفظ الملف الشخصي",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void syncState(TechnicianProfile profile) {
        if (profile == null) {
            return;
        }
        if (profile.fullName() != null && !profile.fullName().isBlank()) {
            State.I.name = profile.fullName();
            State.I.cardHolder = profile.fullName();
        }
        if (profile.bio() != null) {
            State.I.bio = profile.bio();
        }
        State.I.emergencyOptIn = profile.acceptsEmergencies();
        technicianCategoryIds = profile.categoryIds() == null ? List.of() : List.copyOf(profile.categoryIds());
    }

    // ---------------- CoverageScreen (Step 2) ----------------

    private void showCoverage() {

        CoverageScreen.Actions actions = new CoverageScreen.Actions() {

            @Override
            public void next(List<String> specialties, boolean emergency, int km) {
                State.I.specialties.clear();
                if (specialties != null) {
                    State.I.specialties.addAll(specialties);
                }
                State.I.emergencyOptIn = emergency;
                State.I.coverageKm = km;
                showDocuments();
            }

            @Override
            public void back() {
                showProfile();
            }
        };

        show(
                new CoverageScreen(actions),
                "account",
                true
        );
    }

    // ---------------- DocumentsScreen (Step 3) ----------------

    private void showDocuments() {

        new SwingWorker<List<VerificationDocument>, Void>() {

            @Override
            protected List<VerificationDocument> doInBackground() {
                return api.getTechnicianDocuments();
            }

            @Override
            protected void done() {

                try {

                    List<VerificationDocument> documents = get();
                    syncDocumentState(documents);

                    DocumentsScreen.Actions actions = new DocumentsScreen.Actions() {

                        @Override
                        public void next() {
                            showPortfolio();
                        }

                        @Override
                        public void back() {
                            showCoverage();
                        }

                        @Override
                        public void refresh() {
                            showDocuments();
                        }

                        @Override
                        public void upload(
                                int index,
                                java.io.File file
                        ) {
                            uploadDocument(index, file);
                        }
                    };

                    show(
                            new DocumentsScreen(actions, documents),
                            "account",
                            true
                    );

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل المستندات",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void uploadDocument(
            int index,
            java.io.File file
    ) {

        String[] types = {
                "IdCard",
                "Certificate",
                "ExperienceProof"
        };

        if (index < 0 || index >= types.length) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "نوع المستند المحدد غير صحيح.",
                    "تعذر رفع المستند",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (file == null || !file.isFile()) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "اختَر ملفًا صالحًا قبل الرفع.",
                    "ملف غير صالح",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Long categoryId = null;
        if (index == 1) {
            if (technicianCategoryIds != null && technicianCategoryIds.size() == 1) {
                categoryId = technicianCategoryIds.get(0);
            } else {
                String defaultId = (technicianCategoryIds != null && !technicianCategoryIds.isEmpty())
                        ? String.valueOf(technicianCategoryIds.get(0))
                        : "1";
                String input = JOptionPane.showInputDialog(
                        frame,
                        "اكتب معرّف التخصص (Category ID) الخاص بالشهادة المهنية:",
                        defaultId
                );
                if (input == null || input.isBlank()) {
                    showDocuments();
                    return;
                }
                try {
                    categoryId = Long.parseLong(input.trim());
                } catch (NumberFormatException ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "معرّف التخصص لازم يكون رقمًا صحيحًا.",
                            "قيمة غير صحيحة",
                            JOptionPane.WARNING_MESSAGE
                    );
                    showDocuments();
                    return;
                }
            }
        }

        final Long selectedCategoryId = categoryId;

        new SwingWorker<VerificationDocument, Void>() {

            @Override
            protected VerificationDocument doInBackground() {

                return api.uploadTechnicianDocument(
                        types[index],
                        selectedCategoryId,
                        file.toPath()
                );
            }

            @Override
            protected void done() {

                try {

                    get();

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "تم رفع المستند إلى السيرفر."
                    );

                    showDocuments();

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "فشل رفع المستند",
                            JOptionPane.ERROR_MESSAGE
                    );

                    showDocuments();
                }
            }

        }.execute();
    }

    private void syncDocumentState(List<VerificationDocument> documents) {
        java.util.Arrays.fill(State.I.docFiles, null);
        if (documents == null) {
            return;
        }
        String[] types = {"IdCard", "Certificate", "ExperienceProof"};
        for (int i = 0; i < types.length; i++) {
            for (VerificationDocument doc : documents) {
                if (doc != null && types[i].equalsIgnoreCase(doc.docType())) {
                    State.I.docFiles[i] = doc.docType();
                    break;
                }
            }
        }
    }

    // ---------------- PortfolioScreen (Step 5) ----------------

    private void showPortfolio() {

        PortfolioScreen.Actions actions = new PortfolioScreen.Actions() {

            @Override
            public void next(List<String> entries) {
                State.I.certificates.clear();
                if (entries != null) {
                    for (String entry : entries) {
                        if (entry != null && !entry.isBlank()) {
                            String title = entry.split("\\|", 2)[0].trim();
                            if (!title.isEmpty()) {
                                State.I.certificates.add(title);
                            }
                        }
                    }
                }
                showOnboardingReview();
            }

            @Override
            public void back() {
                showDocuments();
            }
        };

        show(
                new PortfolioScreen(actions),
                "account",
                true
        );
    }

    // ---------------- ReviewScreen (Step 6) ----------------

    private void showOnboardingReview() {

        ReviewScreen.Actions actions = new ReviewScreen.Actions() {

            @Override
            public void submit() {
                State.I.verification = "review";
                showVerificationStatus();
            }

            @Override
            public void back() {
                showPortfolio();
            }
        };

        show(
                new ReviewScreen(actions),
                "account",
                true
        );
    }

    // ---------------- VerificationStatusScreen ----------------

    private void showVerificationStatus() {

        VerificationStatusScreen.Actions actions = new VerificationStatusScreen.Actions() {

            @Override
            public void nudge() {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame,
                        "إرسال تذكير مباشر غير متاح حاليًا من خلال الـAPI المتصل بالتطبيق."
                );
            }

            @Override
            public void previewUnverified() {
                showNotVerified();
            }

            @Override
            public void back() {
                loadDashboard();
            }
        };

        show(
                new VerificationStatusScreen(actions),
                "account",
                true
        );
    }

    private void showNotVerified() {

        NotVerifiedScreen.Actions actions = new NotVerifiedScreen.Actions() {

            @Override
            public void completeVerification() {
                showProfile();
            }

            @Override
            public void back() {
                showVerificationStatus();
            }
        };

        show(
                new NotVerifiedScreen(actions),
                "account",
                false
        );
    }

    // ---------------- Job APIs ----------------

    private void showJobsHub() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                List<ApiClient.TechnicianJobDto> jobs = api.getMyJobs();
                List<ApiClient.TechnicianOfferDto> offers = List.of();
                try {
                    offers = api.getMyOffers();
                } catch (RuntimeException ignored) {
                }
                return new Object[]{
                        jobs == null ? List.of() : jobs,
                        offers == null ? List.of() : offers
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] data = get();
                    List<ApiClient.TechnicianJobDto> jobs = (List<ApiClient.TechnicianJobDto>) data[0];
                    List<ApiClient.TechnicianOfferDto> offers = (List<ApiClient.TechnicianOfferDto>) data[1];

                    java.math.BigDecimal monthTotal = java.math.BigDecimal.ZERO;
                    int activeJobs = 0;
                    int pendingOffers = 0;
                    List<String[]> cards = new java.util.ArrayList<>();

                    for (ApiClient.TechnicianJobDto job : jobs) {
                        java.math.BigDecimal cost = jobCost(job);
                        if ("Completed".equalsIgnoreCase(job.status()) && isCurrentMonth(job.updatedAt())) {
                            monthTotal = monthTotal.add(cost);
                        }
                        if ("InProgress".equalsIgnoreCase(job.status()) || "Accepted".equalsIgnoreCase(job.status())) {
                            activeJobs++;
                            if (cards.size() < 2) {
                                boolean running = "InProgress".equalsIgnoreCase(job.status());
                                cards.add(new String[]{
                                        running ? "\u0642\u064a\u062f \u0627\u0644\u062a\u0646\u0641\u064a\u0630" : "\u0645\u0642\u0628\u0648\u0644",
                                        running ? "#E8F2FE" : "#ECFDF3",
                                        running ? "#002664" : "#1F8A5B",
                                        safe(job.title()),
                                        "\u0627\u0644\u0639\u0645\u064a\u0644: " + safe(job.clientName()) + " \u00b7 \u0637\u0644\u0628 #" + job.requestId()
                                });
                            }
                        }
                    }

                    for (ApiClient.TechnicianOfferDto offer : offers) {
                        if ("Pending".equalsIgnoreCase(offer.status())) {
                            pendingOffers++;
                            if (cards.size() < 2) {
                                cards.add(new String[]{
                                        "\u0645\u0633\u062a\u0646\u064a \u0631\u062f",
                                        "#FFF5E6",
                                        "#B45309",
                                        "\u0637\u0644\u0628 \u0631\u0642\u0645 #" + offer.requestId(),
                                        "\u0627\u0644\u0645\u062f\u0629 \u0627\u0644\u0645\u062a\u0648\u0642\u0639\u0629: " + offer.estimatedHours() + " \u0633\u0627\u0639\u0629 \u00b7 " + formatMoney(offer.price())
                                });
                            }
                        }
                    }

                    JobsHubScreen.Actions actions = new JobsHubScreen.Actions() {
                        @Override public void openOffers() { showOffers(); }
                        @Override public void openJobs() { showMyJobs(); }
                        @Override public void openEarnings() { showEarnings(); }
                    };

                    show(new JobsHubScreen(formatMoney(monthTotal), activeJobs, pendingOffers, cards, actions), "jobs", false);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0634\u063a\u0644\u064a \u0648\u0627\u0644\u0623\u0631\u0628\u0627\u062d",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void showMyJobs() {
        new SwingWorker<List<ApiClient.TechnicianJobDto>, Void>() {
            @Override
            protected List<ApiClient.TechnicianJobDto> doInBackground() {
                return api.getMyJobs();
            }

            @Override
            protected void done() {
                try {
                    List<ApiClient.TechnicianJobDto> jobs = get();
                    List<String[]> rows = new java.util.ArrayList<>();
                    if (jobs != null) {
                        for (ApiClient.TechnicianJobDto job : jobs) {
                            rows.add(new String[]{
                                    String.valueOf(job.requestId()),
                                    safe(job.title()),
                                    "\u0627\u0644\u0639\u0645\u064a\u0644: " + safe(job.clientName()) + " \u00b7 \u0637\u0644\u0628 #" + job.requestId(),
                                    formatMoney(jobCost(job)),
                                    jobStateArabic(job.status())
                            });
                        }
                    }

                    JobsScreen.Actions actions = new JobsScreen.Actions() {
                        @Override public void openJob(String title) { }
                        @Override public void openJobById(long requestId) { App.this.openJob(requestId); }
                        @Override public void filter(int index) { }
                        @Override public void openEarnings() { showEarnings(); }
                    };

                    show(new JobsScreen(rows, actions), "jobs", false);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0634\u063a\u0644 \u0627\u0644\u062d\u0627\u0644\u064a",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void showEarnings() {
        new SwingWorker<List<ApiClient.TechnicianJobDto>, Void>() {
            @Override
            protected List<ApiClient.TechnicianJobDto> doInBackground() {
                return api.getMyJobs();
            }

            @Override
            protected void done() {
                try {
                    List<ApiClient.TechnicianJobDto> jobs = get();
                    java.math.BigDecimal totalEarned = java.math.BigDecimal.ZERO;
                    java.math.BigDecimal monthEarned = java.math.BigDecimal.ZERO;
                    java.math.BigDecimal pendingEarned = java.math.BigDecimal.ZERO;
                    int completedCount = 0;
                    int monthCount = 0;
                    List<String[]> ledger = new java.util.ArrayList<>();

                    if (jobs != null) {
                        for (ApiClient.TechnicianJobDto job : jobs) {
                            java.math.BigDecimal cost = jobCost(job);
                            if ("Completed".equalsIgnoreCase(job.status())) {
                                totalEarned = totalEarned.add(cost);
                                completedCount++;
                                if (isCurrentMonth(job.updatedAt())) {
                                    monthEarned = monthEarned.add(cost);
                                    monthCount++;
                                }
                                ledger.add(new String[]{
                                        safe(job.title()) + " \u00b7 " + safe(job.clientName()),
                                        "\u0645\u0643\u062a\u0645\u0644 \u00b7 \u0637\u0644\u0628 #" + job.requestId(),
                                        "+ " + formatMoney(cost),
                                        "true"
                                });
                            } else if ("InProgress".equalsIgnoreCase(job.status()) || "Accepted".equalsIgnoreCase(job.status())) {
                                pendingEarned = pendingEarned.add(cost);
                                ledger.add(new String[]{
                                        safe(job.title()) + " \u00b7 " + safe(job.clientName()),
                                        jobStateArabic(job.status()) + " \u00b7 \u0637\u0644\u0628 #" + job.requestId(),
                                        formatMoney(cost),
                                        "false"
                                });
                            }
                        }
                    }

                    String monthNote = "\u0645\u0646 " + monthCount + " \u0634\u063a\u0644\u0627\u0646\u0627\u062a";
                    show(new EarningsScreen(
                            formatMoney(totalEarned),
                            formatMoney(monthEarned),
                            formatMoney(pendingEarned),
                            monthNote,
                            completedCount,
                            ledger,
                            () -> sal7ly.ui.components.AppDialog.showMessageDialog(
                                    frame,
                                    "\u062e\u062f\u0645\u0629 \u0637\u0644\u0628 \u0627\u0644\u062a\u062d\u0648\u064a\u0644 \u0627\u0644\u0628\u0646\u0643\u064a \u063a\u064a\u0631 \u0645\u062a\u0648\u0641\u0631\u0629 \u062d\u0627\u0644\u064a\u064b\u0627 \u0641\u064a \u0627\u0644\u0633\u064a\u0631\u0641\u0631.",
                                    "\u0637\u0644\u0628 \u062a\u062d\u0648\u064a\u0644",
                                    JOptionPane.INFORMATION_MESSAGE
                            )
                    ), "jobs", false);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0623\u0631\u0628\u0627\u062d",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private static java.math.BigDecimal jobCost(ApiClient.TechnicianJobDto job) {
        if (job == null) return java.math.BigDecimal.ZERO;
        if (job.totalCost() != null && job.totalCost().compareTo(java.math.BigDecimal.ZERO) > 0) {
            return job.totalCost();
        }
        return job.offerPrice() == null ? java.math.BigDecimal.ZERO : job.offerPrice();
    }

    private static String formatMoney(java.math.BigDecimal value) {
        java.math.BigDecimal amount = value == null ? java.math.BigDecimal.ZERO : value;
        java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols(java.util.Locale.US);
        return new java.text.DecimalFormat("#,##0.##", symbols).format(amount) + " \u062c.\u0645";
    }

    private static String jobStateArabic(String status) {
        if (status == null) return "";
        return switch (status) {
            case "InProgress", "2" -> "\u062c\u0627\u0631\u064a";
            case "Accepted", "1" -> "\u062c\u0627\u064a";
            case "Completed", "3" -> "\u0645\u0643\u062a\u0645\u0644";
            default -> status;
        };
    }

    private static boolean isCurrentMonth(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) return false;
        try {
            java.time.OffsetDateTime dt = java.time.OffsetDateTime.parse(isoDate);
            return java.time.YearMonth.from(dt).equals(java.time.YearMonth.now());
        } catch (Exception ex) {
            return false;
        }
    }
    private void askForJobId() {

        String value = JOptionPane.showInputDialog(
                frame,
                "اكتب رقم الطلب المسند إليك لعرض بيانات الشغل:",
                "رقم الطلب",
                JOptionPane.QUESTION_MESSAGE
        );

        if (value == null || value.isBlank()) {
            return;
        }

        try {

            long requestId = Long.parseLong(value.trim());

            openJob(requestId);

        } catch (NumberFormatException ex) {

            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "رقم الطلب لازم يكون عددًا صحيحًا."
            );
        }
    }

    /**
     * Opens the job tracking screen.
     *
     * App.compose() supplies the shared TopNav and Footer.
     * JobTrackingScreen only renders its own content.
     */
    private void openJob(long requestId) {

        JobTrackingScreen screen = new JobTrackingScreen(
                jobsApi,
                requestId,
                true,
                () -> showJobParts(requestId)
        );

        show(
                screen,
                "jobs",
                false
        );
    }

    // ---------------- Job parts and cost details ----------------

    private record JobBundle(
            JobDto job,
            AssignedJobAddressDto address,
            JobCostSummaryDto cost,
            List<JobPartDto> parts
    ) {
    }

    private void showJobParts(long requestId) {

        new SwingWorker<JobBundle, Void>() {

            @Override
            protected JobBundle doInBackground() {

                JobDto job = api.getJob(requestId);

                AssignedJobAddressDto address = null;
                JobCostSummaryDto cost = null;
                List<JobPartDto> parts = List.of();

                try {
                    address = api.getAssignedJobAddress(requestId);
                } catch (RuntimeException ignored) {
                    // Address may not be available for every job.
                }

                try {
                    cost = api.getJobCostSummary(requestId);
                } catch (RuntimeException ignored) {
                    // Cost summary may not be available yet.
                }

                try {
                    parts = api.getJobParts(requestId);
                } catch (RuntimeException ignored) {
                    // Keep the rest of the job information available.
                }

                return new JobBundle(
                        job,
                        address,
                        cost,
                        parts
                );
            }

            @Override
            protected void done() {

                try {

                    showJobPartsBundle(get());

                } catch (Exception ex) {

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل تفاصيل قطع الغيار",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void showJobPartsBundle(JobBundle bundle) {

        if (bundle == null || bundle.job() == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "لم يرجع السيرفر بيانات صالحة للطلب.",
                    "بيانات الطلب غير متاحة",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JobDto job = bundle.job();

        StringBuilder text = new StringBuilder();

        text.append("رقم الطلب: ")
                .append(job.requestId())

                .append("\nالعنوان: ")
                .append(safe(job.title()))

                .append("\nالحالة: ")
                .append(statusArabic(job.status()))

                .append("\nالفني: ")
                .append(safe(job.technicianName()))

                .append("\nالسعر المتفق عليه: ")
                .append(
                        job.acceptedPrice() == null
                                ? "—"
                                : job.acceptedPrice()
                );

        if (bundle.address() != null) {

            text.append("\n\nعنوان تنفيذ العمل:")
                    .append("\n")
                    .append(safe(bundle.address().street()))
                    .append(" ")
                    .append(safe(bundle.address().details()));
        }

        if (bundle.cost() != null) {

            text.append("\n\nملخص التكلفة:")
                    .append("\nسعر العرض: ")
                    .append(bundle.cost().offerPrice())

                    .append("\nقطع معتمدة: ")
                    .append(bundle.cost().approvedPartsTotal())

                    .append("\nقطع معلّقة: ")
                    .append(bundle.cost().pendingPartsTotal())

                    .append("\nالإجمالي: ")
                    .append(bundle.cost().totalCost());
        }

        text.append("\n\nقطع الغيار:");

        if (bundle.parts() == null || bundle.parts().isEmpty()) {

            text.append("\nلا توجد قطع غيار مسجلة.");

        } else {

            for (JobPartDto part : bundle.parts()) {

                text.append("\n#")
                        .append(part.id())
                        .append(" ")
                        .append(part.name())

                        .append(" — ")
                        .append(part.quantity())
                        .append(" × ")
                        .append(part.unitPrice())

                        .append(" — ")
                        .append(part.status());
            }
        }

        JTextArea area = new JTextArea(text.toString());

        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setColumns(48);
        area.setRows(16);

        Object[] options = {
                "تحديث",
                "إغلاق"
        };

        int selected = JOptionPane.showOptionDialog(
                frame,
                new javax.swing.JScrollPane(area),
                "قطع الغيار والتكلفة",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[1]
        );

        if (selected == 0) {
            showJobParts(job.requestId());
        }
    }

    // ---------------- Navigation ----------------

    private void onNavigate(String section) {

        if ("home".equals(section) && technicianId == 0) {
            openClientApp();
            return;
        }

        if (technicianId == 0) {
            showLogin();
            return;
        }

        switch (section) {

            case "incoming", "home" -> loadDashboard();

            case "emergency" -> loadEmergencies();

            case "account" -> showProfile();

            case "jobs" -> showJobsHub();

            case "offers" -> showOffers();

            default -> sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "لا توجد شاشة أو API متاح لهذا القسم في Swagger الحالي.",
                    "غير متاح",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void showOffers() {
        new SwingWorker<List<ApiClient.TechnicianOfferDto>, Void>() {
            @Override
            protected List<ApiClient.TechnicianOfferDto> doInBackground() {
                return api.getMyOffers();
            }

            @Override
            protected void done() {
                try {
                    List<ApiClient.TechnicianOfferDto> items = get();
                    State.I.offers.clear();
                    java.util.Map<String, ApiClient.TechnicianOfferDto> byTitle = new java.util.HashMap<>();

                    if (items != null) {
                        for (ApiClient.TechnicianOfferDto offer : items) {
                            String title = "\u0637\u0644\u0628 \u0631\u0642\u0645 #" + offer.requestId();
                            String note = (offer.note() == null || offer.note().isBlank())
                                    ? ""
                                    : " \u00b7 \u0645\u0644\u0627\u062d\u0638\u0629: " + offer.note().trim();
                            String meta = "\u0627\u0644\u0645\u062f\u0629 \u0627\u0644\u0645\u062a\u0648\u0642\u0639\u0629: "
                                    + offer.estimatedHours()
                                    + " \u0633\u0627\u0639\u0629"
                                    + note;
                            String price = (offer.price() == null ? "0" : offer.price().stripTrailingZeros().toPlainString())
                                    + " \u062c.\u0645";
                            String state = offerStatusArabic(offer.status());

                            State.I.offers.add(new State.Offer(title, meta, price, state));
                            byTitle.put(title, offer);
                        }
                    }

                    OffersScreen.Actions actions = new OffersScreen.Actions() {
                        @Override
                        public void openOffer(String title) {
                            ApiClient.TechnicianOfferDto selected = byTitle.get(title);
                            if (selected == null) {
                                return;
                            }
                            String details = title
                                    + "\n\u0627\u0644\u0633\u0639\u0631: "
                                    + (selected.price() == null ? "0" : selected.price().stripTrailingZeros().toPlainString())
                                    + " \u062c.\u0645"
                                    + "\n\u0627\u0644\u0645\u062f\u0629 \u0627\u0644\u0645\u062a\u0648\u0642\u0639\u0629: "
                                    + selected.estimatedHours()
                                    + " \u0633\u0627\u0639\u0629"
                                    + "\n\u0627\u0644\u062d\u0627\u0644\u0629: "
                                    + offerStatusArabic(selected.status())
                                    + ((selected.note() == null || selected.note().isBlank())
                                        ? ""
                                        : "\n\u0645\u0644\u0627\u062d\u0638\u0629: " + selected.note().trim());
                            sal7ly.ui.components.AppDialog.showMessageDialog(
                                    frame,
                                    details,
                                    "\u062a\u0641\u0627\u0635\u064a\u0644 \u0627\u0644\u0639\u0631\u0636",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        }

                        @Override
                        public void filter(int index) {
                            // OffersScreen filters State.I.offers internally.
                        }
                    };

                    show(new OffersScreen(actions), "offers", false);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0639\u0631\u0648\u0636",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private static String offerStatusArabic(String status) {
        if (status == null) {
            return "\u0645\u0641\u062a\u0648\u062d";
        }
        return switch (status) {
            case "Pending", "0" -> "\u0645\u0641\u062a\u0648\u062d";
            case "Accepted", "1" -> "\u0645\u0642\u0628\u0648\u0644";
            case "Rejected", "2" -> "\u0645\u0631\u0641\u0648\u0636";
            case "Withdrawn", "3" -> "\u0645\u0633\u062d\u0648\u0628";
            default -> status;
        };
    }
    private void showUnsupportedOffers() {

        sal7ly.ui.components.AppDialog.showMessageDialog(
                frame,
                "وظائف إرسال/استقبال عروض الأسعار غير متاحة لأن Swagger الحالي لا يحتوي على Offers endpoints.",
                "العروض غير متاحة",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------- General helpers ----------------

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String statusArabic(String status) {

        if (status == null) {
            return "غير معروف";
        }

        return switch (status) {

            case "Pending" -> "بانتظار فني";

            case "Accepted" -> "تم القبول";

            case "InProgress" -> "جاري التنفيذ";

            case "Completed" -> "مكتمل";

            case "Cancelled" -> "ملغي";

            default -> status;
        };
    }

    // ---------------- Main ----------------

    public static void main(String[] args) {

        try {

            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {

            Theme.load();
            TopNav.clientMode = false;
            TopNav.sessionName = null;

            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

            double fit = Math.min(
                    (screen.width * 0.94) / Theme.WIDTH,
                    (screen.height * 0.90) / Theme.HEIGHT
            );

            Theme.setScale(
                    Math.min(1.0, fit)
            );

            App app = new App();

            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}