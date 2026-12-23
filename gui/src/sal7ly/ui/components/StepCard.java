package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** The white "step x of 6" header card used by the onboarding screens. */
public class StepCard extends JPanel {

    private final int step;
    private final int total;

    public StepCard(String title, int step, int total) {
        this.step = step;
        this.total = total;
        setLayout(null);
        setOpaque(false);

        JLabel stepLabel = new JLabel("خطوة " + step + " من " + total);
        stepLabel.setFont(Theme.medium(12));
        stepLabel.setForeground(Theme.MUTED);
        stepLabel.setHorizontalAlignment(JLabel.LEFT);
        stepLabel.setBounds(Theme.px(25), Theme.px(30), Theme.px(120), Theme.px(20));
        add(stepLabel);

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.bold(26));
        heading.setForeground(Theme.INK);
        heading.setHorizontalAlignment(JLabel.RIGHT);
        heading.setBounds(Theme.px(300), Theme.px(25), Theme.px(515), Theme.px(36));
        add(heading);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ui.roundRect(g2, Theme.SURFACE, 0, 0, getWidth(), getHeight(), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), 0, 0, getWidth(), getHeight(), Theme.fx(12));
        // progress rail + fill, right to left
        float railY = Theme.fx(73);
        float railH = Math.max(3f, Theme.fx(6));
        float railX = Theme.fx(25);
        float railW = Theme.px(790);
        Ui.roundRect(g2, Theme.PAGE, railX, railY, railW, railH, railH / 2f);
        float fill = railW * step / (float) total;
        Ui.roundRect(g2, Theme.NAVY, railX + railW - fill, railY, fill, railH, railH / 2f);
        g2.dispose();
    }
}
