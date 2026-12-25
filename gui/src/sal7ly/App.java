package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.TopNav;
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
import sal7ly.ui.screens.QuoteScreen;
import sal7ly.ui.screens.RequestDetailsScreen;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;

/**
 * Sal7ly desktop client - technician area (mock).
 *
 * Run:  java -cp out sal7ly.App
 * Screens are built from the Figma file; there is no API call anywhere.
 */
public class App {

    private final JFrame frame = new JFrame("صلحلي | لوحة الفني");
    private final JPanel cards = new JPanel(new CardLayout());
    private JPanel current;
    /** rebuilds the screen currently on show, so a window resize can re-lay it out */
    private Runnable builder;
    private final javax.swing.Timer resizeTimer;

    public App() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(cards);
        // the design is a fixed 1440x1024 canvas: when the window changes size the
        // canvas is re-fitted instead of letting the bar and footer drift off it
        resizeTimer = new javax.swing.Timer(150, e -> fitToWindow());
        resizeTimer.setRepeats(false);
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                resizeTimer.restart();
            }
        });
        showDashboard();
    }

    /** Fits the design canvas to the window and rebuilds the screen at that scale. */
    private void fitToWindow() {
        if (builder == null || !frame.isDisplayable()) {
            return;
        }
        int w = Math.max(1, frame.getContentPane().getWidth());
        int h = Math.max(1, frame.getContentPane().getHeight());
        double fit = Math.min(1.0, Math.min(w / (double) Theme.WIDTH, h / (double) Theme.HEIGHT));
        if (Math.abs(fit - Theme.scale()) < 0.005) {
            return;
        }
        Theme.setScale(fit);
        builder.run();
    }

    /** Builds a full page: the screen, with the top bar and footer over it. */
    public static JPanel compose(JPanel screen, String activeSection, boolean onboarding, TopNav.Listener listener) {
        return compose(screen, activeSection, onboarding, listener, null);
    }

    /** Same page, with the bell wired to the notifications screen. */
    public static JPanel compose(JPanel screen, String activeSection, boolean onboarding,
                                 TopNav.Listener listener, Runnable onBell) {
        JPanel page = new JPanel(null);
        page.setBackground(Theme.PAGE);
        // added first so it paints above the bar and footer; it only draws the
        // surfaces inside the content area, so nothing overlaps them
        screen.setBounds(0, 0, Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT));
        page.add(screen);

        TopNav nav = new TopNav(activeSection, onboarding, listener, onBell);
        nav.setBounds(0, 0, Theme.px(Theme.WIDTH), Theme.px(69));
        page.add(nav);

        Footer footer = new Footer();
        footer.setBounds(0, Theme.px(931), Theme.px(Theme.WIDTH), Theme.px(93));
        page.add(footer);

        // the bar and the footer span the window; the bar places its own children
        // against the edges, so a resize keeps both clusters where they belong
        page.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                nav.setSize(page.getWidth(), nav.getHeight());
                footer.setBounds(0, Math.max(0, page.getHeight() - footer.getHeight()),
                        page.getWidth(), footer.getHeight());
                // a window wider than the design keeps the canvas in the middle
                screen.setLocation(Math.max(0, (page.getWidth() - screen.getWidth()) / 2), 0);
            }
        });

        page.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT)));
        return page;
    }

    private void show(JPanel screen, String activeSection, boolean onboarding, Runnable rebuild) {
        JPanel page = compose(screen, activeSection, onboarding, this::onNavigate, this::showNotifications);
        if (current != null) {
            cards.remove(current);
        }
        current = page;
        cards.add(page, "page");
        cards.revalidate();
        cards.repaint();
        // pack only before the window is on screen: after that the size belongs to
        // whoever is dragging it, and the canvas fits itself to whatever they pick
        if (!frame.isDisplayable()) {
            frame.pack();
        }
        builder = rebuild;
    }

    /* ---------------- screens ---------------- */

    private void showDashboard() {
        show(new DashboardScreen(new DashboardScreen.Actions() {
            public void sendOffer(boolean emergency, String requestTitle) {
                showQuote(emergency, requestTitle);
            }

            public void openRequest(String requestTitle) {
                showRequestDetails(false, requestTitle);
            }

            public void openEmergencyList() {
                showEmergency();
            }
        }), "incoming", false, this::showDashboard);
    }

    private void showOffers() {
        show(new OffersScreen(new OffersScreen.Actions() {
            public void openOffer(String requestTitle) {
                showOfferDetails(requestTitle);
            }

            public void filter(int index) {
                // the screen rebuilds its own list; the app keeps no filter state
            }
        }), "offers", false, this::showOffers);
    }

    private void showOfferDetails(String requestTitle) {
        show(new OfferDetailsScreen(requestTitle, new OfferDetailsScreen.Actions() {
            public void edit(String title) {
                showQuote(false, title);
            }

            public boolean confirmWithdraw(String title) {
                Object[] options = {"أيوه، اسحب العرض", "لأ، سيبها"};
                int choice = JOptionPane.showOptionDialog(frame,
                        "متأكد إنك عايز تسحب عرض «" + title + "»؟\n"
                                + "العميل مش هيشوفه تاني، وتقدر تبعت عرض جديد طول ما الطلب مفتوح.",
                        "تأكيد سحب العرض", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                        null, options, options[1]);
                return choice == 0;
            }

            public void withdraw(String title) {
                showOffers();
            }

            public void back() {
                showOffers();
            }
        }), "offers", false, () -> showOfferDetails(requestTitle));
    }

    private void showJobs() {
        show(new JobsScreen(new JobsScreen.Actions() {
            public void openJob(String title) {
                showJobDetails(title, 0);
            }

            public void filter(int index) {
                // the screen filters its own rows
            }

            public void openEarnings() {
                showEarnings();
            }
        }), "jobs", false, this::showJobs);
    }

    private void showJobDetails(String title, int stage) {
        show(new JobDetailsScreen(title, stage, new JobDetailsScreen.Actions() {
            public void start(String jobTitle) {
                showJobDetails(jobTitle, Math.min(2, stage + 1));
            }

            public void finish(String jobTitle) {
                if (stage >= 3) {
                    JOptionPane.showMessageDialog(frame,
                            "الشغل اتسجل كإنه خلص.\nالعميل هو اللي بيأكد الاستلام، والفلوس بتتحول بعدها.",
                            "تم", JOptionPane.INFORMATION_MESSAGE);
                    showJobs();
                } else {
                    showJobDetails(jobTitle, stage + 1);
                }
            }

            public void back() {
                showJobs();
            }
        }), "jobs", false, () -> showJobDetails(title, stage));
    }

    /** "13 · /pro/jobs" - the one page over offers, running work and earnings. */
    private void showJobsHub() {
        show(new JobsHubScreen(new JobsHubScreen.Actions() {
            public void openOffers() {
                showOffers();
            }

            public void openJobs() {
                showJobs();
            }

            public void openEarnings() {
                showEarnings();
            }
        }), "jobs", false, this::showJobsHub);
    }

    private void showEarnings() {
        show(new EarningsScreen(() -> JOptionPane.showMessageDialog(frame,
                "طلب التحويل هيتفتح لما ربط البنك يشتغل.\nمفيش أي فلوس اتحركت دلوقتي.",
                "طلب تحويل", JOptionPane.INFORMATION_MESSAGE)), "jobs", false, this::showEarnings);
    }

    private void showQuote(final boolean emergency, final String requestTitle) {
        show(new QuoteScreen(emergency, requestTitle, new QuoteScreen.Actions() {
            private boolean sent;

            @Override
            public void submitted(String price, String eta, String note) {
                // the offer joins عروضي right away, so the next screen shows what was just sent
                State.I.addOffer(requestTitle, price, eta);
                sent = true;
            }

            @Override
            public void cancel() {
                if (sent) {
                    if (emergency) {
                        showEmergencyQuoteSent();
                    } else {
                        showOffers();
                    }
                } else if (emergency) {
                    showEmergency();
                } else {
                    showDashboard();
                }
            }
        }), "incoming", false, () -> showQuote(emergency, requestTitle));
    }

    private void showEmergencyQuoteSent() {
        show(new EmergencyQuoteSentScreen(new EmergencyQuoteSentScreen.Actions() {
            public void viewOffers() {
                showOffers();
            }

            public void backToRequests() {
                showEmergency();
            }
        }), "incoming", false, this::showEmergencyQuoteSent);
    }

    private void showVerificationApproved() {
        show(new VerificationApprovedScreen(new VerificationApprovedScreen.Actions() {
            public void startReceiving() {
                showDashboard();
            }

            public void viewProfile() {
                showProfile();
            }
        }), "account", false, this::showVerificationApproved);
    }

    private void showRequestDetails(boolean emergency, String requestTitle) {
        show(new RequestDetailsScreen(emergency, requestTitle, new RequestDetailsScreen.Actions() {
            public void sendOffer(boolean isEmergency, String title) {
                showQuote(isEmergency, title);
            }

            public boolean confirmDecline(String title) {
                // the last word belongs to the technician: a decline takes the
                // request off the list, so it is asked, not assumed
                Object[] options = {"أيوه، ارفض الطلب", "لأ، رجوع"};
                int choice = JOptionPane.showOptionDialog(frame,
                        "متأكد إنك عايز ترفض «" + title + "»؟\n"
                                + "الطلب هيتشال من قايمة الطلبات الواردة، والرفض مش بيأثر على تقييمك.",
                        "تأكيد رفض الطلب", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                        null, options, options[1]);
                return choice == 0;
            }

            public void decline(String title) {
                showDashboard();
            }
        }), "incoming", false, () -> showRequestDetails(emergency, requestTitle));
    }

    private void showProfile() {
        show(new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String name, String bio) {
                // one name, one place: the top bar and every screen read it from here
                State.I.name = name;
                State.I.bio = bio;
                showCoverage();
            }

            public void back() {
                showDashboard();
            }
        }, State.I.name, State.I.bio), "account", true, this::showProfile);
    }

    private void showDocuments() {
        show(new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() {
                showPortfolio();
            }

            public void back() {
                showIdentity();
            }
        }), "account", true, this::showDocuments);
    }

    /* ---------------- the rest of the onboarding wizard ---------------- */

    private void showCoverage() {
        show(new CoverageScreen(new CoverageScreen.Actions() {
            public void next(java.util.List<String> specialties, boolean emergency, int km) {
                State.I.specialties.clear();
                State.I.specialties.addAll(specialties);
                State.I.emergencyOptIn = emergency;
                State.I.coverageKm = km;
                showIdentity();
            }

            public void back() {
                showProfile();
            }
        }), "account", true, this::showCoverage);
    }

    private void showIdentity() {
        show(new IdentityScreen(new IdentityScreen.Actions() {
            public void next() {
                showDocuments();
            }

            public void back() {
                showCoverage();
            }
        }), "account", true, this::showIdentity);
    }

    private void showPortfolio() {
        show(new PortfolioScreen(new PortfolioScreen.Actions() {
            public void next(java.util.List<String> entries) {
                State.I.certificates.clear();
                State.I.certificates.addAll(entries);
                showReview();
            }

            public void back() {
                showDocuments();
            }
        }), "account", true, this::showPortfolio);
    }

    private void showReview() {
        show(new ReviewScreen(new ReviewScreen.Actions() {
            public void submit() {
                showVerificationStatus();
            }

            public void back() {
                showPortfolio();
            }
        }), "account", true, this::showReview);
    }

    private void showVerificationStatus() {
        show(new VerificationStatusScreen(new VerificationStatusScreen.Actions() {
            public void nudge() {
                JOptionPane.showMessageDialog(frame,
                        "طلبك اتبعت لفريق التوثيق.\nالمراجعة عادةً بتاخد 24 ساعة، وهنبلغك أول ما تخلص.",
                        "تم", JOptionPane.INFORMATION_MESSAGE);
                showVerificationApproved();
            }

            public void previewUnverified() {
                showNotVerified();
            }

            public void back() {
                showDashboard();
            }
        }), "account", true, this::showVerificationStatus);
    }

    /* ---------------- states and the emergency inbox ---------------- */

    private void showEmergency() {
        show(new EmergencyRequestsScreen(new EmergencyRequestsScreen.Actions() {
            public void sendOffer(String requestTitle) {
                showQuote(true, requestTitle);
            }

            public void openRequest(String requestTitle) {
                showRequestDetails(true, requestTitle);
            }

            public void back() {
                showDashboard();
            }
        }), "incoming", false, this::showEmergency);
    }

    private void showNotVerified() {
        show(new NotVerifiedScreen(new NotVerifiedScreen.Actions() {
            public void completeVerification() {
                showProfile();
            }

            public void back() {
                showDashboard();
            }
        }), "account", false, this::showNotVerified);
    }

    private void showNotifications() {
        show(new NotificationsScreen(new NotificationsScreen.Actions() {
            public void open(State.Note note) {
                note.read = true;
                openTarget(note.target);
            }

            public void markAllRead() {
                for (State.Note n : State.I.notes) {
                    n.read = true;
                }
                showNotifications();
            }
        }), "notes", false, this::showNotifications);
    }

    /** The screen a notification is about. */
    private void openTarget(String target) {
        switch (target) {
            case "offers":
                showOffers();
                break;
            case "job":
                showJobDetails("تركيب سخان غاز", 0);
                break;
            case "earnings":
                showEarnings();
                break;
            case "status":
                showVerificationStatus();
                break;
            case "incoming":
            default:
                showDashboard();
        }
    }

    private void onNavigate(String section) {
        switch (section) {
            case "incoming":
                showDashboard();
                break;
            case "offers":
                showOffers();
                break;
            case "account":
                showProfile();
                break;
            case "jobs":
                showJobsHub();
                break;
            default:
                JOptionPane.showMessageDialog(frame,
                        "«" + sectionName(section) + "» مش جزء من شاشات الفني هنا.",
                        "بره النطاق", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private String sectionName(String key) {
        switch (key) {
            case "offers": return "عروضي";
            case "jobs":   return "شغلي والأرباح";
            case "account": return "حسابي";
            default: return key;
        }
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
            App app = new App();
            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}
