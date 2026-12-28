package sal7ly;

import sal7ly.api.ApiClient;
import sal7ly.ui.admin.LoginFrame;
import sal7ly.ui.components.Logo;

import javax.swing.SwingUtilities;

public class AdminApp {
    public static void main(String[] args) {
        String url = System.getProperty("sal7ly.api.baseUrl", "http://localhost:5159");
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(new ApiClient(url));
            frame.setIconImages(Logo.appIcons());
            frame.setVisible(true);
        });
    }
}
