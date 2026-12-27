package sal7ly;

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

        add("05-offers", () -> App.compose(new OffersScreen(new OffersScreen.Actions() {
            public void openOffer(String title) { }
            public void filter(int index) { }
        }), "offers", false, s -> { }));

        add("06-offer-details", () -> App.compose(
                new OfferDetailsScreen("تسريب مياه تحت حوض المطبخ", new OfferDetailsScreen.Actions() {
                    public void edit(String title) { }
                    public boolean confirmWithdraw(String title) { return true; }
                    public void withdraw(String title) { }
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

        add("21-notifications", () -> App.compose(new NotificationsScreen(new NotificationsScreen.Actions() {
            public void open(sal7ly.State.Note note) { }
            public void markAllRead() { }
        }), "notes", false, s -> { }));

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
