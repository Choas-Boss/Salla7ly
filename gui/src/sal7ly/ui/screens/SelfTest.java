package sal7ly.ui.screens;

import sal7ly.ui.Theme;

/**
 * Headless checks for the parts that are easy to get wrong: the offer form
 * validation, and that the dashboard's buttons really call the app back.
 * Run: java -cp out sal7ly.ui.screens.SelfTest
 */
public class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        Theme.load();
        Theme.setScale(1.0);

        // ---- offer form validation, normal quote ----
        QuoteScreen quote = new QuoteScreen(false, "طلب", () -> { });
        check("empty form is rejected", quote.validationError() != null);
        quote.setOffer("", "45", "");
        check("missing price is rejected", quote.validationError() != null);
        quote.setOffer("abc", "45", "");
        check("non numeric price is rejected", quote.validationError() != null);
        quote.setOffer("280", "0", "");
        check("zero arrival time is rejected", quote.validationError() != null);
        quote.setOffer("0", "45", "");
        check("zero price is rejected", quote.validationError() != null);
        quote.setOffer("280", "45", "ملاحظة");
        check("valid offer passes", quote.validationError() == null);
        quote.setOffer("٢٨٠", "٤٥", "");
        check("arabic-indic digits are accepted", quote.validationError() == null);

        // ---- the same form in the emergency skin ----
        QuoteScreen emergency = new QuoteScreen(true, "طلب طوارئ", () -> { });
        emergency.setOffer("350", "20", "");
        check("emergency offer passes", emergency.validationError() == null);

        // ---- dashboard wiring ----
        final boolean[] sent = {false};
        final boolean[] emergencyFlag = {false};
        final boolean[] details = {false};
        final boolean[] emergencyList = {false};
        DashboardScreen dash = new DashboardScreen(new DashboardScreen.Actions() {
            public void sendOffer(boolean isEmergency, String title) {
                sent[0] = true;
                emergencyFlag[0] = isEmergency;
            }

            public void openEmergencyList() { emergencyList[0] = true; }

            public void openRequest(String title) {
                details[0] = true;
            }
        });
        check("dashboard builds with " + dash.getComponentCount() + " components", dash.getComponentCount() > 10);
        clickButton(dash, "ابعت عرضك");
        check("emergency button opens the emergency quote", sent[0] && emergencyFlag[0]);
        sent[0] = false;
        clickButton(dash, "التفاصيل");
        check("details button opens the request", details[0]);

        // ---- profile: technician identity plus the sample rating block ----
        ProfileScreen profile = new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { }
            public void back() { }
        });
        check("profile opens with the technician identity", profile.nameValue().contains("أحمد عبد الرحمن"));
        check("profile carries a sample rating", profile.ratingLine().contains("4.9") && profile.ratingLine().contains("تقييم"));
        check("profile lists " + profile.specialties().length + " sample specialties", profile.specialties().length == 3);

        // ---- profile: the step validates the name and hands on what was typed ----
        final boolean[] saved = {false};
        final String[] savedName = {""};
        ProfileScreen form = new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { saved[0] = true; savedName[0] = n; }
            public void back() { }
        }, "منى إبراهيم", "سباكة وصيانة");
        check("the step opens with the values the app holds", "منى إبراهيم".equals(form.nameValue()));
        form.setValues("   ", "");
        check("an empty name is refused with a reason", !form.submit() && !form.errorText().isEmpty());
        check("nothing is saved with an empty name", !saved[0]);
        form.setValues("أح", "");
        check("a two-letter name is refused", !form.submit());
        form.setValues("  منى إبراهيم  ", "سباكة");
        check("a real name goes on, trimmed", form.submit() && saved[0] && "منى إبراهيم".equals(savedName[0]));
        check("the error line is gone once the name is good", form.errorText().isEmpty());

        // ---- documents: picking a file must not touch the design's status ----
        final boolean[] advanced = {false};
        DocumentsScreen docs = new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() { advanced[0] = true; }
            public void back() { }
        });
        String before = docs.statusText(0);
        check("no local marker before a pick", !docs.localShown(0));
        check("documents step refuses to continue with nothing picked",
                !docs.submit() && !docs.errorText().isEmpty());
        check("nothing moves on with no document", !advanced[0]);
        docs.selectLocally(0, new java.io.File("national-id-front.pdf"));
        check("local pick is recorded", docs.localShown(0) && "national-id-front.pdf".equals(docs.fileNameText(0)));
        check("local pick says it is not uploaded", docs.localText(0).equals(DocumentsScreen.LOCAL_LABEL));
        check("sample status is unchanged by the pick", before.equals(docs.statusText(0)));
        check("with a document picked the step continues", docs.submit() && advanced[0] && docs.errorText().isEmpty());

        // ---- request details: the two moves the screen offers ----
        final boolean[] offer = {false};
        final boolean[] declined = {false};
        final boolean[] asked = {false};
        final boolean[] confirmAnswer = {false};
        RequestDetailsScreen request = new RequestDetailsScreen(true, RequestDetailsScreen.TITLE,
                new RequestDetailsScreen.Actions() {
                    public void sendOffer(boolean isEmergency, String title) { offer[0] = true; }
                    public boolean confirmDecline(String title) { asked[0] = true; return confirmAnswer[0]; }
                    public void decline(String title) { declined[0] = true; }
                });
        check("details screen builds with " + request.getComponentCount() + " components",
                request.getComponentCount() > 10);
        clickButton(request, "ابعت عرضك");
        check("details sends the technician to the quote", offer[0]);
        clickButton(request, "رفض الطلب");
        check("decline asks before it declines", asked[0]);
        check("a decline the technician backs out of does nothing", !declined[0]);
        confirmAnswer[0] = true;
        clickButton(request, "رفض الطلب");
        check("details can decline back to the dashboard once confirmed", declined[0]);

        // ---- the wizard's answers live in one state and survive the next screen ----
        sal7ly.State st = sal7ly.State.I;
        st.name = "م. أحمد عبد الرحمن";
        st.specialties.clear();
        st.specialties.add("سباكة");
        st.coverageKm = 9;
        CoverageScreen cov = new CoverageScreen(new CoverageScreen.Actions() {
            public void next(java.util.List<String> specialties, boolean emergency, int km) { }
            public void back() { }
        });
        check("coverage opens on the saved radius", cov.km() == 9);
        cov.setKm(14);
        check("the radius slider moves and reports the new value", cov.km() == 14);
        cov.setKm(99);
        check("the radius stops at the top of the scale", cov.km() == 16);
        cov.setKm(1);
        check("the radius stops at the bottom of the scale", cov.km() == 2);
        cov.setKm(12);
        cov.toggleTrade(2);
        check("a trade toggled on is part of the answer", cov.picked().contains("سخانات غاز"));
        st.coverageKm = 12;
        check("the review reads the same radius", sal7ly.State.I.coverageLine().contains("12 كم"));

        // ---- notifications: unread count and the click-through ----
        st.notes.get(0).read = false;
        st.notes.get(1).read = false;
        int unreadBefore = st.unread();
        check("unread notifications are counted", unreadBefore >= 2);
        final boolean[] opened = {false};
        NotificationsScreen notes = new NotificationsScreen(new NotificationsScreen.Actions() {
            public void open(sal7ly.State.Note note) { opened[0] = true; note.read = true; }
            public void markAllRead() { }
        });
        check("notifications screen builds with " + notes.getComponentCount() + " components",
                notes.getComponentCount() > 2);
        st.notes.get(0).read = true;
        check("a read notification leaves the count", st.unread() == unreadBefore - 1);

        // ---- a sent offer lands at the top of عروضي ----
        int offersBefore = st.offers.size();
        st.addOffer("تسريب مياه تحت حوض المطبخ", "280", "45");
        check("a sent offer is added", st.offers.size() == offersBefore + 1);
        check("the newest offer is first", "تسريب مياه تحت حوض المطبخ".equals(st.offers.get(0).title));
        check("the offer keeps the price it was sent with", st.offers.get(0).price.contains("280"));

        // ---- the top bar: one name, the four provider sections, the bell count ----
        ProfileScreen live = new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String n, String b) { }
            public void back() { }
        });
        javax.swing.JPanel page = sal7ly.App.compose(live, "account", true, sec -> { }, null);
        sal7ly.ui.components.TopNav bar = topNav(page);
        check("the bar opens on the saved name", st.name.equals(bar.shownName()));
        live.setValues("منى إبراهيم", "");
        check("the bar follows the name being typed", "منى إبراهيم".equals(bar.shownName()));
        check("the provider sections are the four she asked for, in order",
                bar.sectionLabels().toString().equals("[الطلبات الواردة, عروضي, شغلي والأرباح, حسابي]"));

        // ---- brand asset ships with the app, no network ----
        check("logo artwork is available locally", sal7ly.ui.components.Logo.available());

        System.out.println();
        System.out.println("passed " + passed + ", failed " + failed);
        if (failed > 0) {
            System.exit(1);
        }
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
        for (java.awt.Component c : root.getComponents()) {
            if (c instanceof javax.swing.JButton && text.equals(((javax.swing.JButton) c).getText())) {
                ((javax.swing.JButton) c).doClick();
                return;
            }
            if (c instanceof java.awt.Container) {
                clickButton((java.awt.Container) c, text);
            }
        }
    }

    private static void check(String what, boolean ok) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }
}
