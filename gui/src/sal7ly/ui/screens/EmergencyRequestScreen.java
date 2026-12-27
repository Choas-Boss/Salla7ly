package sal7ly.ui.screens;

import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.EmergencyServiceDto;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/** Client emergency form. Numbers are design pixels of the 1440x1024 frame. */
public class EmergencyRequestScreen extends JPanel {

    public record Form(long categoryId, int hazard, String description, String street, String building) {}

    /** Same order as the HazardTypes rows in the database (ids 1, 2, 3). */
    private static final String[] HAZARDS = {"\u062a\u0633\u0631\u064a\u0628 \u063a\u0627\u0632",
            "\u062e\u0637\u0631 \u0643\u0647\u0631\u0628\u0627\u0626\u064a", "\u062a\u0633\u0631\u064a\u0628 \u0645\u064a\u0627\u0647"};

    public EmergencyRequestScreen(List<CategoryDto> categories, List<EmergencyServiceDto> services,
                                  Consumer<Form> send) {
        setLayout(null);
        setOpaque(false);

        text(this, "\u0637\u0644\u0628 \u0637\u0648\u0627\u0631\u0626", Theme.bold(28), Theme.EMERGENCY, 300, 100, 840, 40);
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        place(this, card, 300, 155, 840, 540);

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
        place(card, category, 425, 48, 390, 40);
        label(card, "\u0646\u0648\u0639 \u0627\u0644\u062e\u0637\u0631", 25, 20, 390);
        place(card, hazard, 25, 48, 390, 40);
        label(card, "\u0648\u0635\u0641 \u0627\u0644\u062d\u0627\u0644\u0629", 25, 110, 790);
        place(card, description, 25, 138, 790, 40);
        label(card, "\u0627\u0644\u0634\u0627\u0631\u0639", 25, 200, 790);
        place(card, street, 25, 228, 790, 40);
        label(card, "\u0631\u0642\u0645 \u0627\u0644\u0639\u0645\u0627\u0631\u0629", 25, 290, 790);
        place(card, building, 25, 318, 790, 40);

        JButton submit = new FlatButton("\u0627\u0628\u0639\u062a \u0637\u0644\u0628 \u0627\u0644\u0637\u0648\u0627\u0631\u0626",
                FlatButton.Variant.DANGER, Theme.R_CTRL, 16);
        place(card, submit, 25, 465, 790, 50);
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
        text(parent, value, Theme.medium(14), Theme.INK, x, y, w, 24);
    }

    private static void text(JComponent parent, String value, Font font, Color color,
                             int x, int y, int w, int h) {
        JLabel l = new JLabel(value, JLabel.RIGHT);
        l.setFont(font);
        l.setForeground(color);
        place(parent, l, x, y, w, h);
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }
}