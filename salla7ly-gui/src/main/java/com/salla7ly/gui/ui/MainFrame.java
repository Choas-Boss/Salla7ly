package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);
    private final ApiClient api;
    private OfferComparisonPanel offersPanel;

    public MainFrame(ApiClient api) {
        this.api = api;
        setTitle("صلحلي - Salla7ly");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        container.add(new LoginPanel(this, api), "login");
        container.add(new RegisterPanel(this, api), "register");
        container.add(new ClientDashboard(this, api), "dashboard");

        add(container);
        showScreen("login");
    }

    public void showScreen(String name) {
        cardLayout.show(container, name);
    }

    /** بيفتح شاشة مقارنة العروض لطلب معين */
    public void showOffers(long requestId) {
        if (offersPanel != null) {
            container.remove(offersPanel);
        }
        offersPanel = new OfferComparisonPanel(
                api,
                requestId,
                () -> showScreen("dashboard"),   // رجوع
                () -> showScreen("dashboard"));  // بعد القبول
        container.add(offersPanel, "offers");
        container.revalidate();
        showScreen("offers");
    }
}