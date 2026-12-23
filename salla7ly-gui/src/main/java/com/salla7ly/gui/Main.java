package com.salla7ly.gui;

import com.salla7ly.gui.api.ApiClient;
import com.salla7ly.gui.api.HttpApiClient;
import com.salla7ly.gui.api.MockApiClient;
import com.salla7ly.gui.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        MockApiClient client = new MockApiClient();
        // ApiClient api = new HttpApiClient();
        SwingUtilities.invokeLater(() -> new MainFrame(client).setVisible(true));
    }
}