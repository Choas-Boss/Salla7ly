package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.TopNav;
import sal7ly.ui.screens.DashboardScreen;
import sal7ly.ui.screens.DocumentsScreen;
import sal7ly.ui.screens.ProfileScreen;
import sal7ly.ui.screens.QuoteScreen;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import sal7ly.api.ApiClient;
import sal7ly.api.JobsApi;
import sal7ly.ui.screens.JobTrackingScreen;
import sal7ly.ui.screens.PartsApprovalScreen;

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
    private final ApiClient apiClient = new ApiClient("http://localhost:5260");
    private final JobsApi jobsApi = new JobsApi(apiClient);
    private int demoRequestId = 2; // رقم الطلب للتجربة (زي اللي في FixItForMe.Api.http)

    public App() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(cards);
        showDashboard();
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

        page.setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT)));
        return page;
    }

    private void show(JPanel screen, String activeSection, boolean onboarding) {
        JPanel page = compose(screen, activeSection, onboarding, this::onNavigate);
        if (current != null) {
            cards.remove(current);
        }
        current = page;
        cards.add(page, "page");
        cards.revalidate();
        cards.repaint();
        frame.pack();
    }

    /* ---------------- screens ---------------- */

    private void showDashboard() {
        show(new DashboardScreen(new DashboardScreen.Actions() {
            public void sendOffer(boolean emergency, String requestTitle) {
                showQuote(emergency, requestTitle);
            }

            public void openRequest(String requestTitle) {
                Object[] options = {"ابعت عرض سعر", "إغلاق"};
                int pick = JOptionPane.showOptionDialog(frame,
                        requestTitle + "\n\nسباكة · مدينة السادات · 1.8 كم\n"
                                + "في تنقيط مياه مستمر من خرطوم الصرف تحت حوض المطبخ.\n\n"
                                + "شاشة تفاصيل الطلب الكاملة لسه مش في الفيجما، فالملخص ده اللي موجود.",
                        "تفاصيل الطلب", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                        null, options, options[0]);
                if (pick == 0) {
                    showQuote(false, requestTitle);
                }
            }
        }), "incoming", false);
    }

    private void showQuote(boolean emergency, String requestTitle) {
        show(new QuoteScreen(emergency, requestTitle, this::showDashboard), "incoming", false);
    }

    private void showProfile() {
        show(new ProfileScreen(new ProfileScreen.Actions() {
            public void next(String name, String bio) {
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "الاسم مطلوب قبل ما تكمّل.",
                            "بيانات ناقصة", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                showDocuments();
            }

            public void back() {
                showDashboard();
            }
        }), "account", false);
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
        }), "account", false);
    }
    private void showJobTracking(boolean isTechnician) {
        show(new JobTrackingScreen(2, isTechnician, this::showPartsApproval),
                isTechnician ? "jobs" : "orders", !isTechnician);
    }

    private void showPartsApproval() {
        show(new PartsApprovalScreen(() -> showJobTracking(false)), "orders", true);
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
                showJobTracking(true);// شاشة العميل لموافقة قطع الغيار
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
