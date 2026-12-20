package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import javax.swing.*;
import java.awt.*;

public class OfferComparisonPanel extends JPanel {
    public OfferComparisonPanel(MainFrame frame, ApiClient api) {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("عروض الفنيين على طلبك");
        add(title, BorderLayout.NORTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        listModel.addElement("فني 1 — 250 جنيه — يوصل الساعة 5");
        listModel.addElement("فني 2 — 300 جنيه — يوصل الساعة 4");

        JList<String> offersList = new JList<>(listModel);
        add(new JScrollPane(offersList), BorderLayout.CENTER);

        JButton acceptButton = new JButton("قبول العرض المختار");
        add(acceptButton, BorderLayout.SOUTH);
    }
}