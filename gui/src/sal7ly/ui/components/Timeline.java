package sal7ly.ui.components;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;

import javax.swing.JPanel;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A short vertical timeline: one dot and one label per step, read right to left.
 * Steps before the current one are green, the current one is in ink, the rest
 * stay grey.
 */
public class Timeline extends JPanel {

    private final String[] steps;
    private final int done;
    private final int stepHeight;

    public Timeline(String[] steps, int done) {
        this(steps, done, 54);
    }

    public Timeline(String[] steps, int done, int stepHeightDesign) {
        this.steps = steps;
        this.done = done;
        this.stepHeight = stepHeightDesign;
        setOpaque(false);
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int right = getWidth() - Theme.px(34);
        int dot = Theme.px(14);
        int stepH = Theme.px(stepHeight);
        for (int i = 0; i < steps.length; i++) {
            int cy = Theme.px(8) + i * stepH;
            boolean passed = i < done;
            g2.setColor(passed ? Theme.SUCCESS : Theme.LINE);
            g2.fillOval(right - dot, cy, dot, dot);
            if (i < steps.length - 1) {
                g2.setColor(i < done - 1 ? Theme.SUCCESS : Theme.LINE);
                g2.fillRect(right - dot / 2 - 1, cy + dot, 2, stepH - dot);
            }
            Font f = i == done ? Theme.medium(14) : Theme.regular(14);
            Ui.text(g2, steps[i], f, i == done ? Theme.INK : Theme.MUTED,
                    right - dot - Theme.px(16), cy + Theme.px(12), Ui.RIGHT, true);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
