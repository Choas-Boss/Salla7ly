package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import javax.swing.*;

public class ClientDashboard extends JPanel {
    public ClientDashboard(MainFrame frame, ApiClient api) {
        add(new JLabel("لوحة تحكم العميل (قريباً)"));

        // مؤقت للتجربة، متعملوش commit
        JButton testOffers = new JButton("جرّب شاشة العروض");
        testOffers.addActionListener(e -> frame.showOffers(1));
        add(testOffers);
    }
}