package sal7ly;

import sal7ly.api.MyOfferDto;
import sal7ly.api.NotificationDto;
import sal7ly.api.OfferDto;
import sal7ly.ui.Theme;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.CoverageScreen;
import sal7ly.ui.screens.DocumentsScreen;
import sal7ly.ui.screens.EmergencyRequestsScreen;
import sal7ly.ui.screens.IdentityScreen;
import sal7ly.ui.screens.NotificationsScreen;
import sal7ly.ui.screens.NotVerifiedScreen;
import sal7ly.ui.screens.PortfolioScreen;

import sal7ly.ui.screens.VerificationStatusScreen;
import sal7ly.ui.screens.EarningsScreen;
import sal7ly.ui.screens.EmergencyQuoteSentScreen;
import sal7ly.ui.screens.JobsHubScreen;
import sal7ly.ui.screens.VerificationApprovedScreen;
import sal7ly.ui.screens.JobDetailsScreen;
import sal7ly.ui.screens.JobsScreen;
import sal7ly.ui.screens.ClientOfferDetailsScreen;
import sal7ly.ui.screens.OfferCompareScreen;
import sal7ly.ui.screens.OfferDetailsScreen;
import sal7ly.ui.screens.OffersScreen;
import sal7ly.ui.screens.ProfileScreen;
import sal7ly.ui.screens.QuoteScreen;
import sal7ly.ui.screens.RequestDetailsScreen;
import sal7ly.ui.screens.OnboardingReviewScreen;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Renders every provider screen to a PNG without a display, so the whole flow
 * can be reviewed side by side.
 *
 *   java -cp out sal7ly.Shot screens          # one PNG per screen into screens/
 */
public class Shot {

    private static final List<String> NAMES = new ArrayList<String>();
    private static final List<Supplier<JPanel>> BUILDERS = new ArrayList<Supplier<JPanel>>();

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Theme.load();
        String forced = System.getProperty("sal7ly.scale");
        Theme.setScale(forced != null ? Double.parseDouble(forced) : 1.0);

        String dir = args.length > 0 ? args[0] : "screens";
        new File(dir).mkdirs();

        register();
        for (int i = 0; i < NAMES.size(); i++) {
            JPanel page = BUILDERS.get(i).get();
            save(page, new File(dir, NAMES.get(i) + ".png"));
        }
        System.out.println("rendered " + NAMES.size() + " screens into " + dir);
    }

    private static void add(String name, Supplier<JPanel> builder) {
        NAMES.add(name);
        BUILDERS.add(builder);
    }

    private static void register() {
        add("01-dashboard", () -> App.compose(new DashboardScreen(new DashboardScreen.Actions() {
            public void sendOffer(boolean emergency, String title) { }
            public void openRequest(String title) { }
            public void openEmergencyList() { }
        }), "incoming", false, s -> { }));

        add("02-request-details", () -> App.compose(new RequestDetailsScreen(true,
                "تسريب مياه شديد من محبس الغسالة", new RequestDetailsScreen.Actions() {
                    public void sendOffer(boolean emergency, String title) { }
                    public boolean confirmDecline(String title) { return true; }
                    public void decline(String title) { }
                }), "incoming", false, s -> { }));

        add("03-send-quote", () -> App.compose(
                new QuoteScreen(false, "تسريب مياه تحت حوض المطبخ", () -> { }), "incoming", false, s -> { }));

        add("04-emergency-quote", () -> App.compose(
                new QuoteScreen(true, "تسريب مياه شديد من محبس الغسالة", () -> { }), "incoming", false, s -> { }));

        add("05-offers", () -> App.compose(new OffersScreen(myOffers(), offersActions()),
                "offers", false, s -> { }));

        add("27-offers-empty", () -> App.compose(
                new OffersScreen(new java.util.ArrayList<MyOfferDto>(), offersActions()),
                "offers", false, s -> { }));

        add("28-offers-loading", () -> App.compose(OffersScreen.loading(offersActions()),
                "offers", false, s -> { }));

        add("29-offers-error", () -> App.compose(OffersScreen.error(
                "تعذر الوصول للسيرفر. اتأكد إن الـAPI شغال وحاول تاني.", offersActions()),
                "offers", false, s -> { }));

        add("06-offer-details", () -> App.compose(
                new OfferDetailsScreen(myOffers().get(0), new OfferDetailsScreen.Actions() {
                    public void edit(MyOfferDto offer) { }
                    public boolean confirmWithdraw(MyOfferDto offer) { return true; }
                    public void withdraw(MyOfferDto offer) { }
                    public void back() { }
                }), "offers", false, s -> { }));

        add("07-jobs", () -> App.compose(new JobsScreen(new JobsScreen.Actions() {
            public void openJob(String title) { }
            public void filter(int index) { }
            public void openEarnings() { }
        }), "jobs", false, s -> { }));

        add("08-job-details", () -> App.compose(
                new JobDetailsScreen("تركيب سخان غاز", 0, new JobDetailsScreen.Actions() {
                    public void start(String title) { }
                    public void finish(String title) { }
                    public void back() { }
                }), "jobs", false, s -> { }));

        for (int stage = 0; stage < 5; stage++) {
            final int st = stage;
            add("20-job-stage-" + (stage + 1), () -> App.compose(
                    new JobDetailsScreen("تسريب مياه تحت حوض المطبخ", st, new JobDetailsScreen.Actions() {
                        public void start(String title) { }
                        public void finish(String title) { }
                        public void back() { }
                    }), "jobs", false, s -> { }));
        }

        add("09-earnings", () -> App.compose(
                new EarningsScreen(() -> { }), "jobs", false, s -> { }));

        add("06-profile-step", () -> App.compose(new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { }
            public void back() { }
        }), "account", false, s -> { }));

        add("07-documents-step", () -> App.compose(new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() { }
            public void back() { }
        }), "account", false, s -> { }));

        add("08-documents-picked", () -> {
            DocumentsScreen picked = new DocumentsScreen(new DocumentsScreen.Actions() {
                public void next() { }
                public void back() { }
            });
            picked.selectLocally(0, new File("national-id-front.pdf"));
            return App.compose(picked, "account", true, s -> { });
        });

        add("17-jobs-hub", () -> App.compose(new JobsHubScreen(new JobsHubScreen.Actions() {
            public void openOffers() { }
            public void openJobs() { }
            public void openEarnings() { }
        }), "jobs", false, s -> { }));

        add("18-verification-approved", () -> App.compose(
                new VerificationApprovedScreen(new VerificationApprovedScreen.Actions() {
                    public void startReceiving() { }
                    public void viewProfile() { }
                }), "account", false, s -> { }));

        add("19-emergency-quote-sent", () -> App.compose(
                new EmergencyQuoteSentScreen(new EmergencyQuoteSentScreen.Actions() {
                    public void viewOffers() { }
                    public void backToRequests() { }
                }), "incoming", false, s -> { }));

        registerNew();
    }

    private static void registerNew() {
        add("10-onboarding-coverage", () -> App.compose(new CoverageScreen(new CoverageScreen.Actions() {
            public void next(java.util.List<String> specialties, boolean emergency, int km) { }
            public void back() { }
        }), "account", true, s -> { }));

        add("21-notifications", () -> App.compose(new NotificationsScreen(sampleNotes(),
                notesActions()), "notes", false, s -> { }));

        add("32-notifications-empty", () -> App.compose(
                new NotificationsScreen(new java.util.ArrayList<NotificationDto>(), notesActions()),
                "notes", false, s -> { }));

        add("33-notifications-loading", () -> App.compose(NotificationsScreen.loading(notesActions()),
                "notes", false, s -> { }));

        add("34-notifications-error", () -> App.compose(NotificationsScreen.error(
                "تعذر الوصول للسيرفر. اتأكد إن الـAPI شغال وحاول تاني.", notesActions()),
                "notes", false, s -> { }));

        add("11-onboarding-identity", () -> App.compose(new IdentityScreen(new IdentityScreen.Actions() {
            public void next() { }
            public void back() { }
        }), "account", true, s -> { }));

        add("12-onboarding-portfolio", () -> App.compose(new PortfolioScreen(new PortfolioScreen.Actions() {
            public void next(java.util.List<String> entries) { }
            public void back() { }
        }), "account", true, s -> { }));

        add("13-onboarding-review", () -> App.compose(new OnboardingReviewScreen(new OnboardingReviewScreen.Actions() {
            public void submit() { }
            public void back() { }
        }), "account", true, s -> { }));

        add("14-verification-status", () -> App.compose(new VerificationStatusScreen(new VerificationStatusScreen.Actions() {
            public void nudge() { }
            public void previewUnverified() { }
            public void back() { }
        }), "account", true, s -> { }));

        add("15-emergency-requests", () -> App.compose(new EmergencyRequestsScreen(new EmergencyRequestsScreen.Actions() {
            public void sendOffer(String title) { }
            public void openRequest(String title) { }
            public void back() { }
        }), "incoming", false, s -> { }));

        add("16-not-verified", () -> App.compose(new NotVerifiedScreen(new NotVerifiedScreen.Actions() {
            public void completeVerification() { }
            public void back() { }
        }), "account", false, s -> { }));

        registerOffers();
        registerClientOfferDetails();
    }


    /** The technician's own offers, as GET /api/offers/mine returns them. */
    private static java.util.List<MyOfferDto> myOffers() {
        java.util.List<MyOfferDto> rows = new java.util.ArrayList<MyOfferDto>();
        rows.add(new MyOfferDto(1, 1, "تسريب مياه تحت حوض المطبخ", new java.math.BigDecimal("280"),
                "Pending", "2026-12-25 14:40"));
        rows.add(new MyOfferDto(2, 2, "تغيير محبس الغسالة", new java.math.BigDecimal("195"),
                "Pending", "2026-12-24 18:15"));
        rows.add(new MyOfferDto(3, 3, "تركيب سخان غاز", new java.math.BigDecimal("640"),
                "Accepted", "2026-12-24 11:05"));
        rows.add(new MyOfferDto(4, 4, "تسليك بالوعة الحمام", new java.math.BigDecimal("150"),
                "Rejected", "2026-12-22 09:30"));
        rows.add(new MyOfferDto(5, 5, "صيانة طلمبة مياه", new java.math.BigDecimal("420"),
                "Withdrawn", "2026-12-21 16:20"));
        return rows;
    }

    private static OffersScreen.Actions offersActions() {
        return new OffersScreen.Actions() {
            public void openOffer(MyOfferDto offer) { }
            public void filter(int index) { }
            public void retry() { }
        };
    }

    /**
     * Flow 6 - مقارنة العروض, in the four states the client can land on: data,
     * after an accept, empty, loading and the error screen.
     */
    private static void registerOffers() {
        final OfferCompareScreen.Actions actions = new OfferCompareScreen.Actions() {
            public void openOffer(OfferDto offer) { }
            public void accept(OfferDto offer) { }
            public void back() { }
            public void retry() { }
        };

        final java.util.List<OfferDto> pending = new java.util.ArrayList<OfferDto>();
        pending.add(new OfferDto(1, 1, 101, "أحمد محمد", 4.8, new java.math.BigDecimal("250"), 2,
                "هصلح التسريب وأراجع الوصلات، والمصنعية شاملة.", "Pending", "2026-12-23"));
        pending.add(new OfferDto(2, 1, 102, "محمد علي", 4.5, new java.math.BigDecimal("200"), 3,
                "صيانة كاملة للحوض.", "Pending", "2026-12-23"));
        pending.add(new OfferDto(3, 1, 103, "محمود حسن", 4.9, new java.math.BigDecimal("300"), 1,
                null, "Pending", "2026-12-23"));

        add("22-offer-compare", () -> App.compose(
                new OfferCompareScreen(pending, actions), "orders", false, s -> { }));

        final java.util.List<OfferDto> decided = new java.util.ArrayList<OfferDto>();
        decided.add(new OfferDto(1, 1, 101, "أحمد محمد", 4.8, new java.math.BigDecimal("250"), 2,
                "هصلح التسريب وأراجع الوصلات.", "Rejected", "2026-12-23"));
        decided.add(new OfferDto(2, 1, 102, "محمد علي", 4.5, new java.math.BigDecimal("200"), 3,
                "صيانة كاملة للحوض.", "Accepted", "2026-12-23"));

        add("23-offer-compare-decided", () -> App.compose(
                new OfferCompareScreen(decided, actions), "orders", false, s -> { }));

        add("24-offer-compare-empty", () -> App.compose(
                new OfferCompareScreen(new java.util.ArrayList<OfferDto>(), actions), "orders", false, s -> { }));

        add("25-offer-compare-loading", () -> App.compose(
                OfferCompareScreen.loading(actions), "orders", false, s -> { }));

        add("26-offer-compare-error", () -> App.compose(
                OfferCompareScreen.error("تعذر الوصول للسيرفر. اتأكد إن الـAPI شغال وحاول تاني.", actions),
                "orders", false, s -> { }));
    }

    /** Notifications, as GET /api/notifications returns them. */
    private static java.util.List<NotificationDto> sampleNotes() {
        java.util.List<NotificationDto> rows = new java.util.ArrayList<NotificationDto>();
        rows.add(new NotificationDto(3, "offer_closed", 3L, 8L, "تم إغلاق عرضك",
                "تم قبول عرض فني آخر على الطلب رقم 3.", false, false, "2026-12-26 01:10"));
        rows.add(new NotificationDto(2, "offer_accepted", 3L, 4L, "تم قبول عرضك",
                "تم قبول عرضك على الطلب رقم 3.", false, false, "2026-12-25 22:40"));
        rows.add(new NotificationDto(1, "offer_received", 1L, 7L, "عرض جديد",
                "وصلك عرض جديد من أحمد محمد على طلبك.", false, true, "2026-12-25 18:05"));
        return rows;
    }

    private static NotificationsScreen.Actions notesActions() {
        return new NotificationsScreen.Actions() {
            public void open(NotificationDto note) { }
            public void markAllRead() { }
            public void retry() { }
        };
    }

    /** Flow 7 - the client's offer details, with the breakdown rows and with the total alone. */
    private static void registerClientOfferDetails() {
        final OfferDto offer = new OfferDto(2, 1, 102, "محمد علي", 4.5, new java.math.BigDecimal("200"), 3,
                "صيانة كاملة للحوض، والمصنعية شاملة.", "Pending", "2026-12-23",
                new java.math.BigDecimal("150"), new java.math.BigDecimal("50"));

        final ClientOfferDetailsScreen.Actions actions = new ClientOfferDetailsScreen.Actions() {
            public void accept(OfferDto o) { }
            public void backToCompare() { }
            public void backToRequests() { }
            public void openProfile(OfferDto o) { }
        };

        add("30-client-offer-details", () -> App.compose(new ClientOfferDetailsScreen(offer,
                java.util.List.of(
                        new ClientOfferDetailsScreen.Row("سعر الخدمة (المصنعية)", "150 ج.م"),
                        new ClientOfferDetailsScreen.Row("قطع الغيار", "50 ج.م")),
                actions, true), "orders", false, s -> { }));

        add("31-client-offer-details-total", () -> App.compose(new ClientOfferDetailsScreen(
                new OfferDto(3, 1, 103, "محمود حسن", 4.9, new java.math.BigDecimal("300"), 1, null,
                        "Pending", "2026-12-23"),
                java.util.List.<ClientOfferDetailsScreen.Row>of(), actions, false),
                "orders", false, s -> { }));
    }

    private static void save(JPanel page, File out) throws Exception {
        int w = Theme.px(Theme.WIDTH);
        int h = Theme.px(Theme.HEIGHT);
        page.setSize(w, h);
        page.doLayout();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        page.paint(g);
        g.dispose();
        ImageIO.write(img, "png", out);
        System.out.println("saved " + out.getPath() + " " + w + "x" + h + " font=" + Theme.familyName());
    }
}
