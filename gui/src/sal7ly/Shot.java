package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.DocumentsScreen;
import sal7ly.ui.screens.ProfileScreen;
import sal7ly.ui.screens.QuoteScreen;
import sal7ly.ui.screens.RequestDetailsScreen;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/** Renders the screens to PNG without a display, so they can be reviewed side by side. */
public class Shot {

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Theme.load();
        String forced = System.getProperty("sal7ly.scale");
        Theme.setScale(forced != null ? Double.parseDouble(forced) : 1.0);

        JPanel dashboard = App.compose(new DashboardScreen(new DashboardScreen.Actions() {
            public void sendOffer(boolean emergency, String title) { }
            public void openRequest(String title) { }
        }), "incoming", false, s -> { });

        JPanel quote = App.compose(new QuoteScreen(false, "تسريب مياه تحت حوض المطبخ", () -> { }), "incoming", false, s -> { });
        JPanel emergency = App.compose(new QuoteScreen(true, "تسريب مياه شديد من محبس الغسالة", () -> { }), "incoming", false, s -> { });
        JPanel details = App.compose(new RequestDetailsScreen(true, "تسريب مياه شديد من محبس الغسالة",
                new RequestDetailsScreen.Actions() {
                    public void sendOffer(boolean emergency, String title) { }
                    public boolean confirmDecline(String title) { return true; }
                    public void decline(String title) { }
                }), "incoming", false, s -> { });

        JPanel profile = App.compose(new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { }
            public void back() { }
        }), "account", false, s -> { });
        JPanel documents = App.compose(new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() { }
            public void back() { }
        }), "account", false, s -> { });

        save(dashboard, args.length > 0 ? args[0] : "shot-dashboard.png");
        save(quote, args.length > 1 ? args[1] : "shot-quote.png");
        save(emergency, args.length > 2 ? args[2] : "shot-emergency.png");
        save(profile, args.length > 3 ? args[3] : "shot-profile.png");
        save(documents, args.length > 4 ? args[4] : "shot-documents.png");

        // the same screen after a local pick, so the two states can be compared
        DocumentsScreen picked = new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() { }
            public void back() { }
        });
        picked.selectLocally(0, new File("national-id-front.pdf"));
        JPanel documentsPicked = App.compose(picked, "account", false, s -> { });
        save(documentsPicked, args.length > 5 ? args[5] : "shot-documents-picked.png");
        save(details, args.length > 6 ? args[6] : "shot-details.png");

        // the profile step after a refused name, so the error line can be checked
        ProfileScreen badProfile = new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { }
            public void back() { }
        });
        badProfile.setValues("", "");
        badProfile.submit();
        save(App.compose(badProfile, "account", false, s -> { }),
                args.length > 7 ? args[7] : "shot-profile-error.png");

        // the documents step after a submit with nothing picked
        DocumentsScreen emptyDocs = new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() { }
            public void back() { }
        });
        emptyDocs.submit();
        save(App.compose(emptyDocs, "account", false, s -> { }),
                args.length > 8 ? args[8] : "shot-documents-error.png");
    }

    private static void save(JPanel page, String path) throws Exception {
        page.setSize(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT));
        page.doLayout();
        BufferedImage img = new BufferedImage(page.getWidth(), page.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        page.paint(g);
        g.dispose();
        ImageIO.write(img, "png", new File(path));
        System.out.println("saved " + path + " " + img.getWidth() + "x" + img.getHeight() + " font=" + Theme.familyName());
    }
}
