package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * "13 · /pro — طلبات الطوارئ العاجلة"
 * The emergency-only inbox: the requests that close if nobody answers in time.
 *
 * The list is the design's sample. Every button goes somewhere: sending an
 * offer opens the emergency quote, and going back returns to the inbox.
 */
public class EmergencyRequestsScreen extends BaseScreen {

    public interface Actions {
        void sendOffer(String requestTitle);

        void openRequest(String requestTitle);

        void back();
    }

    private static final String[][] EMERGENCIES = {
            {"تسريب مياه شديد من محبس الغسالة", "مدينة السادات · المنطقة الرابعة · من 8 دقايق", "فاضل 12 دقيقة"},
            {"ماسورة مكسورة في الحمام والدور اللي تحت اتأثر", "مدينة السادات · المنطقة الثانية · من 3 دقايق", "فاضل 17 دقيقة"},
    };

    public EmergencyRequestsScreen(Actions actions) {
        breadcrumb("لوحة الفني", "طلبات الطوارئ");
        heading("طلبات الطوارئ العاجلة", "الطلبات دي بتقفل لو محدش رد في الوقت. ابعت عرضك بدري.");

        for (int i = 0; i < EMERGENCIES.length; i++) {
            final String title = EMERGENCIES[i][0];
            int y = 248 + i * 172;

            Card card = new Card(Theme.SURFACE, new Color(0xF7C9C5), Theme.R_CARD);
            card.setBounds(Theme.px(MARGIN), Theme.px(y), Theme.px(CONTENT_W), Theme.px(152));
            add(card);

            Edge edge = new Edge();
            edge.setBounds(0, 0, Theme.px(14), Theme.px(152));
            card.add(edge);

            Pill chip = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            chip.setBounds(Theme.px(24), Theme.px(24), Theme.px(78), Theme.px(28));
            card.add(chip);

            card.add(label(title, Theme.bold(22), Theme.INK, 300, 22, 900, 32, JLabel.RIGHT));
            card.add(label(EMERGENCIES[i][1], Theme.regular(13), Theme.MUTED, 300, 60, 900, 22, JLabel.RIGHT));
            card.add(label(EMERGENCIES[i][2], Theme.medium(13), Theme.EMERGENCY, 300, 96, 900, 22, JLabel.RIGHT));

            FlatButton send = new FlatButton("ابعت عرضك", FlatButton.Variant.DANGER, Theme.R_CTRL, 15);
            send.setBounds(Theme.px(24), Theme.px(88), Theme.px(130), Theme.px(44));
            send.addActionListener(e -> actions.sendOffer(title));
            card.add(send);

            FlatButton details = new FlatButton("التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
            details.setBounds(Theme.px(164), Theme.px(88), Theme.px(100), Theme.px(44));
            details.addActionListener(e -> actions.openRequest(title));
            card.add(details);
        }

        FlatButton back = new FlatButton("رجوع للطلبات الواردة", FlatButton.Variant.GHOST, Theme.R_CTRL, 14);
        back.setBounds(Theme.px(MARGIN), Theme.px(600), Theme.px(210), Theme.px(44));
        back.addActionListener(e -> actions.back());
        add(back);

        add(label("الطلب الطارئ بيظهر هنا لوحده، وبيتشال أول ما حد يبعت عرض أو الوقت يخلص.",
                Theme.regular(12), Theme.MUTED, MARGIN, 660, CONTENT_W, 20, JLabel.RIGHT));
    }

    /** The red strip down the right edge of an emergency card. */
    private static class Edge extends JPanel {
        Edge() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ui.roundRect(g2, Theme.EMERGENCY, 0, Theme.px(14), Theme.px(6), getHeight() - Theme.px(28), Theme.px(3));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
