package sal7ly.ui.screens;

import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.EmergencyServiceDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class EmergencyRequestScreen extends JPanel {

    public record Form(long categoryId, int hazard, String description, String street, String building) {}

    /** Same order as the HazardTypes rows in the database (ids 1, 2, 3). */
    private static final String[] HAZARDS = {"\u062a\u0633\u0631\u064a\u0628 \u063a\u0627\u0632",
            "\u062e\u0637\u0631 \u0643\u0647\u0631\u0628\u0627\u0626\u064a", "\u062a\u0633\u0631\u064a\u0628 \u0645\u064a\u0627\u0647"};

    public EmergencyRequestScreen(List<CategoryDto> categories, List<EmergencyServiceDto> services,
                                  Consumer<Form> send, Runnable back) {
        setLayout(null);
        setOpaque(false);

        RoundPanel head = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        Place.at(this, head, 300, 110, 840, 90);
        Place.text(head, "\u0637\u0644\u0628 \u0637\u0648\u0627\u0631\u0626", Theme.bold(26), Theme.INK, JLabel.RIGHT, 300, 18, 515, 40);
        Place.at(head, new Pill("\u0637\u0648\u0627\u0631\u0626", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true), 25, 24, 78, 28);
        JPanel bar = new JPanel();
        bar.setBackground(Theme.EMERGENCY);
        Place.at(head, bar, 25, 70, 790, 5);

        RoundPanel notice = new RoundPanel(Theme.EMERGENCY_BG, Theme.EMERGENCY, 12);
        Place.at(this, notice, 300, 218, 840, 85);
        Place.text(notice, "\u0623\u0642\u0631\u0628 \u0641\u0646\u064a \u0645\u062a\u0627\u062d \u062f\u0644\u0648\u0642\u062a\u064a",
                Theme.bold(18), Theme.EMERGENCY, JLabel.RIGHT, 25, 14, 790, 28);
        Place.text(notice, "\u062d\u062f\u062f \u0627\u0644\u0642\u0633\u0645 \u0648\u0627\u0644\u0645\u0643\u0627\u0646\u060c \u0648\u0637\u0644\u0628\u0643 \u0647\u064a\u0638\u0647\u0631 \u0644\u0644\u0641\u0646\u064a\u064a\u0646 \u0627\u0644\u0645\u062a\u0627\u062d\u064a\u0646",
                Theme.regular(14), Theme.INK, JLabel.RIGHT, 25, 46, 790, 24);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        Place.at(this, card, 300, 320, 840, 440);
        JComboBox<String> category = new JComboBox<>();
        for (CategoryDto c : categories) {
            category.addItem(c.nameAr() == null || c.nameAr().isBlank() ? c.nameEn() : c.nameAr());
        }
        JComboBox<String> hazard = new JComboBox<>(HAZARDS);
        category.setFont(Theme.regular(15));
        hazard.setFont(Theme.regular(15));
        JTextField description = field();
        JTextField street = field();
        JTextField building = field();

        label(card, "\u0627\u0644\u0642\u0633\u0645", 425, 20, 390);
        Place.at(card, category, 425, 48, 390, 40);
        label(card, "\u0646\u0648\u0639 \u0627\u0644\u062e\u0637\u0631", 25, 20, 390);
        Place.at(card, hazard, 25, 48, 390, 40);
        label(card, "\u0648\u0635\u0641 \u0627\u0644\u062d\u0627\u0644\u0629", 25, 120, 790);
        Place.at(card, description, 25, 148, 790, 44);
        label(card, "\u0627\u0644\u0634\u0627\u0631\u0639", 25, 225, 790);
        Place.at(card, street, 25, 253, 790, 44);
        label(card, "\u0631\u0642\u0645 \u0627\u0644\u0639\u0645\u0627\u0631\u0629", 25, 330, 790);
        Place.at(card, building, 25, 358, 790, 44);

        JButton submit = new FlatButton("\u0627\u0646\u0634\u0631 \u0637\u0644\u0628 \u0627\u0644\u0637\u0648\u0627\u0631\u0626",
                FlatButton.Variant.DANGER, Theme.R_CTRL, 16);
        Place.at(this, submit, 300, 780, 200, 50);
        JButton cancel = new FlatButton("\u0631\u062c\u0648\u0639", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        cancel.addActionListener(e -> back.run());
        Place.at(this, cancel, 1040, 780, 100, 50);

        submit.addActionListener(e -> {
            int index = category.getSelectedIndex();
            if (index < 0 || description.getText().isBlank() || street.getText().isBlank()
                    || building.getText().isBlank()) {
                sal7ly.ui.components.AppDialog.showMessageDialog(this, "\u0627\u0645\u0644\u0623 \u0643\u0644 \u0627\u0644\u062e\u0627\u0646\u0627\u062a");
                return;
            }
            submit.setEnabled(false);
            Timer again = new Timer(5000, x -> submit.setEnabled(true));
            again.setRepeats(false);
            again.start();
            send.accept(new Form(categories.get(index).id(), hazard.getSelectedIndex(),
                    description.getText().trim(), street.getText().trim(), building.getText().trim()));
        });
    }

    private static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(Theme.regular(15));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12))));
        f.setHorizontalAlignment(JTextField.RIGHT);
        return f;
    }

    private static void label(JComponent parent, String value, int x, int y, int w) {
        Place.text(parent, value, Theme.medium(14), Theme.INK, JLabel.RIGHT, x, y, w, 24);
    }
}