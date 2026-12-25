package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.ui.admin.LoginFrame;

import javax.swing.SwingUtilities;

public class AdminApp {
    public static void main(String[] args) {
        String url = System.getProperty("sal7ly.api.baseUrl", "http://localhost:5159");
        SwingUtilities.invokeLater(() -> new LoginFrame(new ApiClient(url)).setVisible(true));
    }
}
