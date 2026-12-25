package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * "13 · /pro — لوحة الفني: الطلبات الواردة"
 * Technician incoming-requests dashboard. Dummy data, real controls.
 *
 * The page surface (banner, cards) is painted in paintComponent; every piece of
 * text and every button is a real Swing component sitting on top of it.
 */
public class DashboardScreen extends JPanel {

    public interface Actions {
        void sendOffer(boolean emergency, String requestTitle);

        void openRequest(String requestTitle);

        void openEmergencyList();
    }

    public DashboardScreen(Actions actions) {
        setLayout(null);
        setOpaque(false);

        breadcrumb();

        add(label("2", Theme.bold(36), Theme.NAVY, 184, 198, 222, 49, JLabel.RIGHT));
        add(label("طلب وارد · منها طلب طوارئ", Theme.regular(12), Theme.MUTED, 184, 251, 222, 23, JLabel.RIGHT));

        add(label("لوحة الفني", Theme.regular(12), new Color(0xA9BFE2), 1180, 174, 100, 26, JLabel.RIGHT));
        add(label("الطلبات الواردة", Theme.bold(36), Color.WHITE, 478, 212, 802, 49, JLabel.RIGHT));
        add(label("راجع طلبات الصيانة الواردة وابعت عرضك للطلب المناسب.",
                Theme.regular(12), new Color(0xE6EDF7), 478, 270, 802, 29, JLabel.RIGHT));

        add(label("طلبات الصيانة", Theme.bold(20), Theme.INK, 112, 353, 1216, 27, JLabel.RIGHT));
        add(label("ابدأ بطلب الطوارئ أو راجع تفاصيل طلب الصيانة.",
                Theme.regular(12), Theme.MUTED, 112, 384, 1216, 26, JLabel.RIGHT));

        // ---- emergency request ----
        final String emergencyTitle = "تسريب مياه شديد من محبس الغسالة";
        Pill emergencyPill = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
        emergencyPill.setBounds(Theme.px(1221), Theme.px(462), Theme.px(74), Theme.px(26));
        add(emergencyPill);

        add(label(emergencyTitle, Theme.bold(20), Theme.INK, 998, 496, 297, 27, JLabel.RIGHT));

        FlatButton sendEmergency = new FlatButton("ابعت عرضك", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
        sendEmergency.setBounds(Theme.px(145), Theme.px(462), Theme.px(123), Theme.px(59));
        sendEmergency.addActionListener(e -> actions.sendOffer(true, emergencyTitle));
        add(sendEmergency);

        FlatButton allEmergency = new FlatButton("كل طلبات الطوارئ", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
        allEmergency.setBounds(Theme.px(145), Theme.px(534), Theme.px(170), Theme.px(38));
        allEmergency.addActionListener(e -> actions.openEmergencyList());
        add(allEmergency);

        // ---- normal request ----
        final String normalTitle = "تسريب مياه تحت حوض المطبخ";
        Pill requestPill = new Pill("طلب صيانة", Theme.CHIP, Theme.NAVY, Theme.R_CHIP, 12f, false);
        requestPill.setBounds(Theme.px(1218), Theme.px(611), Theme.px(78), Theme.px(26));
        add(requestPill);

        add(label(normalTitle, Theme.bold(20), Theme.INK, 1044, 645, 252, 27, JLabel.RIGHT));
        add(label("مدينة السادات · 1.8 كم", Theme.regular(16), Theme.MUTED, 1153, 680, 143, 24, JLabel.RIGHT));

        FlatButton details = new FlatButton("التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        details.setBounds(Theme.px(145), Theme.px(636), Theme.px(105), Theme.px(51));
        details.addActionListener(e -> actions.openRequest(normalTitle));
        add(details);
    }

    private void breadcrumb() {
        add(label("لوحة الفني", Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(label("الطلبات الواردة", Theme.medium(12), Theme.INK, 1188, 101, 68, 18, JLabel.RIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // banner
        Ui.roundRect(g2, Theme.NAVY, Theme.px(112), Theme.px(139), Theme.px(1216), Theme.px(194), Theme.fx(16));
        // white counter card inside it
        Ui.roundRect(g2, Color.WHITE, Theme.px(160), Theme.px(182), Theme.px(270), Theme.px(108), Theme.fx(16));
        // emergency request
        Ui.roundRect(g2, Theme.EMERGENCY_BG, Theme.px(112), Theme.px(426), Theme.px(1216), Theme.px(150), Theme.fx(16));
        Ui.roundBorder(g2, Theme.EMERGENCY, Math.max(1f, Theme.fx(1)), Theme.px(112), Theme.px(426),
                Theme.px(1216), Theme.px(150), Theme.fx(16));
        // normal request
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(112), Theme.px(590), Theme.px(1216), Theme.px(143), Theme.fx(16));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(112), Theme.px(590),
                Theme.px(1216), Theme.px(143), Theme.fx(16));

        g2.dispose();
    }

    private JLabel label(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        // slack so a hair of metric drift at a scaled window never clips the text;
        // the alignment anchor keeps the words where the design puts them
        int pad = 20;
        int lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }
}
