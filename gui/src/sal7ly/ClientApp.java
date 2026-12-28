
package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.api.RequestDto;
import sal7ly.api.TokenStore;

import sal7ly.model.Models.AuthResponse;
import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.CityDto;
import sal7ly.model.Models.CreateReviewRequest;
import sal7ly.model.Models.CreateEmergencyRequest;
import sal7ly.model.Models.EmergencyRequestDto;
import sal7ly.model.Models.EmergencyServiceDto;
import sal7ly.model.Models.PagedResult;
import sal7ly.model.Models.RegisterRequest;
import sal7ly.model.Models.RepairRequestDetailsDto;
import sal7ly.model.Models.RepairRequestSummaryDto;
import sal7ly.model.Models.ResendOtpRequest;
import sal7ly.model.Models.ResetPasswordRequest;
import sal7ly.model.Models.VerifyOtpRequest;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Logo;
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.LandingScreen;
import sal7ly.ui.screens.NewRequestPanel;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Client entry point backed by the real Fix It for Me API.
 */
public class ClientApp implements AuthScreen.Actions, TypeScreen.Actions {

    private static final String API_BASE_URL = System.getProperty(
            "sal7ly.api.baseUrl",
            "http://localhost:5159"
    );

    /*
     * Kept for the existing emergency flow.
     * Normal repair requests now use the city selected from GET /api/cities.
     */
    private static final Long CITY_ID =
            Long.getLong("sal7ly.cityId");

    private final ApiClient api = new ApiClient(API_BASE_URL);

    private final JFrame frame = new JFrame("صلحلي");

    private final JPanel cards = new JPanel(
            new java.awt.GridBagLayout()
    );

    private java.util.function.Supplier<JPanel> factory;

    private String section = "account";

    private boolean onLanding = false;

    private javax.swing.JScrollPane landingScroll;

    private LandingScreen landingScreen;

    private List<CategoryDto> catalogCategories;

    private List<CityDto> catalogCities;

    private SwingWorker<List<CategoryDto>, Void> categoriesWorker;

    private SwingWorker<List<CityDto>, Void> citiesWorker;

    private boolean openRequestAfterCatalogLoad;

    private double landingRatio = 0;

    private final javax.swing.Timer resizeTimer =
            new javax.swing.Timer(200, null);

    private String role = "Client";

    private String pendingPhone = "";

    private Long pendingCategoryId;

    private AuthResponse currentUser;

    private String accountName;

    public ClientApp() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setIconImages(Logo.appIcons());
        frame.setMinimumSize(new Dimension(700, 520));

        cards.setBackground(Theme.PAGE);
        frame.setContentPane(cards);

        goLanding();
        frame.pack();

        resizeTimer.addActionListener(e -> refit());
        resizeTimer.setRepeats(false);

        frame.addComponentListener(
                new java.awt.event.ComponentAdapter() {
                    @Override
                    public void componentResized(
                            java.awt.event.ComponentEvent e
                    ) {
                        resizeTimer.restart();
                    }
                }
        );
    }

    // ============================================================
    // Screen navigation / rendering
    // ============================================================

    private void show(
            java.util.function.Supplier<JPanel> screen
    ) {
        show(screen, "account");
    }

    private void show(
            java.util.function.Supplier<JPanel> screen,
            String activeSection
    ) {
        factory = screen;
        onLanding = false;
        onChooser = false;
        section = activeSection;

        render();
    }

    private void render() {
        sal7ly.ui.components.TopNav.sessionName =
                TokenStore.get() == null || currentUser == null
                        ? null
                        : accountName != null
                        ? accountName
                        : currentUser.user().fullName();

        if (onLanding) {
            renderLanding();
            return;
        }

        JPanel content = factory.get();

        // NewRequestPanel already contains its own TopNav and Footer.
        JPanel page = content instanceof NewRequestPanel
                ? content
                : App.compose(
                content,
                section,
                true,
                this::onNavigate
        );

        cards.removeAll();
        cards.add(page);
        cards.revalidate();
        cards.repaint();
    }

    /**
     * Rebuilds the current screen at the scale that fits the window.
     */
    private void refit() {
        if (onChooser) return;
        Dimension d = cards.getSize();

        if (d.width < 100 || d.height < 100) {
            return;
        }

        double fit;

        if (onLanding) {
            fit = (d.width - 18) / (double) Theme.WIDTH;
        } else {
            fit = Math.min(
                    d.width / (double) Theme.WIDTH,
                    d.height / (double) Theme.HEIGHT
            );
        }

        fit = Math.max(0.5, Math.min(fit, 1.5));

        if (Math.abs(fit - Theme.scale()) < 0.01) {
            return;
        }

        if (onLanding && landingScroll != null) {
            landingRatio =
                    landingScroll.getViewport().getViewPosition().y
                            / (double) Theme.px(LandingScreen.HEIGHT);
        }

        Theme.setScale(fit);
        render();
    }

    // ============================================================
    // Landing page
    // ============================================================

    public void goLanding() {
        onLanding = true;
        onChooser = false;
        landingRatio = 0;

        renderLanding();
    }

    private void renderLanding() {
        LandingScreen screen = new LandingScreen(landingActions);

        landingScreen = screen;

        if (catalogCategories != null) {
            screen.setCategories(catalogCategories);
        }

        screen.setPreferredSize(
                new Dimension(
                        Theme.px(Theme.WIDTH),
                        Theme.px(LandingScreen.HEIGHT)
                )
        );

        javax.swing.JScrollPane scroll =
                new javax.swing.JScrollPane(
                        screen,
                        javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                        javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
                );

        scroll.setBorder(null);

        scroll.getVerticalScrollBar().setUnitIncrement(
                Theme.px(60)
        );

        scroll.setPreferredSize(
                new Dimension(
                        Theme.px(Theme.WIDTH) + 18,
                        Theme.px(Theme.HEIGHT)
                )
        );

        landingScroll = scroll;

        java.awt.GridBagConstraints constraints =
                new java.awt.GridBagConstraints();

        constraints.fill = java.awt.GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;

        cards.removeAll();
        cards.add(scroll, constraints);
        cards.revalidate();
        cards.repaint();

        // The Swagger document declares Bearer authentication globally.
        // Do not request the catalog before the user has an authenticated session.
        if (catalogCategories == null && TokenStore.get() != null) {
            ensureCategoriesLoaded(false);
        }

        int y = (int) Math.round(
                landingRatio * Theme.px(LandingScreen.HEIGHT)
        );

        SwingUtilities.invokeLater(
                () -> scroll.getViewport().setViewPosition(
                        new java.awt.Point(0, y)
                )
        );
    }

    private final LandingScreen.Actions landingActions =
            new LandingScreen.Actions() {

                @Override
                public void login() {
                    goLogin();
                }

                @Override
                public void postRequest() {
                    if (TokenStore.get() == null) {
                        goLogin();
                    } else {
                        openNewRequest();
                    }
                }

                @Override
                public void joinAsTechnician() {
                    chooseRole("Technician");
                }

                @Override
                public void emergency() {
                    if (TokenStore.get() == null) {
                        goLogin();
                    } else {
                        openEmergencySafety();
                    }
                }

                @Override
                public void browseStore() {
                    later(
                            "متجر قطع الغيار",
                            "لا يوجد Store API في Swagger الحالي"
                    );
                }

                @Override
                public void browseCategories() {
                    openNewRequest();
                }

                @Override
                public void browseCategory(long categoryId) {
                    openNewRequest(categoryId);
                }

                @Override
                public void scrollTo(int designY) {
                    if (landingScroll != null) {
                        landingScroll.getViewport().setViewPosition(
                                new java.awt.Point(
                                        0,
                                        Theme.px(designY)
                                )
                        );
                    }
                }
            };

    // ============================================================
    // Catalog loading
    // ============================================================

    private void ensureCategoriesLoaded(
            boolean openRequestAfterLoad
    ) {
        if (catalogCategories != null) {
            if (openRequestAfterLoad) {
                showNewRequestPanel(catalogCategories);
            }

            return;
        }

        if (openRequestAfterLoad) {
            openRequestAfterCatalogLoad = true;
        }

        if (categoriesWorker != null) {
            return;
        }

        categoriesWorker = new SwingWorker<>() {

            @Override
            protected List<CategoryDto> doInBackground() {
                return api.getCategories();
            }

            @Override
            protected void done() {
                categoriesWorker = null;

                try {
                    catalogCategories = get();

                    if (catalogCategories == null) {
                        catalogCategories = List.of();
                    }

                    if (landingScreen != null) {
                        landingScreen.setCategories(
                                catalogCategories
                        );
                    }

                    if (openRequestAfterCatalogLoad) {
                        showNewRequestPanel(catalogCategories);
                    }

                } catch (Exception ex) {
                    if (landingScreen != null) {
                        landingScreen.setCategories(List.of());
                    }

                    if (openRequestAfterCatalogLoad) {
                        sal7ly.ui.components.AppDialog.showMessageDialog(
                                frame,
                                ErrorHandler.messageOf(ex),
                                "تعذر تحميل الأقسام",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } finally {
                    openRequestAfterCatalogLoad = false;
                }
            }
        };

        categoriesWorker.execute();
    }

    // ============================================================
    // City loading
    // ============================================================

    /**
     * Loads the city list from GET /api/cities.
     *
     * The endpoint requires authentication, so this method is called
     * only after the client has logged in.
     */
    private void showNewRequestPanel(
            List<CategoryDto> categories
    ) {
        if (catalogCities != null) {
            openNewRequestPanelWithCities(categories);
            return;
        }

        if (citiesWorker != null) {
            return;
        }

        citiesWorker = new SwingWorker<>() {

            @Override
            protected List<CityDto> doInBackground() {
                return api.getCities();
            }

            @Override
            protected void done() {
                citiesWorker = null;

                try {
                    catalogCities = get();

                    if (catalogCities == null
                            || catalogCities.isEmpty()) {

                        throw new IllegalStateException(
                                "لم يتم العثور على مدن متاحة."
                        );
                    }

                    openNewRequestPanelWithCities(categories);

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل المدن",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        citiesWorker.execute();
    }

    private void openNewRequestPanelWithCities(
            List<CategoryDto> categories
    ) {
        Long selectedCategory = pendingCategoryId;
        pendingCategoryId = null;

        show(
                () -> new NewRequestPanel(
                        this::onNavigate,
                        categories,

                        new NewRequestPanel.CatalogActions() {

                            @Override
                            public List<sal7ly.model.Models.ServiceDto>
                            getServices(long categoryId) {
                                return api.getServices(categoryId);
                            }

                            @Override
                            public sal7ly.model.Models.ServiceDto
                            getService(int serviceId) {
                                return api.getService(serviceId);
                            }
                        },

                        catalogCities,
                        CITY_ID,
                        api::createRepairRequest,
                        selectedCategory
                ),
                "orders"
        );
    }

    // ============================================================
    // New request navigation
    // ============================================================

    private void openNewRequest() {
        openNewRequest(null);
    }

    private void openNewRequest(Long initialCategoryId) {
        if (TokenStore.get() == null) {
            goLogin();
            return;
        }

        pendingCategoryId = initialCategoryId;

        ensureCategoriesLoaded(true);
    }

    // ============================================================
    // Emergency flow
    // ============================================================

    private record EmergencyLookup(
            List<CategoryDto> categories,
            List<EmergencyServiceDto> services
    ) {}

    private void openEmergencyRequest() {
        if (TokenStore.get() == null) {
            goLogin();
            return;
        }

        new SwingWorker<EmergencyLookup, Void>() {

            @Override
            protected EmergencyLookup doInBackground() {
                return new EmergencyLookup(
                        api.getCategories(),
                        api.getEmergencyServices()
                );
            }

            @Override
            protected void done() {
                try {
                    EmergencyLookup lookup = get();

                    catalogCategories = lookup.categories() == null
                            ? List.of()
                            : lookup.categories();

                    if (landingScreen != null) {
                        landingScreen.setCategories(
                                catalogCategories
                        );
                    }

                    if (catalogCategories.isEmpty()) {
                        sal7ly.ui.components.AppDialog.showMessageDialog(
                                frame,
                                "لا توجد أقسام متاحة لطلب الطوارئ."
                        );
                        return;
                    }

                    List<CategoryDto> cats = catalogCategories;

                    show(
                            () -> new sal7ly.ui.screens.EmergencyRequestScreen(
                                    cats,
                                    lookup.services(),
                                    ClientApp.this::sendEmergency,
                                    ClientApp.this::openEmergencySafety
                            ),
                            "emergency"
                    );

                } catch (NumberFormatException ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "اكتب Latitude وLongitude كأرقام صحيحة."
                    );

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل بيانات الطوارئ",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void sendEmergency(
            sal7ly.ui.screens.EmergencyRequestScreen.Form form
    ) {
        if (CITY_ID == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "City ID is missing (-Dsal7ly.cityId)."
            );
            return;
        }

        sal7ly.model.Models.CreateRepairRequestDto body =
                new sal7ly.model.Models.CreateRepairRequestDto(
                        CITY_ID,
                        form.categoryId(),
                        form.description(),
                        true,
                        Integer.valueOf(form.hazard() + 1),
                        new sal7ly.model.Models.RequestAddressDto(
                                form.street(),
                                form.building(),
                                null,
                                null,
                                null,
                                null
                        )
                );

        new SwingWorker<RepairRequestDetailsDto, Void>() {

            @Override
            protected RepairRequestDetailsDto doInBackground() {
                return api.createRepairRequest(body);
            }

            @Override
            protected void done() {
                try {
                    long id = get().id();

                    show(
                            () -> new sal7ly.ui.screens.EmergencySentScreen(
                                    id,
                                    ClientApp.this::loadRequests,
                                    ClientApp.this::showHome
                            ),
                            "emergency"
                    );

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "فشل الإرسال",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void createEmergency(
            CreateEmergencyRequest body
    ) {
        new SwingWorker<EmergencyRequestDto, Void>() {

            @Override
            protected EmergencyRequestDto doInBackground() {
                return api.createEmergency(body);
            }

            @Override
            protected void done() {
                try {
                    EmergencyRequestDto result = get();

                    int choice =
                            sal7ly.ui.components.AppDialog.showConfirmDialog(
                                    frame,
                                    "تم إرسال طلب الطوارئ. رقم الطلب: "
                                            + result.id()
                                            + "\nالحالة: "
                                            + statusArabic(result.status())
                                            + "\nهل تريد تحديث تفاصيل الطلب من السيرفر؟",
                                    "تم إرسال الطلب",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.INFORMATION_MESSAGE
                            );

                    if (choice == JOptionPane.YES_OPTION) {
                        loadEmergencyDetails(result.id());
                    }

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "فشل إرسال طلب الطوارئ",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void loadEmergencyDetails(int emergencyId) {
        new SwingWorker<EmergencyRequestDto, Void>() {

            @Override
            protected EmergencyRequestDto doInBackground() {
                return api.getEmergency(emergencyId);
            }

            @Override
            protected void done() {
                try {
                    EmergencyRequestDto details = get();

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "رقم الطلب: " + details.id()
                                    + "\nالحالة: "
                                    + statusArabic(details.status())
                                    + "\nالوصف: "
                                    + safe(details.description())
                                    + "\nالعنوان: "
                                    + safe(details.address())
                                    + "\nتاريخ الإنشاء: "
                                    + safe(details.createdAt()),
                            "تفاصيل طلب الطوارئ",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex),
                            "تعذر تحميل تفاصيل الطوارئ",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    // ============================================================
    // Authentication navigation
    // ============================================================

    public void goRoleChooser() {
        showChooser(this::goLogin, this::openTechApp, this::openAdminApp);
    }

    public void goLogin() {
        show(
                () -> new AuthScreen(
                        AuthScreen.Mode.LOGIN,
                        this,
                        null,
                        false
                )
        );
    }

    public void goAccountType() {
        showChooser(() -> chooseRole("Client"), () -> chooseRole("Technician"), this::openAdminApp);
    }

    private void showChooser(Runnable onClient, Runnable onTech, Runnable onAdmin) {
        factory = () -> Launcher.buildChooserPanel(onClient, onTech, onAdmin, this::goLanding);
        onLanding = false;
        onChooser = true;
        section = "account";
        render();
    }

    private void openTechApp() {
        sal7ly.ui.components.TopNav.clientMode = false;
        frame.dispose();
        App.main(new String[0]);
    }

    private void openAdminApp() {
        sal7ly.ui.components.TopNav.clientMode = false;
        frame.dispose();
        AdminApp.main(new String[0]);
    }

    public void goRecovery() {
        show(
                () -> new AuthScreen(
                        AuthScreen.Mode.RECOVERY,
                        this,
                        null,
                        false
                )
        );
    }

    public void goSignupForm() {
        show(
                () -> new AuthScreen(
                        AuthScreen.Mode.SIGNUP,
                        this,
                        null,
                        "Technician".equals(role)
                )
        );
    }

    @Override
    public void chooseRole(String selectedRole) {
        role = selectedRole;
        goSignupForm();
    }

    private void goVerifySignup() {
        String phone = pendingPhone;

        show(
                () -> new AuthScreen(
                        AuthScreen.Mode.VERIFY_SIGNUP,
                        this,
                        phone,
                        "Technician".equals(role)
                )
        );
    }

    private void goVerifyRecovery() {
        String phone = pendingPhone;

        show(
                () -> new AuthScreen(
                        AuthScreen.Mode.VERIFY_RECOVERY,
                        this,
                        phone,
                        false
                )
        );
    }

    // ============================================================
    // Background task helper
    // ============================================================

    private interface Task<T> {
        T call() throws Exception;
    }

    private interface Ok<T> {
        void accept(T value);
    }

    private <T> void run(
            AuthScreen screen,
            Task<T> task,
            Ok<T> onSuccess
    ) {
        new SwingWorker<T, Void>() {

            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());

                } catch (Exception ex) {
                    screen.setBusy(false);
                    screen.showError(ErrorHandler.messageOf(ex));
                }
            }
        }.execute();
    }

    // ============================================================
    // Real authentication operations
    // ============================================================

    @Override
    public void login(
            AuthScreen from,
            String phone,
            String password
    ) {
        run(
                from,
                () -> api.login(phone, password),
                this::onLoggedIn
        );
    }

    @Override
    public void submitSignup(
            AuthScreen from,
            String name,
            String phone,
            String email,
            String password
    ) {
        run(
                from,
                () -> {
                    api.register(
                            new RegisterRequest(
                                    name,
                                    phone,
                                    email,
                                    password,
                                    role
                            )
                    );

                    return Boolean.TRUE;
                },
                ignored -> {
                    pendingPhone = phone;
                    goVerifySignup();
                }
        );
    }

    @Override
    public void submitRecovery(
            AuthScreen from,
            String phone
    ) {
        run(
                from,
                () -> {
                    // The API exposes resend-otp with purpose ResetPassword
                    // as the OTP request operation.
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
                    goVerifyRecovery();
                }
        );
    }

    @Override
    public void verifySignup(
            AuthScreen from,
            String code
    ) {
        run(
                from,
                () -> api.verifyOtp(
                        new VerifyOtpRequest(
                                pendingPhone,
                                code,
                                "Register"
                        )
                ),
                this::onLoggedIn
        );
    }

    @Override
    public void resetPassword(
            AuthScreen from,
            String code,
            String newPassword
    ) {
        run(
                from,
                () -> {
                    api.resetPassword(
                            new ResetPasswordRequest(
                                    pendingPhone,
                                    code,
                                    newPassword
                            )
                    );

                    api.clearSession();

                    return Boolean.TRUE;
                },
                ignored -> {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "تم تغيير كلمة المرور بنجاح. سجّل الدخول الآن.",
                            "تم بنجاح",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    goLogin();
                }
        );
    }

    @Override
    public void resendCode(AuthScreen from) {
        String purpose =
                from.mode() == AuthScreen.Mode.VERIFY_SIGNUP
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
                            "تم طلب إرسال كود جديد.",
                            "إعادة إرسال الكود",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {
                    from.showError(ErrorHandler.messageOf(ex));
                }
            }
        }.execute();
    }

    private void onLoggedIn(AuthResponse auth) {
        currentUser = auth;
        accountName = null;

        if (auth == null || auth.user() == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "استجابة تسجيل الدخول لا تحتوي على بيانات المستخدم.",
                    "استجابة غير مكتملة",
                    JOptionPane.WARNING_MESSAGE
            );

            api.clearSession();
            goLanding();
            return;
        }

        if (!"Client".equals(auth.user().role())) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    frame,
                    "هذا التطبيق مخصص لحساب العميل. "
                            + "لتشغيل حساب الفني افتح تطبيق الفني وسجّل الدخول هناك.",
                    "نوع الحساب غير مناسب",
                    JOptionPane.WARNING_MESSAGE
            );

            api.clearSession();
            goLanding();
            return;
        }

        // Load the catalog only after authentication.
        ensureCategoriesLoaded(false);

        loadRequests();
    }

    // ============================================================
    // Client requests
    // ============================================================

    private final RequestsScreen.Actions requestActions =
            new RequestsScreen.Actions() {

                @Override
                public void newRequest() {
                    openNewRequest();
                }

                @Override
                public void openOffers(RequestDto request) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "عرض العروض غير متاح حاليًا؛ "
                                    + "الـBackend لا يوفّر Offers API في Swagger الحالي.",
                            "العروض غير متاحة",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }

                @Override
                public void cancelRequest(RequestDto request) {
                    int choice =
                            sal7ly.ui.components.AppDialog.showConfirmDialog(
                                    frame,
                                    "هل تريد إلغاء الطلب رقم "
                                            + request.id
                                            + "؟",
                                    "تأكيد الإلغاء",
                                    JOptionPane.YES_NO_OPTION
                            );

                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }

                    new SwingWorker<Boolean, Void>() {

                        @Override
                        protected Boolean doInBackground() {
                            api.cancelClientRequest(
                                    request.id,
                                    "Cancelled by client"
                            );

                            return Boolean.TRUE;
                        }

                        @Override
                        protected void done() {
                            try {
                                get();

                                sal7ly.ui.components.AppDialog.showMessageDialog(
                                        frame,
                                        "تم إلغاء الطلب."
                                );

                                loadRequests();

                            } catch (Exception ex) {
                                sal7ly.ui.components.AppDialog.showMessageDialog(
                                        frame,
                                        ErrorHandler.messageOf(ex),
                                        "تعذر إلغاء الطلب",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }
                        }
                    }.execute();
                }

                @Override
                public void trackRequest(RequestDto request) {
                    new SwingWorker<RepairRequestDetailsDto, Void>() {

                        @Override
                        protected RepairRequestDetailsDto doInBackground() {
                            return api.getClientRequest(request.id);
                        }

                        @Override
                        protected void done() {
                            try {
                                RepairRequestDetailsDto details = get();

                                var where = details.address();

                                String street = where == null
                                        ? ""
                                        : safe(where.street());

                                String building = where == null
                                        ? ""
                                        : safe(where.building());

                                show(
                                        () -> new sal7ly.ui.screens.ClientRequestDetailsScreen(
                                                details.id(),
                                                statusArabic(details.status()),
                                                safe(details.description()),
                                                street,
                                                building,
                                                ClientApp.this::loadRequests
                                        ),
                                        "orders"
                                );

                            } catch (Exception ex) {
                                sal7ly.ui.components.AppDialog.showMessageDialog(
                                        frame,
                                        ErrorHandler.messageOf(ex),
                                        "تعذر تحميل الطلب",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }
                        }
                    }.execute();
                }

                @Override
                public void reviewRequest(RequestDto request) {
                    openReview(request);
                }

                @Override
                public void retry() {
                    loadRequests();
                }
            };

    // ============================================================
    // Account operations
    // ============================================================

    private void changePassword() {
        int choice =
                sal7ly.ui.components.AppDialog.showConfirmDialog(
                        frame,
                        "هنبعت كود تأكيد على موبايلك، نكمل؟",
                        "",
                        JOptionPane.YES_NO_OPTION
                );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String phone = currentUser.user().phone();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() {
                api.resendOtp(
                        new ResendOtpRequest(
                                phone,
                                "ResetPassword"
                        )
                );

                return Boolean.TRUE;
            }

            @Override
            protected void done() {
                try {
                    get();

                    pendingPhone = phone;
                    goVerifyRecovery();

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex)
                    );
                }
            }
        }.execute();
    }

    private void openEditAccount() {
        new SwingWorker<ApiClient.AccountInfo, Void>() {

            @Override
            protected ApiClient.AccountInfo doInBackground() {
                return api.getAccount();
            }

            @Override
            protected void done() {
                try {
                    var info = get();

                    show(
                            () -> new sal7ly.ui.screens.EditAccountScreen(
                                    info.fullName(),
                                    info.email(),
                                    ClientApp.this::saveAccount,
                                    () -> onNavigate("account")
                            ),
                            "account"
                    );

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex)
                    );
                }
            }
        }.execute();
    }

    private void saveAccount(
            String name,
            String email
    ) {
        new SwingWorker<ApiClient.AccountInfo, Void>() {

            @Override
            protected ApiClient.AccountInfo doInBackground() {
                return api.updateAccount(
                        new ApiClient.AccountInfo(name, email)
                );
            }

            @Override
            protected void done() {
                try {
                    accountName = get().fullName();
                    onNavigate("account");

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            ErrorHandler.messageOf(ex)
                    );
                }
            }
        }.execute();
    }

    // ============================================================
    // Home / requests
    // ============================================================

    private void openEmergencySafety() {
        show(
                () -> new sal7ly.ui.screens.EmergencySafetyScreen(
                        this::openEmergencyRequest
                ),
                "emergency"
        );
    }

    private void showHome() {
        show(
                () -> new sal7ly.ui.screens.ClientHomeScreen(
                        () -> api.getClientRequests(1, 100),
                        r -> requestActions.trackRequest(
                                toRequestDto(r)
                        ),
                        this::openNewRequest,
                        this::loadRequests
                ),
                "home"
        );
    }

    private void loadRequests() {
        show(RequestsScreen::loading, "orders");

        new SwingWorker<List<RequestDto>, Void>() {

            @Override
            protected List<RequestDto> doInBackground() {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                PagedResult<RepairRequestSummaryDto> result =
                        api.getClientRequests(1, 100);

                List<RequestDto> requests = new ArrayList<>();

                if (result != null && result.items() != null) {
                    for (RepairRequestSummaryDto item : result.items()) {
                        requests.add(toRequestDto(item));
                    }
                }

                return requests;
            }

            @Override
            protected void done() {
                try {
                    if (!"orders".equals(section)) {
                        return;
                    }

                    List<RequestDto> requests = get();

                    show(
                            () -> new RequestsScreen(
                                    requests,
                                    requestActions
                            ),
                            "orders"
                    );

                } catch (Exception ex) {
                    String message = ErrorHandler.messageOf(ex);

                    show(
                            () -> RequestsScreen.error(
                                    message,
                                    requestActions
                            ),
                            "orders"
                    );
                }
            }
        }.execute();
    }

    private static RequestDto toRequestDto(
            RepairRequestSummaryDto item
    ) {
        String category = firstNonBlank(
                item.categoryNameAr(),
                item.categoryNameEn(),
                "قسم غير محدد"
        );

        String city = firstNonBlank(
                item.cityNameAr(),
                item.cityNameEn(),
                "مدينة غير محددة"
        );

        String title = firstNonBlank(
                item.description(),
                category,
                "طلب صيانة"
        );

        return new RequestDto(
                item.id(),
                title,
                category,
                city,
                mapRequestStatus(item.status()),
                item.isEmergency(),
                0,
                0
        );
    }

    private static String mapRequestStatus(String apiStatus) {
        if (apiStatus == null) {
            return "Open";
        }

        return switch (apiStatus) {
            case "Pending" -> "Open";
            case "Accepted" -> "Assigned";
            case "InProgress" -> "InProgress";
            case "Completed" -> "Completed";
            case "Cancelled" -> "Cancelled";
            default -> apiStatus;
        };
    }

    private static String statusArabic(String status) {
        if (status == null) {
            return "غير معروف";
        }

        return switch (status) {
            case "Pending" -> "بانتظار فني";
            case "Accepted" -> "تم قبول الطلب";
            case "InProgress" -> "جاري تنفيذ العمل";
            case "Completed" -> "مكتمل";
            case "Cancelled" -> "ملغي";
            default -> status;
        };
    }

    private static String firstNonBlank(
            String first,
            String second,
            String fallback
    ) {
        if (first != null && !first.isBlank()) {
            return first;
        }

        if (second != null && !second.isBlank()) {
            return second;
        }

        return fallback;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    // ============================================================
    // Reviews
    // ============================================================

    private void openReview(RequestDto request) {
        ReviewScreen.Actions actions = new ReviewScreen.Actions() {

            @Override
            public void submit(
                    ReviewScreen from,
                    int rating,
                    String comment
            ) {
                new SwingWorker<Boolean, Void>() {

                    @Override
                    protected Boolean doInBackground() {
                        api.createReview(
                                new CreateReviewRequest(
                                        request.id,
                                        rating,
                                        comment
                                )
                        );

                        return Boolean.TRUE;
                    }

                    @Override
                    protected void done() {
                        try {
                            get();

                            ReviewScreen.Actions sentActions =
                                    new ReviewScreen.Actions() {

                                        @Override
                                        public void submit(
                                                ReviewScreen ignored,
                                                int ignoredRating,
                                                String ignoredComment
                                        ) {
                                        }

                                        @Override
                                        public void back() {
                                            loadRequests();
                                        }
                                    };

                            show(
                                    () -> ReviewScreen.sent(
                                            request.title,
                                            rating,
                                            comment,
                                            sentActions
                                    ),
                                    "orders"
                            );

                        } catch (Exception ex) {
                            from.setBusy(false);
                            from.showError(ErrorHandler.messageOf(ex));
                        }
                    }
                }.execute();
            }

            @Override
            public void back() {
                loadRequests();
            }
        };

        show(
                () -> new ReviewScreen(request, actions),
                "orders"
        );
    }

    // ============================================================
    // Navigation actions
    // ============================================================

    private void onNavigate(String key) {
        if ("home".equals(key)) {
            if (TokenStore.get() != null) {
                showHome();
            } else {
                goLanding();
            }

            return;
        }

        if (TokenStore.get() == null) {
            return;
        }

        if ("emergency".equals(key)) {
            openEmergencySafety();

        } else if ("orders".equals(key)) {
            loadRequests();

        } else if ("account".equals(key)) {
            var user = currentUser.user();

            show(
                    () -> new sal7ly.ui.screens.AccountSettingsPanel(
                            accountName != null
                                    ? accountName
                                    : user.fullName(),
                            user.phone(),
                            () -> api.getClientRequests(1, 100),
                            () -> api.getAccount().email(),
                            ClientApp.this::openEditAccount,
                            ClientApp.this::changePassword,
                            () -> {
                                int choice =
                                        sal7ly.ui.components.AppDialog
                                                .showConfirmDialog(
                                                        frame,
                                                        "تسجيل الخروج؟",
                                                        "",
                                                        JOptionPane.YES_NO_OPTION
                                                );

                                if (choice == JOptionPane.YES_OPTION) {
                                    api.clearSession();

                                    pendingPhone = "";
                                    currentUser = null;

                                    goLanding();
                                }
                            }
                    ),
                    "account"
            );

        } else {
            later("الصفحة دي", "باقي الفريق");
        }
    }

    private void later(
            String what,
            String owner
    ) {
        sal7ly.ui.components.AppDialog.showMessageDialog(
                frame,
                what
                        + " غير متصلة بالـBackend حاليًا. المسؤول عن استكمالها: "
                        + owner,
                "غير متاحة حاليًا",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ============================================================
    // Main
    // ============================================================

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception ignored) {
            // Use the default look and feel when the system one is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            Theme.load();

            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

            double fit = Math.min(
                    (screen.width * 0.94) / Theme.WIDTH,
                    (screen.height * 0.90) / Theme.HEIGHT
            );

            Theme.setScale(Math.min(1.0, fit));

            sal7ly.ui.components.TopNav.clientMode = true;

            ClientApp app = new ClientApp();

            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}
