package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;

/**
 * "12 · /onboarding/documents — رفع المستندات"
 * Technician documents, step 4 of the wizard.
 *
 * Two separate things live on each row, and the screen keeps them apart:
 * the status chip is the design's sample review status (accepted / under review /
 * rejected) and never changes; picking a file only marks that row as chosen on
 * this machine. Nothing is uploaded and no API is called.
 */
public class DocumentsScreen extends JPanel {

    public interface Actions {
        void next();

        void back();
    }

    private static final String[] DOCS = {"البطاقة الشخصية", "إثبات المهنة", "رخصة مزاولة"};

    /** The design's own sample statuses, in the order the frame shows them. */
    private static final String[] SAMPLE_STATUS = {"مقبول", "تحت المراجعة", "مرفوض"};

    static final String LOCAL_LABEL = "مختار محليًا · مش مرفوع";

    private final StatusChip[] chips = new StatusChip[3];
    private final StatusChip[] local = new StatusChip[3];
    private final JLabel[] files = new JLabel[3];
    private final Actions actions;
    private final JLabel error;

    public DocumentsScreen(Actions actions) {
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("رفع المستندات", 4, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(label("المستندات", Theme.medium(12), Theme.INK, 1180, 101, 60, 18, JLabel.RIGHT));

        int[] rowY = {288, 328, 368};
        Color[] chipBg = {new Color(0xECFDF3), new Color(0xE8F2FE), Theme.EMERGENCY};
        Color[] chipFg = {new Color(0x1F8A5B), Theme.NAVY, Color.WHITE};
        int[] chipW = {75, 111, 81};

        for (int i = 0; i < DOCS.length; i++) {
            final int idx = i;

            // sample review status from the design - not touched by picking a file
            StatusChip chip = new StatusChip(SAMPLE_STATUS[i], chipBg[i], chipFg[i], null);
            chip.setBounds(Theme.px(325), Theme.px(rowY[i]), Theme.px(chipW[i]), Theme.px(28));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.setToolTipText("اضغط لاختيار ملف من جهازك (الحالة دي بيانات تجريبية)");
            chip.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    choose(idx);
                }
            });
            chips[i] = chip;
            add(chip);

            // "chosen on this machine" marker, appears only after a selection
            StatusChip localChip = new StatusChip(LOCAL_LABEL, Theme.CHIP, Theme.NAVY, Theme.LINE);
            localChip.setBounds(Theme.px(434), Theme.px(rowY[i]), Theme.px(205), Theme.px(28));
            localChip.setVisible(false);
            local[i] = localChip;
            add(localChip);

            add(label(DOCS[i], Theme.regular(16), Theme.INK, 1010, rowY[i], 105, 28, JLabel.RIGHT));

            JLabel file = label("", Theme.regular(12), Theme.MUTED, 630, rowY[i] + 4, 355, 20, JLabel.RIGHT);
            files[i] = file;
            add(file);
        }

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(470), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> submit());
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(470), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(label("الحالة اللي جنب كل مستند دي بيانات من التصميم. الملف اللي بتختاره بيتسجل على الجهاز بس،"
                        + " مش بيترفع ومش بيغيّر الحالة.",
                Theme.regular(12), Theme.MUTED, 300, 540, 840, 20, JLabel.RIGHT));

        // above the two buttons: empty until the step is submitted with nothing picked
        error = label("", Theme.regular(12), Theme.EMERGENCY, 300, 436, 840, 20, JLabel.RIGHT);
        error.setVisible(false);
        add(error);
    }

    /** null when the step can be saved, otherwise the line to show above the buttons. */
    public String validationError() {
        for (int i = 0; i < local.length; i++) {
            if (local[i].isVisible()) {
                return null;
            }
        }
        return "لازم تختار ملف واحد على الأقل قبل ما تكمّل.";
    }

    /**
     * Runs the step: with no document picked it stays here and says why, with at
     * least one picked it hands over to the app. True when it moved on.
     */
    public boolean submit() {
        String problem = validationError();
        if (problem != null) {
            error.setText(problem);
            error.setVisible(true);
            return false;
        }
        error.setVisible(false);
        actions.next();
        return true;
    }

    /** The line currently shown above the buttons, empty when there is none. */
    public String errorText() {
        return error.isVisible() ? error.getText() : "";
    }

    private void choose(int idx) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("اختار ملف " + DOCS[idx]);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectLocally(idx, chooser.getSelectedFile());
        }
    }

    /**
     * Records a file as chosen on this machine. Public so the headless renderer
     * and the checks can show the state without opening a file dialog.
     */
    public void selectLocally(int idx, File f) {
        State.I.docFiles[idx] = f.getName();
        files[idx].setText(f.getName());
        local[idx].setVisible(true);
        local[idx].repaint();
        error.setVisible(false);
    }

    /* ---- accessors used by the headless checks ---- */

    public String statusText(int idx) { return chips[idx].getText(); }

    public String localText(int idx) { return local[idx].getText(); }

    public boolean localShown(int idx) { return local[idx].isVisible(); }

    public String fileNameText(int idx) { return files[idx].getText(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(300), Theme.px(263), Theme.px(840), Theme.px(156), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(300), Theme.px(263),
                Theme.px(840), Theme.px(156), Theme.fx(12));
        g2.dispose();
    }

    private JLabel label(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        // slack so a hair of metric drift at a scaled window never clips the text;
        // the alignment anchor keeps the words where the design puts them
        int pad = 20;
        int lx = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        l.setBounds(Theme.px(lx), Theme.px(y), Theme.px(w + pad), Theme.px(h));
        return l;
    }

    /** Small rounded pill: a status chip, or the local-selection marker with a border. */
    private static class StatusChip extends JLabel {
        private final Color border;

        StatusChip(String text, Color bg, Color fg, Color border) {
            super(text, JLabel.CENTER);
            setFont(Theme.medium(12));
            setOpaque(false);
            setForeground(fg);
            setBackground(bg);
            this.border = border;
        }

        @Override
        public void setBackground(Color c) {
            super.setBackground(c);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
