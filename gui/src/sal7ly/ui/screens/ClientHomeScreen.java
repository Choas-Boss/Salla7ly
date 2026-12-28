package sal7ly.ui.screens;

import sal7ly.model.Models.PagedResult;
import sal7ly.model.Models.RepairRequestSummaryDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ClientHomeScreen extends JPanel {

    public ClientHomeScreen(Supplier<PagedResult<RepairRequestSummaryDto>> requests,
                            Consumer<RepairRequestSummaryDto> follow,
                            Runnable newRequest, Runnable myRequests) {
        setLayout(null);
        setOpaque(false);

        JButton add = new FlatButton("\u0637\u0644\u0628 \u0635\u064a\u0627\u0646\u0629 \u062c\u062f\u064a\u062f", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 16);
        add.addActionListener(e -> newRequest.run());
        Place.at(this, add, 110, 100, 230, 50);
        JButton mine = new FlatButton("\u0637\u0644\u0628\u0627\u062a\u064a", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 16);
        mine.addActionListener(e -> myRequests.run());
        Place.at(this, mine, 356, 100, 140, 50);

        Place.text(this, "\u0637\u0644\u0628\u0627\u062a \u0627\u0644\u0637\u0648\u0627\u0631\u0626 \u0627\u0644\u0645\u0641\u062a\u0648\u062d\u0629", Theme.bold(24), Theme.INK,
                JLabel.RIGHT, 830, 105, 500, 40);
        JLabel state = Place.text(this, "\u062c\u0627\u0631\u064a \u0627\u0644\u062a\u062d\u0645\u064a\u0644...", Theme.regular(15), Theme.MUTED,
                JLabel.CENTER, 110, 200, 1220, 30);

        new SwingWorker<PagedResult<RepairRequestSummaryDto>, Void>() {
            @Override protected PagedResult<RepairRequestSummaryDto> doInBackground() {
                return requests.get();
            }
            @Override protected void done() {
                try {
                    List<RepairRequestSummaryDto> open = get().items().stream()
                            .filter(r -> r.isEmergency()
                                    && !"Completed".equals(String.valueOf(r.status()))
                                    && !"Cancelled".equals(String.valueOf(r.status())))
                            .sorted((a, b) -> Long.compare(b.id(), a.id()))
                            .toList();
                    if (open.isEmpty()) {
                        state.setText("\u0645\u0641\u064a\u0634 \u0637\u0644\u0628\u0627\u062a \u0637\u0648\u0627\u0631\u0626 \u0645\u0641\u062a\u0648\u062d\u0629");
                    } else {
                        state.setVisible(false);
                        list(open, follow);
                    }
                } catch (Exception ex) {
                    state.setText("\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0637\u0644\u0628\u0627\u062a");
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    private void list(List<RepairRequestSummaryDto> open, Consumer<RepairRequestSummaryDto> follow) {
        JPanel column = new JPanel(null);
        column.setBackground(Theme.PAGE);
        column.setPreferredSize(new Dimension(Theme.px(1200), Theme.px(open.size() * 126)));

        for (int i = 0; i < open.size(); i++) {
            RepairRequestSummaryDto request = open.get(i);
            RoundPanel card = new RoundPanel(Theme.EMERGENCY_BG, Theme.EMERGENCY, 12);
            Place.at(column, card, 0, i * 126, 1200, 110);
            Place.at(card, new Pill("\u0637\u0648\u0627\u0631\u0626", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true),
                    1098, 16, 78, 28);
            Place.text(card, "#" + request.id() + "  " + request.categoryNameAr(), Theme.regular(13), Theme.MUTED,
                    JLabel.RIGHT, 700, 18, 380, 24);
            Place.text(card, request.description(), Theme.bold(20), Theme.INK,
                    JLabel.RIGHT, 260, 60, 916, 32);
            JButton button = new FlatButton("\u0645\u062a\u0627\u0628\u0639\u0629 \u0627\u0644\u0637\u0648\u0627\u0631\u0626", FlatButton.Variant.DANGER, Theme.R_CTRL, 15);
            button.addActionListener(e -> follow.accept(request));
            Place.at(card, button, 24, 32, 180, 46);
        }

        JScrollPane scroll = new JScrollPane(column);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(Theme.px(40));
        Place.at(this, scroll, 110, 175, 1220, 735);
        revalidate();
        repaint();
    }
}