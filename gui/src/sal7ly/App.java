package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.api.JobsApi;
import sal7ly.api.TokenStore;
import sal7ly.model.Models.*;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.TopNav;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.CoverageScreen;
import sal7ly.ui.screens.DocumentsScreen;
import sal7ly.ui.screens.EmergencyRequestsScreen;
import sal7ly.ui.screens.IdentityScreen;
import sal7ly.ui.screens.NotificationsScreen;
import sal7ly.ui.screens.NotVerifiedScreen;
import sal7ly.ui.screens.PortfolioScreen;
import sal7ly.ui.screens.ReviewScreen;
import sal7ly.ui.screens.VerificationStatusScreen;
import sal7ly.ui.screens.EarningsScreen;
import sal7ly.ui.screens.EmergencyQuoteSentScreen;
import sal7ly.ui.screens.JobsHubScreen;
import sal7ly.ui.screens.VerificationApprovedScreen;
import sal7ly.ui.screens.JobDetailsScreen;
import sal7ly.ui.screens.JobsScreen;
import sal7ly.ui.screens.OfferDetailsScreen;
import sal7ly.ui.screens.OffersScreen;
import sal7ly.ui.screens.ProfileScreen;
import sal7ly.ui.screens.TypeScreen;
import sal7ly.ui.screens.JobTrackingScreen;
import sal7ly.util.ErrorHandler;

import javax.swing.JFrame;
import javax.swing.JLabel;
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

    private final ApiClient api = new ApiClient(API_BASE_URL);

    // JobsApi uses the existing ApiClient instead of creating another HTTP client.
    private final JobsApi jobsApi = new JobsApi(api);

    private final JFrame frame = new JFrame("صلحلي | لوحة الفني");

    private final JPanel cards = new JPanel(
            new java.awt.CardLayout()
    );

    private JPanel current;

    private String pendingPhone = "";
    private String accountRole = "Technician";

    private long technicianId;
    private boolean editProfile;

    public App() {

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

        if (current != null) {
            cards.remove(current);
        }

        current = page;

        cards.add(page, "page");

        cards.revalidate();
        cards.repaint();

        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    // ---------------- Authentication screens ----------------

    private void showLogin() {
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

    private <T> void runAuth(
            AuthScreen screen,
            Task<T> task,
            Success<T> success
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
                    screen.showError(ErrorHandler.messageOf(ex));
                }
            }

        }.execute();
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
                auth -> acceptTechnicianSession(from, auth)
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
        show(new TypeScreen(this), "account", true);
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

            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "حساب العميل يتم تشغيله من تطبيق العميل.",
                    "نوع حساب مختلف",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        accountRole = role;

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
            public void openRequest(String requestTitle) {

                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame,
                        requestTitle,
                        "طلب وارد",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            @Override
            public void openRequest(OpenRequestFeedItemDto request) {

                String description = request.description() == null
                        ? ""
                        : request.description();

                String message = "رقم الطلب: " + request.id()
                        + "\nالعنوان: " + safe(request.title())
                        + "\nالقسم: " + safe(request.categoryNameEn())
                        + "\nالمدينة: " + safe(request.cityNameEn())
                        + "\nطوارئ: " + (request.isEmergency() ? "نعم" : "لا")
                        + "\nالوصف: " + description;

                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame,
                        message,
                        "تفاصيل الطلب الوارد",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        };
    }

    // ---------------- ProfileScreen ----------------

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

    private void syncState(TechnicianProfile profile) {
        if (profile == null) {
            return;
        }
        if (profile.fullName() != null && !profile.fullName().isBlank()) {
            sal7ly.State.I.name = profile.fullName();
            sal7ly.State.I.cardHolder = profile.fullName();
        }
        if (profile.bio() != null) {
            sal7ly.State.I.bio = profile.bio();
        }
        sal7ly.State.I.emergencyOptIn = profile.acceptsEmergencies();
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
                    sal7ly.State.I.bio = safe(bio);
                    sal7ly.State.I.emergencyOptIn = acceptsEmergencies;

               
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

    // ---------------- Onboarding wizard steps 2..6 ----------------

    private void showCoverage() {

        CoverageScreen.Actions actions = new CoverageScreen.Actions() {

            @Override
            public void next(
                    List<String> specialties,
                    boolean emergency,
                    int km
            ) {
                sal7ly.State.I.specialties.clear();
                if (specialties != null) {
                    sal7ly.State.I.specialties.addAll(specialties);
                }
                sal7ly.State.I.emergencyOptIn = emergency;
                sal7ly.State.I.coverageKm = km;
                showIdentity();
            }

            @Override
            public void back() {
                showProfile();
            }
        };

        show(new CoverageScreen(actions), "account", false);
    }

    private void showIdentity() {

        IdentityScreen.Actions actions = new IdentityScreen.Actions() {

            @Override
            public void next() {
                showDocuments();
            }

            @Override
            public void back() {
                showCoverage();
            }
        };

        show(new IdentityScreen(actions), "account", false);
    }

    private void showPortfolio() {

        PortfolioScreen.Actions actions = new PortfolioScreen.Actions() {

            @Override
            public void next(List<String> entries) {
                sal7ly.State.I.certificates.clear();
                if (entries != null) {
                    for (String entry : entries) {
                        if (entry != null && !entry.isBlank()) {
                            String title = entry.split("\\|", 2)[0].trim();
                            if (!title.isEmpty()) {
                                sal7ly.State.I.certificates.add(title);
                            }
                        }
                    }
                }
                showReview();
            }

            @Override
            public void back() {
                showDocuments();
            }
        };

        show(new PortfolioScreen(actions), "account", false);
    }

    private void showReview() {

        ReviewScreen.Actions actions = new ReviewScreen.Actions() {

            @Override
            public void submit() {
                sal7ly.State.I.verification = "review";
                showVerificationStatus();
            }

            @Override
            public void back() {
                showPortfolio();
            }
        };

        show(new ReviewScreen(actions), "account", false);
    }

    private void showVerificationStatus() {

        VerificationStatusScreen.Actions actions = new VerificationStatusScreen.Actions() {

            @Override
            public void nudge() {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        frame,
                        "تم إرسال طلب تذكير لمراجعة التوثيق."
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

        show(new VerificationStatusScreen(actions), "account", false);
    }

    private void showNotVerified() {

        NotVerifiedScreen.Actions actions = new NotVerifiedScreen.Actions() {

            @Override
            public void completeVerification() {
                showProfile();
            }

            @Override
            public void back() {
                loadDashboard();
            }
        };

        show(new NotVerifiedScreen(actions), "account", false);
    }

    // ---------------- DocumentsScreen ----------------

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
                    if (documents != null) {
                        for (VerificationDocument document : documents) {
                            if (document == null || document.docType() == null) {
                                continue;
                            }
                            switch (document.docType()) {
                                case "IdCard" -> sal7ly.State.I.docFiles[0] = "مرفوع على السيرفر";
                                case "Certificate" -> sal7ly.State.I.docFiles[1] = "مرفوع على السيرفر";
                                case "ExperienceProof" -> sal7ly.State.I.docFiles[2] = "مرفوع على السيرفر";
                                default -> {
                                }
                            }
                        }
                    }

                    DocumentsScreen.Actions actions = new DocumentsScreen.Actions() {

                        @Override
                        public void next() {
                            showPortfolio();
                        }

                        @Override
                        public void back() {
                            showIdentity();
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
                            false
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

        new SwingWorker<VerificationDocument, Void>() {

            @Override
            protected VerificationDocument doInBackground() {

                return api.uploadTechnicianDocument(
                        types[index],
                        null,
                        file.toPath()
                );
            }

            @Override
            protected void done() {

                try {

                    get();
                    if (index >= 0 && index < sal7ly.State.I.docFiles.length && file != null) {
                        sal7ly.State.I.docFiles[index] = file.getName();
                    }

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

    // ---------------- Job APIs ----------------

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

        switch (section) {

            case "incoming", "home" -> loadDashboard();

            case "emergency" -> loadEmergencies();

            case "account" -> showProfile();

            case "jobs" -> askForJobId();

            case "offers" -> showUnsupportedOffers();

            default -> sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "لا توجد شاشة أو API متاح لهذا القسم في Swagger الحالي.",
                    "غير متاح",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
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