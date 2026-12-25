package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StepCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * "12 · /onboarding/portfolio — الشهادات وسابقة الأعمال"
 * Technician certificates and past work, step 5 of the wizard.
 *
 * The first row is the design's own sample. Adding a row here is local: it
 * appends what the technician typed to this session and says so, because no
 * file leaves the machine.
 */
public class PortfolioScreen extends JPanel {

    public interface Actions {
        void next(List<String> entries);

        void back();
    }

    private final Actions actions;
    private final List<String> entries = new ArrayList<String>();
    private final JPanel rows;

    public PortfolioScreen(Actions actions) {
        this.actions = actions;
        entries.add("شهادة تدريب صيانة صحية|سابقة أعمال: تعبير فوري حوض مطبخ كامل");
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("الشهادات وسابقة الأعمال", 5, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("سابقة الأعمال", Theme.medium(12), Theme.INK, 1170, 101, 76, 18, JLabel.RIGHT));

        rows = new JPanel(null);
        rows.setOpaque(false);
        rows.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(112));
        add(rows);
        paintRows();

        FlatButton add = new FlatButton("أضف شهادة أو صورة شغل", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        add.setBounds(Theme.px(300), Theme.px(390), Theme.px(230), Theme.px(44));
        add.addActionListener(e -> {
            entries.add("شهادة مضافة من عندك|مش مرفوعة · على الجهاز بس");
            paintRows();
        });
        add(add);

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(470), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> actions.next(new ArrayList<String>(entries)));
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(470), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(ScreenKit.label("أي حاجة بتضيفها هنا بتتسجل على الجهاز بس لحد ما التوثيق يخلص.",
                Theme.regular(12), Theme.MUTED, 300, 534, 840, 20, JLabel.RIGHT));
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
            chip.setBounds(Theme.px(20), Theme.px(i * 56 + 14), Theme.px(75), Theme.px(28));
            card.add(chip);
            card.add(ScreenKit.label(parts[0], Theme.medium(16), Theme.INK, 300, i * 56 + 10, 480, 24, JLabel.RIGHT));
            card.add(ScreenKit.label(parts[1], Theme.regular(12), Theme.MUTED, 300, i * 56 + 32, 480, 20, JLabel.RIGHT));
            if (i < entries.size() - 1) {
                card.add(new Divider(i * 56 + 56));
            }
        }
        rows.revalidate();
        rows.repaint();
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
