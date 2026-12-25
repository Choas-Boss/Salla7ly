package sal7ly;

import sal7ly.ui.Theme;
import sal7ly.ui.screens.AccountSettingsPanel;
import sal7ly.ui.screens.NewRequestPanel;

import javax.swing.*;
import java.awt.*;

/** Sal7ly desktop client - client (customer) area. */
public class ClientApp {

    private final JFrame frame = new JFrame("صلحلي");

    private ClientApp() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }


    private void navigate(String section) {
        switch (section) {
            case "account" -> show(new AccountSettingsPanel(this::navigate));
            case "home", "orders" -> show(new NewRequestPanel(this::navigate));
            default -> JOptionPane.showMessageDialog(frame, "الشاشة دي لسه ما اتعملتش");
        }
    }

    private void show(JPanel screen) {
        frame.setContentPane(screen);
        frame.pack();
        frame.revalidate();
        frame.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.load();
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            double fit = Math.min((screen.width * 0.94) / Theme.WIDTH,
                    (screen.height * 0.90) / Theme.HEIGHT);
            Theme.setScale(Math.min(1.0, fit));
            ClientApp app = new ClientApp();
            app.navigate("account");
            app.frame.setLocationRelativeTo(null);
            app.frame.setVisible(true);
        });
    }
}