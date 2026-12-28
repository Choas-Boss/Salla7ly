package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StepCard;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * "12 · /onboarding/portfolio — الشهادات وسابقة الأعمال"
 * Technician certificates and past work, step 4 of the wizard.
 *
 * The first row is the design's own sample. Adding a row here lets the
 * technician pick a local certificate or work photo file for this session.
 */
public class PortfolioScreen extends JPanel {

    public interface Actions {
        void next(List<String> entries);

        void back();
    }

    private final Actions actions;
    private final List<String> entries = new ArrayList<String>();
    private final JPanel rows;
    private final FlatButton addButton;
    private final FlatButton nextButton;
    private final FlatButton backButton;
    private final JLabel hintLabel;

    public PortfolioScreen(Actions actions) {
        this.actions = actions;
        entries.add("شهادة تدريب صيانة صحية|سابقة أعمال: تعبير فوري حوض مطبخ كامل");
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("الشهادات وسابقة الأعمال", 4, 5);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("سابقة الأعمال", Theme.medium(12), Theme.INK, 1170, 101, 76, 18, JLabel.RIGHT));

        rows = new JPanel(null);
        rows.setOpaque(false);
        rows.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(112));
        add(rows);

        addButton = new FlatButton("أضف شهادة أو صورة شغل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        addButton.addActionListener(e -> chooseFile());
        add(addButton);

        nextButton = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        nextButton.addActionListener(e -> actions.next(new ArrayList<String>(entries)));
        add(nextButton);

        backButton = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        backButton.addActionListener(e -> actions.back());
        add(backButton);

        hintLabel = ScreenKit.label("أي حاجة بتضيفها هنا بتتسجل على الجهاز بس لحد ما التوثيق يخلص.",
                Theme.regular(12), Theme.MUTED, 300, 534, 840, 20, JLabel.RIGHT);
        add(hintLabel);

        paintRows();
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("اختار شهادة أو صورة شغل");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            entries.add(file.getName() + "|مختار محليًا · على الجهاز بس");
            paintRows();
        }
    }

    private void paintRows() {
        rows.removeAll();
        int h = 56 * entries.size() + 8;
        rows.setSize(Theme.px(840), Theme.px(h));
        Card card = new Card();
        card.setBounds(0, 0, Theme.px(840), Theme.px(h));
        rows.add(card);
        for (int i = 0; i < entries.size(); i++) {
            String[] parts = entries.get(i).split("\\|", 2);
            Pill chip = new Pill(i == 0 ? "مقبول" : "تحت المراجعة",
                    i == 0 ? new Color(0xECFDF3) : new Color(0xE8F2FE),
                    i == 0 ? new Color(0x1F8A5B) : Theme.NAVY, 9999f, 12f, false);
            chip.setBounds(Theme.px(20), Theme.px(i * 56 + 14), Theme.px(95), Theme.px(28));
            card.add(chip);
            card.add(ScreenKit.label(parts[0], Theme.medium(16), Theme.INK, 300, i * 56 + 10, 480, 24, JLabel.RIGHT));
            card.add(ScreenKit.label(parts[1], Theme.regular(12), Theme.MUTED, 300, i * 56 + 32, 480, 20, JLabel.RIGHT));
            if (i < entries.size() - 1) {
                card.add(new Divider(i * 56 + 56));
            }
        }
        int baseY = 258 + h + 20;
        addButton.setBounds(Theme.px(300), Theme.px(baseY), Theme.px(230), Theme.px(44));
        nextButton.setBounds(Theme.px(300), Theme.px(baseY + 64), Theme.px(128), Theme.px(48));
        backButton.setBounds(Theme.px(1060), Theme.px(baseY + 64), Theme.px(80), Theme.px(48));
        hintLabel.setBounds(Theme.px(280), Theme.px(baseY + 128), Theme.px(860), Theme.px(20));

        rows.revalidate();
        rows.repaint();
        revalidate();
        repaint();
    }

    public List<String> entries() {
        return new ArrayList<String>(entries);
    }

    private static class Divider extends JPanel {
        Divider(int y) {
            setOpaque(false);
            setBounds(Theme.px(20), Theme.px(y), Theme.px(800), 1);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            g.setColor(Theme.LINE);
            g.fillRect(0, 0, getWidth(), Math.max(1, Theme.px(1)));
        }
    }
}