package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.api.ApiException;
import sal7ly.api.OfferDto;
import sal7ly.api.RequestDto;
import sal7ly.api.TokenStore;
import sal7ly.model.Models.AuthResponse;
import sal7ly.model.Models.CategoryDto;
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
import sal7ly.ui.screens.AuthScreen;
import sal7ly.ui.screens.ClientOfferDetailsScreen;
import sal7ly.ui.screens.LandingScreen;
import sal7ly.ui.screens.NewRequestPanel;
import sal7ly.ui.screens.OfferCompareScreen;
import sal7ly.ui.screens.RequestsScreen;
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

/** Client entry point backed by the real Fix It for Me API. */
public class ClientApp implements AuthScreen.Actions, TypeScreen.Actions {

    private static final String API_BASE_URL = System.getProperty(
            "sal7ly.api.baseUrl", "http://localhost:5159");
    // The current API requires cityId when creating a repair request, but Swagger
    // does not expose a cities endpoint. Supply the known ID at launch time.
    private static final Long CITY_ID = Long.getLong("sal7ly.cityId");

    private final ApiClient api = new ApiClient(API_BASE_URL);

    private final JFrame frame = new JFrame("صلحلي");
    private final JPanel cards = new JPanel(new java.awt.GridBagLayout());
    private java.util.function.Supplier<JPanel> factory;
    private String section = "account";
    private boolean onLanding = false;
    private javax.swing.JScrollPane landingScroll;
    private LandingScreen landingScreen;
    private List<CategoryDto> catalogCategories;
    private SwingWorker<List<CategoryDto>, Void> categoriesWorker;
    private boolean openRequestAfterCatalogLoad;
    private double landingRatio = 0;
    private final javax.swing.Timer resizeTimer = new javax.swing.Timer(200, null);

    private String role = "Client";
    private String pendingPhone = "";

    public ClientApp() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        cards.setBackground(Theme.PAGE);
        frame.setContentPane(cards);
        goLanding();
        frame.pack();

        resizeTimer.addActionListener(e -> refit());
        resizeTimer.setRepeats(false);
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeTimer.restart();
            }
        });
    }

    private void show(java.util.function.Supplier<JPanel> screen) {
        show(screen, "account");
    }

    private void show(java.util.function.Supplier<JPanel> screen, String activeSection) {
        factory = screen;
        onLanding = false;
        section = activeSection;
        render();
    }

    private void render() {
        if (onLanding) {
            renderLanding();
            return;
        }
        JPanel content = factory.get();
        // NewRequestPanel already contains its own TopNav and Footer.
        JPanel page = content instanceof NewRequestPanel
                ? content
                : App.compose(content, section, true, this::onNavigate);
        cards.removeAll();
        cards.add(page);
        cards.revalidate();
        cards.repaint();
    }

    /** Rebuilds the current screen at the scale that fits the window. */
    private void refit() {
        Dimension d = cards.getSize();
        if (d.width < 100 || d.height < 100) return;

        double fit;
        if (onLanding) {
            fit = (d.width - 18) / (double) Theme.WIDTH;
        } else {
            fit = Math.min(d.width / (double) Theme.WIDTH, d.height / (double) Theme.HEIGHT);
        }
        fit = Math.min(fit, 1.5);
        if (Math.abs(fit - Theme.scale()) < 0.01) return;

        if (onLanding && landingScroll != null) {
            landingRatio = landingScroll.getViewport().getViewPosition().y
                    / (double) Theme.px(LandingScreen.HEIGHT);
        }
        Theme.setScale(fit);
        render();
    }

    // ---------------- Landing page ----------------

    public void goLanding() {
        onLanding = true;
        landingRatio = 0;
        renderLanding();
    }

    private void renderLanding() {
        LandingScreen screen = new LandingScreen(landingActions);
        landingScreen = screen;
        if (catalogCategories != null) screen.setCategories(catalogCategories);
        screen.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(LandingScreen.HEIGHT)));
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(screen,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(Theme.px(60));
        scroll.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH) + 18, Theme.px(Theme.HEIGHT)));
        landingScroll = scroll;

        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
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

        int y = (int) Math.round(landingRatio * Theme.px(LandingScreen.HEIGHT));
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(new java.awt.Point(0, y)));
    }

    private final LandingScreen.Actions landingActions = new LandingScreen.Actions() {
        @Override public void login() { goLogin(); }
        @Override public void postRequest() {
            if (TokenStore.get() == null) goLogin();
            else openNewRequest();
        }
        @Override public void joinAsTechnician() { chooseRole("Technician"); }
        @Override public void emergency() {
            if (TokenStore.get() == null) goLogin();
            else openEmergencyRequest();
        }
        @Override public void browseStore() { later("متجر قطع الغيار", "لا يوجد Store API في Swagger الحالي"); }
        @Override public void browseCategories() { openNewRequest(); }
        @Override public void browseCategory(long categoryId) { openNewRequest(categoryId); }
        @Override public void scrollTo(int designY) {
            if (landingScroll != null) {
                landingScroll.getViewport().setViewPosition(new java.awt.Point(0, Theme.px(designY)));
            }
        }
    };

    private void ensureCategoriesLoaded(boolean openRequestAfterLoad) {
        if (catalogCategories != null) {
            if (openRequestAfterLoad) showNewRequestPanel(catalogCategories);
            return;
        }

        if (openRequestAfterLoad) openRequestAfterCatalogLoad = true;
        if (categoriesWorker != null) return;

        categoriesWorker = new SwingWorker<List<CategoryDto>, Void>() {
            @Override
            protected List<CategoryDto> doInBackground() {
                return api.getCategories();
            }

            @Override
            protected void done() {
                categoriesWorker = null;
                try {
                    catalogCategories = get();
                    if (catalogCategories == null) catalogCategories = List.of();

                    if (landingScreen != null) {
                        landingScreen.setCategories(catalogCategories);
                    }

                    if (openRequestAfterCatalogLoad) {
                        showNewRequestPanel(catalogCategories);
                    }
                } catch (Exception ex) {
                    if (landingScreen != null) landingScreen.setCategories(List.of());
                    if (openRequestAfterCatalogLoad) {
                        JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                                "تعذر تحميل الأقسام", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    openRequestAfterCatalogLoad = false;
                }
            }
        };
        categoriesWorker.execute();
    }

    private Long pendingCategoryId;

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

    private void showNewRequestPanel(List<CategoryDto> categories) {
        Long selectedCategory = pendingCategoryId;
        pendingCategoryId = null;
        show(() -> new NewRequestPanel(
                this::onNavigate,
                categories,
                new NewRequestPanel.CatalogActions() {
                    @Override public List<sal7ly.model.Models.ServiceDto> getServices(long categoryId) {
                        return api.getServices(categoryId);
                    }
                    @Override public sal7ly.model.Models.ServiceDto getService(int serviceId) {
                        return api.getService(serviceId);
                    }
                },
                CITY_ID,
                api::createRepairRequest,
                selectedCategory
        ), "orders");
    }

    /** Uses the existing emergency action and the real emergency endpoints. */
    private record EmergencyLookup(List<CategoryDto> categories, List<EmergencyServiceDto> services) { }

    private void openEmergencyRequest() {
        if (TokenStore.get() == null) {
            goLogin();
            return;
        }
        new SwingWorker<EmergencyLookup, Void>() {
            @Override protected EmergencyLookup doInBackground() {
                return new EmergencyLookup(api.getCategories(), api.getEmergencyServices());
            }
            @Override protected void done() {
                try {
                    EmergencyLookup lookup = get();
                    catalogCategories = lookup.categories() == null ? List.of() : lookup.categories();
                    if (landingScreen != null) landingScreen.setCategories(catalogCategories);
                    if (catalogCategories.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "لا توجد أقسام متاحة لطلب الطوارئ.");
                        return;
                    }
                    javax.swing.JComboBox<String> categories = new javax.swing.JComboBox<>();
                    for (CategoryDto category : catalogCategories) {
                        String label = firstNonBlank(category.nameAr(), category.nameEn(), "قسم " + category.id());
                        categories.addItem(label + " (#" + category.id() + ")");
                    }
                    javax.swing.JTextField description = new javax.swing.JTextField();
                    javax.swing.JTextField address = new javax.swing.JTextField();
                    javax.swing.JTextField latitude = new javax.swing.JTextField();
                    javax.swing.JTextField longitude = new javax.swing.JTextField();
                    JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
                    form.add(new javax.swing.JLabel("القسم")); form.add(categories);
                    form.add(new javax.swing.JLabel("وصف الحالة")); form.add(description);
                    form.add(new javax.swing.JLabel("العنوان")); form.add(address);
                    form.add(new javax.swing.JLabel("Latitude")); form.add(latitude);
                    form.add(new javax.swing.JLabel("Longitude")); form.add(longitude);
                    if (lookup.services() != null && !lookup.services().isEmpty()) {
                        StringBuilder available = new StringBuilder("خدمات الطوارئ المتاحة:\n");
                        for (EmergencyServiceDto item : lookup.services()) {
                            available.append(item.name()).append(" — ")
                                    .append(item.emergencyFee()).append(" ج.م — ")
                                    .append(item.estimatedArrivalMinutes()).append(" دقيقة\n");
                        }
                        form.add(new javax.swing.JLabel("<html>" + available.toString().replace("\n", "<br>") + "</html>"));
                    }
                    int result = JOptionPane.showConfirmDialog(frame, form, "طلب طوارئ", JOptionPane.OK_CANCEL_OPTION);
                    if (result != JOptionPane.OK_OPTION) return;
                    if (description.getText().isBlank() || address.getText().isBlank()) {
                        JOptionPane.showMessageDialog(frame, "اكتب وصف الحالة والعنوان.");
                        return;
                    }
                    long categoryId = catalogCategories.get(categories.getSelectedIndex()).id();
                    double lat = Double.parseDouble(latitude.getText().trim());
                    double lon = Double.parseDouble(longitude.getText().trim());
                    createEmergency(new CreateEmergencyRequest(categoryId, description.getText().trim(),
                            lat, lon, address.getText().trim()));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "اكتب Latitude وLongitude كأرقام صحيحة.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                            "تعذر تحميل بيانات الطوارئ", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void createEmergency(CreateEmergencyRequest body) {
        new SwingWorker<EmergencyRequestDto, Void>() {
            @Override protected EmergencyRequestDto doInBackground() { return api.createEmergency(body); }
            @Override protected void done() {
                try {
                    EmergencyRequestDto result = get();
                    int choice = JOptionPane.showConfirmDialog(frame,
                            "تم إرسال طلب الطوارئ. رقم الطلب: " + result.id()
                                    + "\nالحالة: " + statusArabic(result.status())
                                    + "\nهل تريد تحديث تفاصيل الطلب من السيرفر؟",
                            "تم إرسال الطلب", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                    if (choice == JOptionPane.YES_OPTION) {
                        loadEmergencyDetails(result.id());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                            "فشل إرسال طلب الطوارئ", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void loadEmergencyDetails(int emergencyId) {
        new SwingWorker<EmergencyRequestDto, Void>() {
            @Override protected EmergencyRequestDto doInBackground() {
                return api.getEmergency(emergencyId);
            }
            @Override protected void done() {
                try {
                    EmergencyRequestDto details = get();
                    JOptionPane.showMessageDialog(frame,
                            "رقم الطلب: " + details.id()
                                    + "\nالحالة: " + statusArabic(details.status())
                                    + "\nالوصف: " + safe(details.description())
                                    + "\nالعنوان: " + safe(details.address())
                                    + "\nتاريخ الإنشاء: " + safe(details.createdAt()),
                            "تفاصيل طلب الطوارئ", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                            "تعذر تحميل تفاصيل الطوارئ", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // ---------------- Navigation ----------------

    public void goLogin() {
        show(() -> new AuthScreen(AuthScreen.Mode.LOGIN, this, null, false));
    }

    public void goAccountType() {
        show(() -> new TypeScreen(this));
    }

    public void goRecovery() {
        show(() -> new AuthScreen(AuthScreen.Mode.RECOVERY, this, null, false));
    }

    public void goSignupForm() {
        show(() -> new AuthScreen(AuthScreen.Mode.SIGNUP, this, null, "Technician".equals(role)));
    }

    @Override
    public void chooseRole(String selectedRole) {
        role = selectedRole;
        goSignupForm();
    }

    private void goVerifySignup() {
        String phone = pendingPhone;
        show(() -> new AuthScreen(AuthScreen.Mode.VERIFY_SIGNUP, this, phone,
                "Technician".equals(role)));
    }

    private void goVerifyRecovery() {
        String phone = pendingPhone;
        show(() -> new AuthScreen(AuthScreen.Mode.VERIFY_RECOVERY, this, phone, false));
    }

    // ---------------- Background task helper ----------------

    private interface Task<T> {
        T call() throws Exception;
    }

    private interface Ok<T> {
        void accept(T value);
    }

    private <T> void run(AuthScreen screen, Task<T> task, Ok<T> onSuccess) {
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

    // ---------------- Real authentication operations ----------------

    @Override
    public void login(AuthScreen from, String phone, String password) {
        run(from, () -> api.login(phone, password), this::onLoggedIn);
    }

    @Override
    public void submitSignup(AuthScreen from, String name, String phone, String email, String password) {
        run(from, () -> {
            api.register(new RegisterRequest(name, phone, email, password, role));
            return Boolean.TRUE;
        }, ignored -> {
            pendingPhone = phone;
            goVerifySignup();
        });
    }

    @Override
    public void submitRecovery(AuthScreen from, String phone) {
        run(from, () -> {
            // The API exposes resend-otp with purpose ResetPassword as the OTP request operation.
            api.resendOtp(new ResendOtpRequest(phone, "ResetPassword"));
            return Boolean.TRUE;
        }, ignored -> {
            pendingPhone = phone;
            goVerifyRecovery();
        });
    }

    @Override
    public void verifySignup(AuthScreen from, String code) {
        run(from, () -> api.verifyOtp(new VerifyOtpRequest(pendingPhone, code, "Register")),
                this::onLoggedIn);
    }

    @Override
    public void resetPassword(AuthScreen from, String code, String newPassword) {
        run(from, () -> {
            api.resetPassword(new ResetPasswordRequest(pendingPhone, code, newPassword));
            return Boolean.TRUE;
        }, ignored -> {
            JOptionPane.showMessageDialog(frame, "تم تغيير كلمة المرور بنجاح. سجّل الدخول الآن.",
                    "تم بنجاح", JOptionPane.INFORMATION_MESSAGE);
            goLogin();
        });
    }

    @Override
    public void resendCode(AuthScreen from) {
        String purpose = from.mode() == AuthScreen.Mode.VERIFY_SIGNUP ? "Register" : "ResetPassword";
        from.setBusy(true);
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                api.resendOtp(new ResendOtpRequest(pendingPhone, purpose));
                return Boolean.TRUE;
            }

            @Override
            protected void done() {
                from.setBusy(false);
                try {
                    get();
                    JOptionPane.showMessageDialog(frame, "تم طلب إرسال كود جديد.",
                            "إعادة إرسال الكود", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    from.showError(ErrorHandler.messageOf(ex));
                }
            }
        }.execute();
    }

    private void onLoggedIn(AuthResponse auth) {
        if (auth == null || auth.user() == null) {
            JOptionPane.showMessageDialog(frame,
                    "استجابة تسجيل الدخول لا تحتوي على بيانات المستخدم.",
                    "استجابة غير مكتملة", JOptionPane.WARNING_MESSAGE);
            api.clearSession();
            goLanding();
            return;
        }
        if (!"Client".equals(auth.user().role())) {
            JOptionPane.showMessageDialog(frame,
                    "هذا التطبيق مخصص لحساب العميل. لتشغيل حساب الفني افتح تطبيق الفني وسجّل الدخول هناك.",
                    "نوع الحساب غير مناسب", JOptionPane.WARNING_MESSAGE);
            api.clearSession();
            goLanding();
            return;
        }
        // Start loading the catalog only after authentication, because the current
        // OpenAPI document applies the Bearer security scheme globally.
        ensureCategoriesLoaded(false);
        loadRequests();
    }

    // ---------------- Client requests ----------------

    private final RequestsScreen.Actions requestActions = new RequestsScreen.Actions() {
        @Override
        public void newRequest() {
            openNewRequest();
        }

        @Override
        public void openOffers(RequestDto request) {
            loadOffers(request);
        }

        @Override
        public void cancelRequest(RequestDto request) {
            int choice = JOptionPane.showConfirmDialog(frame,
                    "هل تريد إلغاء الطلب رقم " + request.id + "؟", "تأكيد الإلغاء",
                    JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() {
                    api.cancelClientRequest(request.id, "Cancelled by client");
                    return Boolean.TRUE;
                }
                @Override protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(frame, "تم إلغاء الطلب.");
                        loadRequests();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                                "تعذر إلغاء الطلب", JOptionPane.ERROR_MESSAGE);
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
                        String address = "";
                        if (details.address() != null) {
                            address = "\nالعنوان: " + safe(details.address().street())
                                    + " " + safe(details.address().building());
                        }
                        JOptionPane.showMessageDialog(frame,
                                "رقم الطلب: " + details.id()
                                        + "\nالحالة: " + statusArabic(details.status())
                                        + "\nالوصف: " + safe(details.description()) + address,
                                "تفاصيل الطلب", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                                "تعذر تحميل الطلب", JOptionPane.ERROR_MESSAGE);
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

    private void loadRequests() {
        show(RequestsScreen::loading, "orders");
        new SwingWorker<List<RequestDto>, Void>() {
            @Override
            protected List<RequestDto> doInBackground() {
                PagedResult<RepairRequestSummaryDto> result = api.getClientRequests(1, 100);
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
                    List<RequestDto> requests = get();
                    show(() -> new RequestsScreen(requests, requestActions), "orders");
                } catch (Exception ex) {
                    String message = ErrorHandler.messageOf(ex);
                    show(() -> RequestsScreen.error(message, requestActions), "orders");
                }
            }
        }.execute();
    }

    private static RequestDto toRequestDto(RepairRequestSummaryDto item) {
        String category = firstNonBlank(item.categoryNameAr(), item.categoryNameEn(), "قسم غير محدد");
        String city = firstNonBlank(item.cityNameAr(), item.cityNameEn(), "مدينة غير محددة");
        String title = firstNonBlank(item.description(), category, "طلب صيانة");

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
        if (apiStatus == null) return "Open";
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
        if (status == null) return "غير معروف";
        return switch (status) {
            case "Pending" -> "بانتظار فني";
            case "Accepted" -> "تم قبول الطلب";
            case "InProgress" -> "جاري تنفيذ العمل";
            case "Completed" -> "مكتمل";
            case "Cancelled" -> "ملغي";
            default -> status;
        };
    }

    private static String firstNonBlank(String first, String second, String fallback) {
        if (first != null && !first.isBlank()) return first;
        if (second != null && !second.isBlank()) return second;
        return fallback;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    // ---------------- Reviews ----------------

    /**
     * "قيّم الفني" on a finished request.
     *
     * The design's review form (Flow 10 /bookings/:id/review) is not built yet, and the
     * ReviewScreen in this folder is the technician onboarding step, not a rating form.
     * So this collects the same two fields in a dialog and posts the real endpoint
     * (POST /api/reviews); the screen can replace it when that frame is built.
     */
    private void openReview(RequestDto request) {
        javax.swing.JComboBox<Integer> rating = new javax.swing.JComboBox<>(
                new Integer[]{5, 4, 3, 2, 1});
        javax.swing.JTextField comment = new javax.swing.JTextField();
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        form.add(new javax.swing.JLabel("التقييم من 5"));
        form.add(rating);
        form.add(new javax.swing.JLabel("تعليق (اختياري)"));
        form.add(comment);

        int result = JOptionPane.showConfirmDialog(frame, form,
                "قيّم: " + request.title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        int stars = (Integer) rating.getSelectedItem();
        String note = comment.getText().trim();

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                api.createReview(new CreateReviewRequest(request.id, stars,
                        note.isEmpty() ? null : note));
                return Boolean.TRUE;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(frame, "تم إرسال تقييمك، شكرًا.");
                    loadRequests();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                            "تعذر إرسال التقييم", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // ---------------- Offers ----------------

    /**
     * GET /api/requests/{id}/offers in a SwingWorker, the same shape as loadRequests:
     * a loading screen first, then the offers, or the error screen with a retry button.
     * The fetch happens off the EDT; every screen is built back on it in done().
     */
    /**
     * The offers last shown, so "رجوع للمقارنة" can rebuild the compare screen without another
     * request. We keep the data, not the screen: a screen is laid out at the scale it was
     * built at, and refit() rebuilds the current screen from its factory on a window resize.
     */
    private List<OfferDto> lastOffers;

    private void loadOffers(RequestDto request) {
        show(() -> OfferCompareScreen.loading(offersActions(request)), "orders");

        new SwingWorker<List<OfferDto>, Void>() {
            @Override
            protected List<OfferDto> doInBackground() {
                return api.getOffersForRequest(request.id, "price");
            }

            @Override
            protected void done() {
                try {
                    final List<OfferDto> offers = get();
                    lastOffers = offers;
                    show(() -> new OfferCompareScreen(offers, offersActions(request)), "orders");
                } catch (Exception ex) {
                    String message = ErrorHandler.messageOf(ex);
                    show(() -> OfferCompareScreen.error(message, offersActions(request)), "orders");
                }
            }
        }.execute();
    }

    private OfferCompareScreen.Actions offersActions(RequestDto request) {
        return new OfferCompareScreen.Actions() {
            @Override
            public void openOffer(OfferDto offer) {
                show(() -> new ClientOfferDetailsScreen(offer, offerRows(offer),
                        detailsActions(request), false), "orders");
            }

            @Override
            public void accept(OfferDto offer) {
                confirmAccept(request, offer);
            }

            @Override
            public void back() {
                loadRequests();
            }

            @Override
            public void retry() {
                loadOffers(request);
            }
        };
    }

    /**
     * تفاصيل العرض (Flow 7) - his screen, fed with the row the compare screen already holds.
     * The profile button stays hidden until the public technician profile (Flow 16) exists.
     */
    private ClientOfferDetailsScreen.Actions detailsActions(RequestDto request) {
        return new ClientOfferDetailsScreen.Actions() {
            @Override
            public void accept(OfferDto offer) {
                confirmAccept(request, offer);
            }

            @Override
            public void backToCompare() {
                final List<OfferDto> offers = lastOffers;
                if (offers != null) {
                    show(() -> new OfferCompareScreen(offers, offersActions(request)), "orders");
                } else {
                    loadOffers(request);
                }
            }

            @Override
            public void backToRequests() {
                loadRequests();
            }

            @Override
            public void openProfile(OfferDto offer) {
                JOptionPane.showMessageDialog(frame,
                        "الملف العام للفني (Flow 16) لسه مش مبني.",
                        "الملف العام للفني", JOptionPane.INFORMATION_MESSAGE);
            }
        };
    }

    /**
     * The design's price breakdown, when the API sends both money fields. When either is
     * missing the screen shows the total on its own, which is what his file does with no rows.
     */
    private static List<ClientOfferDetailsScreen.Row> offerRows(OfferDto offer) {
        List<ClientOfferDetailsScreen.Row> rows = new ArrayList<>();
        if (offer.getServicePrice() != null && offer.getPartsPrice() != null) {
            rows.add(new ClientOfferDetailsScreen.Row("سعر الخدمة (المصنعية)", money(offer.getServicePrice())));
            rows.add(new ClientOfferDetailsScreen.Row("قطع الغيار", money(offer.getPartsPrice())));
        }
        return rows;
    }

    private static String money(java.math.BigDecimal value) {
        return value.stripTrailingZeros().toPlainString() + " ج.م";
    }

    /** POST /api/offers/{id}/accept after a confirmation, then reload the offers. */
    private void confirmAccept(RequestDto request, OfferDto offer) {
        int choice = JOptionPane.showConfirmDialog(frame,
                "تقبل عرض " + offer.getTechnicianName() + " بـ " + offer.getPrice() + " ج.م؟"
                        + "\nباقي العروض على الطلب هتتقفل، والطلب هيتحول لـ \"تم اختيار فني\".",
                "تأكيد قبول العرض", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                api.acceptOffer(offer.getId());
                return Boolean.TRUE;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(frame, "تم قبول العرض، وباقي العروض اتقفلت.");
                    loadOffers(request);
                } catch (Exception ex) {
                    Throwable cause = ex instanceof java.util.concurrent.ExecutionException
                            && ex.getCause() != null ? ex.getCause() : ex;
                    int status = cause instanceof ApiException ? ((ApiException) cause).status() : 0;
                    if (status == 409) {
                        JOptionPane.showMessageDialog(frame,
                                "في حد سبقك وقبل عرض على الطلب ده. بنحدّث العروض دلوقتي.",
                                "الطلب اتغير", JOptionPane.WARNING_MESSAGE);
                        loadOffers(request);
                    } else if (status == 403) {
                        JOptionPane.showMessageDialog(frame,
                                "الطلب ده مش بتاع حسابك، أو الجلسة مش جلسة عميل.",
                                "مش مسموح", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(frame, ErrorHandler.messageOf(ex),
                                "تعذر قبول العرض", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }.execute();
    }

    private void onNavigate(String key) {
        if ("home".equals(key)) {
            goLanding();
            return;
        }

        if (TokenStore.get() == null) {
            return;
        }

        if ("orders".equals(key)) {
            loadRequests();
        } else if ("account".equals(key)) {
            int choice = JOptionPane.showConfirmDialog(frame, "تسجيل الخروج؟", "حسابي",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                api.clearSession();
                pendingPhone = "";
                goLanding();
            }
        } else {
            later("الصفحة دي", "باقي الفريق");
        }
    }

    private void later(String what, String owner) {
        JOptionPane.showMessageDialog(frame,
                what + " غير متصلة بالـBackend حاليًا. المسؤول عن استكمالها: " + owner,
                "غير متاحة حاليًا", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use the default look and feel when the system one is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            Theme.load();
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            double fit = Math.min((screen.width * 0.94) / Theme.WIDTH,
                    (screen.height * 0.90) / Theme.HEIGHT);
            Theme.setScale(Math.min(1.0, fit));
            ClientApp app = new ClientApp();
            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}
