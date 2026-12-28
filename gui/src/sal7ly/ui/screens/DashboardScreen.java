package sal7ly.ui.screens;

import sal7ly.model.Models.OpenRequestFeedItemDto;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

/** Technician dashboard. Live request data is supplied by GET /api/technician/feed. */
public class DashboardScreen extends JPanel {

    public interface Actions {
        /** Retained only for compatibility with the existing design/self-test. There is no Offers API. */
        default void sendOffer(boolean emergency, String requestTitle) { }
        void openRequest(String requestTitle);
        default void openRequest(OpenRequestFeedItemDto request) { openRequest(request.title()); }
        default void openJobs() { }
        default void quote(OpenRequestFeedItemDto request) { }
    }

    private final List<OpenRequestFeedItemDto> requests;

    /** Compatibility constructor used by the visual self-test. */
    public DashboardScreen(Actions actions) {
        this(List.of(), actions);
    }

    public DashboardScreen(List<OpenRequestFeedItemDto> requests, Actions actions) {
        this.requests = requests == null ? List.of() : List.copyOf(requests);
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        breadcrumb();
        add(label("لوحة الفني", Theme.regular(12), new Color(0xA9BFE2), 1180, 174, 100, 26, JLabel.RIGHT));
        add(label("الطلبات الواردة", Theme.bold(36), Color.WHITE, 478, 212, 802, 49, JLabel.RIGHT));
        add(label("طلبات الصيانة المفتوحة المتاحة لك حسب المدينة والتخصص.",
                Theme.regular(12), new Color(0xE6EDF7), 478, 270, 802, 29, JLabel.RIGHT));

        add(label(String.valueOf(this.requests.size()), Theme.bold(36), Theme.NAVY,
                184, 198, 222, 49, JLabel.RIGHT));
        add(label("طلب وارد من السيرفر", Theme.regular(12), Theme.MUTED,
                184, 251, 222, 23, JLabel.RIGHT));

        add(label("طلبات الصيانة", Theme.bold(20), Theme.INK, 112, 353, 1216, 27, JLabel.RIGHT));
        add(label("افتح تفاصيل الطلب لمراجعة البيانات المتاحة.",
                Theme.regular(12), Theme.MUTED, 112, 384, 1216, 26, JLabel.RIGHT));

        if (this.requests.isEmpty()) {
            add(label("لا توجد طلبات متاحة حاليًا.", Theme.medium(18), Theme.MUTED,
                    112, 470, 1216, 50, JLabel.CENTER));
        } else {
            int shown = Math.min(this.requests.size(), 4);
            for (int i = 0; i < shown; i++) {
                addRequestCard(this.requests.get(i), 426 + i * 116);
            }
            if (this.requests.size() > shown) {
                add(label("يتم عرض أول " + shown + " طلبات. يمكنك تحديث القائمة لاحقًا.",
                        Theme.regular(11), Theme.MUTED, 112, 895, 1216, 20, JLabel.RIGHT));
            }
        }
    }

    private void addRequestCard(OpenRequestFeedItemDto item, int y) {
        boolean emergency = item.isEmergency();
        RoundPanel card = emergency
                ? new RoundPanel(Theme.EMERGENCY_BG, Theme.EMERGENCY, Theme.R_CARD)
                : new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setBounds(Theme.px(112), Theme.px(y), Theme.px(1216), Theme.px(104));

        String title = item.title() == null || item.title().isBlank()
                ? (item.description() == null ? "طلب صيانة رقم " + item.id() : item.description())
                : item.title();
        card.add(label(title, Theme.bold(18), Theme.INK, 170, 12, 1010, 24, JLabel.RIGHT));

        String city = item.cityNameEn() == null ? "" : item.cityNameEn();
        String category = item.categoryNameEn() == null ? "" : item.categoryNameEn();
        card.add(label(category + (city.isBlank() ? "" : " · " + city), Theme.regular(12), Theme.MUTED,
                170, 42, 1010, 20, JLabel.RIGHT));

        card.add(label(item.description() == null ? "" : item.description(),
                Theme.regular(11), Theme.MUTED, 170, 66, 1010, 20, JLabel.RIGHT));

        if (emergency) {
            Pill pill = new Pill("طوارئ", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            pill.setBounds(Theme.px(28), Theme.px(14), Theme.px(74), Theme.px(26));
            card.add(pill);
        }

        FlatButton details = new FlatButton("التفاصيل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        details.setBounds(Theme.px(24), Theme.px(52), Theme.px(112), Theme.px(38));
        details.addActionListener(e -> fireRequestAction(item));
        card.add(details);
        FlatButton offer = new FlatButton("قدّم عرض", emergency ? FlatButton.Variant.DANGER
                : FlatButton.Variant.PRIMARY, Theme.R_CTRL, 13);
        offer.setBounds(Theme.px(146), Theme.px(52), Theme.px(112), Theme.px(38));
        offer.addActionListener(e -> { if (actions != null) actions.quote(item); });
        card.add(offer);
        add(card);
    }

    private void fireRequestAction(OpenRequestFeedItemDto item) {
        // The action listener is installed by the constructor's active Actions instance.
        if (actions != null) actions.openRequest(item);
    }

    private Actions actions;

    private void breadcrumb() {
        add(label("لوحة الفني", Theme.medium(12), Theme.MUTED, 1265, 101, 64, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1246, 101, 12, 18, JLabel.CENTER));
        add(label("الطلبات الواردة", Theme.medium(12), Theme.INK, 1188, 101, 68, 18, JLabel.RIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ui.roundRect(g2, Theme.NAVY, Theme.px(112), Theme.px(139), Theme.px(1216), Theme.px(194), Theme.fx(16));
        Ui.roundRect(g2, Color.WHITE, Theme.px(160), Theme.px(182), Theme.px(270), Theme.px(108), Theme.fx(16));
        g2.dispose();
    }

    private JLabel label(String text, Font font, Color color, int x, int y, int width, int height, int align) {
        JLabel label = new JLabel(text == null ? "" : text);
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(align);
        int pad = 20;
        int labelX = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        label.setBounds(Theme.px(labelX), Theme.px(y), Theme.px(width + pad), Theme.px(height));
        return label;
    }
}
