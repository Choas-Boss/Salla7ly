package sal7ly.ui.screens;

import sal7ly.model.Models.OpenRequestFeedItemDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;

import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;

/** Emergency requests open to the signed-in technician. */
public class EmergencyRequestsScreen extends BaseScreen {

    public interface Actions {
        void sendOffer(String requestTitle);
        void openRequest(String requestTitle);
        default void openRequest(OpenRequestFeedItemDto request) { openRequest(request.title()); }
        void back();
        default void quote(OpenRequestFeedItemDto request) { }
    }

    /** Empty list, kept for the preview tools. */
    public EmergencyRequestsScreen(Actions actions) {
        this(List.of(), actions);
    }

    public EmergencyRequestsScreen(List<OpenRequestFeedItemDto> items, Actions actions) {
        breadcrumb("\u0644\u0648\u062d\u0629 \u0627\u0644\u0641\u0646\u064a", "\u0637\u0644\u0628\u0627\u062a \u0627\u0644\u0637\u0648\u0627\u0631\u0626");
        heading("\u0637\u0644\u0628\u0627\u062a \u0627\u0644\u0637\u0648\u0627\u0631\u0626 \u0627\u0644\u0639\u0627\u062c\u0644\u0629",
                "\u0627\u0628\u0639\u062a \u0639\u0631\u0636\u0643 \u0628\u062f\u0631\u064a");

        JPanel list = new JPanel(null);
        list.setBackground(Theme.PAGE);
        list.setPreferredSize(new Dimension(Theme.px(CONTENT_W - 20),
                Theme.px(Math.max(1, items.size()) * 172)));

        if (items.isEmpty()) {
            list.add(label("\u0644\u0627 \u062a\u0648\u062c\u062f \u0637\u0644\u0628\u0627\u062a \u0637\u0648\u0627\u0631\u0626 \u062d\u0627\u0644\u064a\u0627",
                    Theme.medium(16), Theme.MUTED, 0, 40, CONTENT_W - 20, 30, JLabel.CENTER));
        }

        for (int i = 0; i < items.size(); i++) {
            final OpenRequestFeedItemDto item = items.get(i);
            Card card = new Card(Theme.SURFACE, new Color(0xF7C9C5), Theme.R_CARD);
            card.setBounds(0, Theme.px(i * 172), Theme.px(CONTENT_W - 20), Theme.px(152));
            list.add(card);

            Pill chip = new Pill("\u0637\u0648\u0627\u0631\u0626", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
            chip.setBounds(Theme.px(24), Theme.px(24), Theme.px(78), Theme.px(28));
            card.add(chip);

            int textW = CONTENT_W - 340;
            card.add(label(item.title(), Theme.bold(22), Theme.INK, 295, 22, textW, 32, JLabel.RIGHT));
            card.add(label(item.categoryNameEn() + " - " + item.cityNameEn(),
                    Theme.regular(13), Theme.MUTED, 295, 60, textW, 22, JLabel.RIGHT));
            card.add(label(item.description(), Theme.regular(13), Theme.MUTED, 295, 96, textW, 22, JLabel.RIGHT));

            FlatButton send = new FlatButton("\u0627\u0628\u0639\u062a \u0639\u0631\u0636\u0643", FlatButton.Variant.DANGER, Theme.R_CTRL, 15);
            send.setBounds(Theme.px(24), Theme.px(88), Theme.px(130), Theme.px(44));
            send.addActionListener(e -> actions.quote(item));
            card.add(send);

            FlatButton details = new FlatButton("\u0627\u0644\u062a\u0641\u0627\u0635\u064a\u0644", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
            details.setBounds(Theme.px(164), Theme.px(88), Theme.px(100), Theme.px(44));
            details.addActionListener(e -> actions.openRequest(item));
            card.add(details);
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(Theme.px(40));
        scroll.setBounds(Theme.px(MARGIN), Theme.px(248), Theme.px(CONTENT_W), Theme.px(590));
        add(scroll);

        FlatButton back = new FlatButton("\u0631\u062c\u0648\u0639", FlatButton.Variant.GHOST, Theme.R_CTRL, 14);
        back.setBounds(Theme.px(MARGIN), Theme.px(860), Theme.px(140), Theme.px(44));
        back.addActionListener(e -> actions.back());
        add(back);
    }
}