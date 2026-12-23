package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.TopNav;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.DocumentsScreen;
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
    /** the technician's own words for the profile step, held for this session */
    private String profileName = ProfileScreen.DEFAULT_NAME;
    private String profileBio = ProfileScreen.DEFAULT_BIO;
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
        JPanel page = new JPanel(null);
        page.setBackground(Theme.PAGE);
        // added first so it paints above the bar and footer; it only draws the
        // surfaces inside the content area, so nothing overlaps them
        screen.setBounds(0, 0, Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT));
        page.add(screen);

        TopNav nav = new TopNav(activeSection, onboarding, listener);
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
        JPanel page = compose(screen, activeSection, onboarding, this::onNavigate);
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
        }), "incoming", false, this::showDashboard);
    }

    private void showQuote(boolean emergency, String requestTitle) {
        show(new QuoteScreen(emergency, requestTitle, this::showDashboard), "incoming", false,
                () -> showQuote(emergency, requestTitle));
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
                // no server yet: the values are held for this session, so leaving the
                // step and coming back shows what the technician typed instead of resetting
                profileName = name;
                profileBio = bio;
                showDocuments();
            }

            public void back() {
                showDashboard();
            }
        }, profileName, profileBio), "account", false, this::showProfile);
    }

    private void showDocuments() {
        show(new DocumentsScreen(new DocumentsScreen.Actions() {
            public void next() {
                JOptionPane.showMessageDialog(frame,
                        "الملفات اتسجلت على الجهاز بس (مفيش رفع).\n"
                                + "الرفع الحقيقي مستني ربط الـAPI.",
                        "تم", JOptionPane.INFORMATION_MESSAGE);
                showDashboard();
            }

            public void back() {
                showProfile();
            }
        }), "account", false, this::showDocuments);
    }

    private void onNavigate(String section) {
        switch (section) {
            case "incoming":
                showDashboard();
                break;
            case "account":
                showProfile();
                break;
            case "offers":
            case "jobs":
                JOptionPane.showMessageDialog(frame,
                        "«" + sectionName(section) + "» مش جزء من الشاشات المسندة هنا،\n"
                                + "فهي بره نطاق الموك ده.",
                        "بره النطاق", JOptionPane.INFORMATION_MESSAGE);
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
            case "store":  return "متجر قطع الغيار";
            case "orders": return "طلباتي";
            case "home":   return "الرئيسية";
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
