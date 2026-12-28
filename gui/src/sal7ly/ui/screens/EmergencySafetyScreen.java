package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;

public class EmergencySafetyScreen extends JPanel {

    public EmergencySafetyScreen(Runnable next) {
        setLayout(null);
        setOpaque(false);
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.EMERGENCY, 12);
        Place.at(this, card, 432, 100, 576, 290);
        Place.text(card, "\u0644\u0648 \u0641\u064a\u0647 \u062e\u0637\u0631 \u0639\u0644\u0649 \u062d\u064a\u0627\u062a\u0643\u060c \u0627\u062a\u0635\u0644 \u0628\u0627\u0644\u0637\u0648\u0627\u0631\u0626 \u0627\u0644\u0623\u0648\u0644",
                Theme.bold(22), Theme.EMERGENCY, JLabel.RIGHT, 24, 24, 528, 36);

        RoundPanel numbers = new RoundPanel(Theme.EMERGENCY_BG, Theme.R_CTRL);
        Place.at(card, numbers, 24, 80, 528, 110);
        number(numbers, "123", "\u0627\u0644\u0625\u0633\u0639\u0627\u0641", 272, 20);
        number(numbers, "122", "\u0627\u0644\u0646\u062c\u062f\u0629", 16, 20);
        number(numbers, "129", "\u0637\u0648\u0627\u0631\u0626 \u0627\u0644\u063a\u0627\u0632", 272, 62);
        number(numbers, "180", "\u0627\u0644\u0645\u0637\u0627\u0641\u0626", 16, 62);

        JButton ok = new FlatButton("\u0641\u0647\u0645\u062a\u060c \u0643\u0645\u0644", FlatButton.Variant.DANGER, Theme.R_CTRL, 16);
        ok.addActionListener(e -> next.run());
        Place.at(card, ok, 24, 214, 528, 50);
    }

    private static void number(JComponent box, String digits, String name, int x, int y) {
        Place.text(box, name, Theme.medium(16), Theme.INK, JLabel.RIGHT, x + 60, y, 180, 28);
        Place.text(box, digits, Theme.bold(18), Theme.EMERGENCY, JLabel.RIGHT, x, y, 50, 28);
    }
}