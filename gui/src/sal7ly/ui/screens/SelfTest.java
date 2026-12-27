package sal7ly.ui.screens;

import sal7ly.model.Models.OpenRequestFeedItemDto;
import sal7ly.model.Models.TechnicianProfile;
import sal7ly.model.Models.VerificationDocument;
import sal7ly.ui.Theme;

import java.util.List;

/** Lightweight headless UI checks. Test fixtures are local and are not used by application screens. */
public class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        Theme.load();
        Theme.setScale(1.0);

        QuoteScreen quote = new QuoteScreen(false, "طلب", () -> { });
        check("empty quote form validation", quote.validationError() != null);
        quote.setOffer("280", "45", "ملاحظة");
        check("quote field validation accepts numeric input", quote.validationError() == null);

        final boolean[] details = {false};
        OpenRequestFeedItemDto fixture = new OpenRequestFeedItemDto(
                7, "Test request", 1, "Test city", 2, "Plumbing", "Test description", false, "2026-12-25T12:00:00Z");
        DashboardScreen dashboard = new DashboardScreen(List.of(fixture), new DashboardScreen.Actions() {
            @Override public void openRequest(String title) { details[0] = true; }
            @Override public void openRequest(OpenRequestFeedItemDto item) { details[0] = item.id() == 7; }
        });
        check("dashboard renders data supplied by feed", dashboard.getComponentCount() > 10);
        clickButton(dashboard, "التفاصيل");
        check("dashboard details action passes the selected feed record", details[0]);

        TechnicianProfile profileDto = new TechnicianProfile(3, "اسم حقيقي", "نبذة من السيرفر", 5,
                "Verified", null, true, List.of(1L), List.of(2L));
        ProfileScreen profile = new ProfileScreen(profileDto, new ProfileScreen.Actions() {
            @Override public void next(String name, String bio) { }
            @Override public void back() { }
        });
        check("profile displays the supplied technician name", "اسم حقيقي".equals(profile.nameValue()));
        check("profile displays server verification state", profile.ratingLine().contains("Verified"));

        VerificationDocument document = new VerificationDocument(4, "IdCard", null, "Pending",
                null, "2026-12-25T12:00:00Z", null);
        DocumentsScreen documents = new DocumentsScreen(new DocumentsScreen.Actions() {
            @Override public void next() { }
            @Override public void back() { }
        }, List.of(document));
        check("documents screen maps API status", "تحت المراجعة".equals(documents.statusText(0)));
        check("documents screen uses API document enum", "IdCard".equals(documents.documentType(0)));

        check("logo artwork is available locally", sal7ly.ui.components.Logo.available());

        System.out.println();
        System.out.println("passed " + passed + ", failed " + failed);
        if (failed > 0) System.exit(1);
    }

    private static sal7ly.ui.components.TopNav topNav(java.awt.Container page) {
        for (java.awt.Component c : page.getComponents()) {
            if (c instanceof sal7ly.ui.components.TopNav) {
                return (sal7ly.ui.components.TopNav) c;
            }
        }
        return null;
    }

    private static void clickButton(java.awt.Container root, String text) {
        for (java.awt.Component component : root.getComponents()) {
            if (component instanceof javax.swing.JButton button && text.equals(button.getText())) {
                button.doClick();
                return;
            }
            if (component instanceof java.awt.Container container) clickButton(container, text);
        }
    }

    private static void check(String what, boolean ok) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (ok) passed++; else failed++;
    }
}
