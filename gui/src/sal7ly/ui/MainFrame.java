// ui/MainFrame.java
package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import javax.swing.*;
import java.awt.*;
import java.util.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);
    private final Map<String, JPanel> screens = new HashMap<>();
    private final ApiClient api;
    private final ReviewPanel reviewPanel;
    private OfferComparisonPanel offersPanel;

    public MainFrame(ApiClient api) {
        this.api = api;
        setTitle("صلحلي - Salla7ly");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        reviewPanel = new ReviewPanel(this, api);

        register("login", new LoginPanel(this, api));
        register("register", new RegisterPanel(this, api));
        register("dashboard", new ClientDashboard(this, api));
        register("review", reviewPanel);

        add(container);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        showScreen("login");
    }

    private void register(String name, JPanel panel) {
        screens.put(name, panel);
        container.add(panel, name);
    }

    public void showScreen(String name) {
        cardLayout.show(container, name);
        JPanel p = screens.get(name);
        if (p instanceof Refreshable r) r.onShow();
    }

    public void openReview(int requestId) {
        reviewPanel.setRequestId(requestId);
        showScreen("review");
    }

    /** يفتح شاشة مقارنة العروض لطلب معين */
    public void showOffers(long requestId) {
        if (offersPanel != null) {
            container.remove(offersPanel);
        }
        offersPanel = new OfferComparisonPanel(
                api,
                requestId,
                () -> showScreen("dashboard"),
                () -> showScreen("dashboard"));
        container.add(offersPanel, "offers");
        container.revalidate();
        cardLayout.show(container, "offers");
    }
}