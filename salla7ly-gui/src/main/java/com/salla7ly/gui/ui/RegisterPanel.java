package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import javax.swing.*;

public class RegisterPanel extends JPanel {
    public RegisterPanel(MainFrame frame, ApiClient api) {
        add(new JLabel("شاشة إنشاء حساب (قريباً)"));
        JButton back = new JButton("رجوع");
        back.addActionListener(e -> frame.showScreen("login"));
        add(back);
    }
}