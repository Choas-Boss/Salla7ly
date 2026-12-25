package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.StepCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * "12 · /onboarding/profile — تسجيل الفني: الملف الشخصي"
 * Technician profile, step 1 of the onboarding wizard.
 *
 * The name and bio rows are editable fields and are the only values the screen
 * changes; nothing is saved to a server. The specialties, the rating and the
 * completed-jobs count are sample values: the technician assignment in the team
 * plan asks for a profile with specialties and ratings, but the Figma file only
 * has those numbers on the public profile frame (14 · /providers/:id), so they
 * are shown here, marked as sample, instead of being invented.
 */
public class ProfileScreen extends JPanel {

    public interface Actions {
        void next(String name, String bio);

        void back();
    }

    /** Sample strings, taken from the design's public provider profile frame. */
    static final String[] SAMPLE_SPECIALTIES = {"سباكة", "تأسيس وصيانة صحية", "سخانات غاز"};
    static final String SAMPLE_RATING = "موثّق · 4.9 من 5 (42 تقييم)";
    static final String SAMPLE_JOBS = "138 شغلانة مكتملة";

    /** What the screen opens with until the technician types something of their own. */
    public static final String DEFAULT_NAME = "م. أحمد عبد الرحمن";
    public static final String DEFAULT_BIO = "فني سباكة وتأسيس وصيانة صحية خبرة 11 سنة.";

    private final Actions actions;
    private final JTextField name;
    private final JTextField bio;
    private final JLabel error;

    public ProfileScreen(Actions actions) {
        this(actions, DEFAULT_NAME, DEFAULT_BIO);
    }

    /**
     * @param initialName what the app already holds for this technician, so coming
     *                    back to the step shows their own words instead of resetting
     */
    public ProfileScreen(Actions actions, String initialName, String initialBio) {
        this.actions = actions;
        this.name = field(initialName);
        this.bio = field(initialBio);
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("البيانات الأساسية للفني", 1, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(label("الملف الشخصي", Theme.medium(12), Theme.INK, 1177, 101, 74, 18, JLabel.RIGHT));

        /* ---- card 1: the two editable rows ---- */
        add(label("الاسم", Theme.medium(14), Theme.MUTED, 1080, 288, 35, 24, JLabel.RIGHT));
        name.setBounds(Theme.px(325), Theme.px(288), Theme.px(740), Theme.px(24));
        add(name);

        // the bar above follows the field, so the screen never shows two different names
        name.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { previewBar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { previewBar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { previewBar(); }
        });

        add(label("النبذة", Theme.medium(14), Theme.MUTED, 1080, 324, 35, 24, JLabel.RIGHT));
        bio.setBounds(Theme.px(325), Theme.px(324), Theme.px(740), Theme.px(24));
        add(bio);

        /* ---- card 2: sample specialties and rating ---- */
        add(label("التخصصات والتقييم", Theme.bold(20), Theme.INK, 920, 413, 195, 27, JLabel.RIGHT));

        Pill rating = new Pill(SAMPLE_RATING, new Color(0xECFDF3), new Color(0x1F8A5B), 9999f, 12f, false);
        int rw = Math.max(Theme.px(120), rating.getPreferredSize().width + Theme.px(24));
        rating.setBounds(Theme.px(540) - rw, Theme.px(412), rw, Theme.px(28));
        add(rating);

        // the trades come from the coverage step: what she picked there is what shows here
        int x = 1115;
        if (State.I.specialties.isEmpty()) {
            add(label("لسه مختارتش تخصص، ارجع لخطوة التغطية واختار.",
                    Theme.regular(13), Theme.MUTED, 1115, 456, 700, 30, JLabel.RIGHT));
        }
        for (String trade : State.I.specialties) {
            int w = (int) Math.ceil(sal7ly.ui.Ui.width(trade, Theme.medium(14), true)) + 36;
            x -= w;
            SpecialtyChip chip = new SpecialtyChip(trade);
            chip.setBounds(Theme.px(x), Theme.px(456), Theme.px(w), Theme.px(34));
            add(chip);
            x -= 12;
        }

        add(label(SAMPLE_JOBS, Theme.regular(14), Theme.MUTED, 325, 463, 260, 24, JLabel.LEFT));
        add(label("التخصصات اللي اختارتها في خطوة التغطية. التقييم والشغل المكتمل أرقام تجريبية.",
                Theme.regular(11), Theme.MUTED, 325, 522, 790, 20, JLabel.LEFT));

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(595), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> submit());
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(595), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(label("الاسم ده هو اللي بيظهر في الشريط الأعلى وفي كل الشاشات، ومحفوظ في الجلسة دي لحد ما الـAPI يتربط.",
                Theme.regular(12), Theme.MUTED, 300, 662, 840, 20, JLabel.RIGHT));

        // the line under the two rows: empty until the step is submitted with a bad name
        error = label("", Theme.regular(12), Theme.EMERGENCY, 275, 348, 790, 20, JLabel.RIGHT);
        error.setVisible(false);
        add(error);
    }

    /** Hands the typed name to the top bar without saving it yet. */
    private void previewBar() {
        java.awt.Container page = getParent();
        if (page == null) {
            return;
        }
        for (java.awt.Component c : page.getComponents()) {
            if (c instanceof sal7ly.ui.components.TopNav) {
                ((sal7ly.ui.components.TopNav) c).previewName(name.getText());
            }
        }
    }

    /** null when the step can be saved, otherwise the line to show under the fields. */
    public String validationError() {
        String n = name.getText().trim();
        if (n.isEmpty()) {
            return "اكتب اسمك قبل ما تكمّل.";
        }
        if (n.length() < 3) {
            return "الاسم لازم يكون 3 حروف على الأقل.";
        }
        return null;
    }

    /**
     * Runs the step: an invalid name stays on the screen with the reason under the
     * fields, a valid one hands the values to the app. True when it moved on.
     */
    public boolean submit() {
        String problem = validationError();
        if (problem != null) {
            error.setText(problem);
            error.setVisible(true);
            name.requestFocusInWindow();
            return false;
        }
        error.setVisible(false);
        actions.next(name.getText().trim(), bio.getText().trim());
        return true;
    }

    /** Fills the two rows; used by the screenshots and the checks. */
    public void setValues(String nameValue, String bioValue) {
        name.setText(nameValue);
        bio.setText(bioValue);
    }

    /** The line currently shown under the fields, empty when there is none. */
    public String errorText() {
        return error.isVisible() ? error.getText() : "";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        card(g2, 263, 110);
        card(g2, 390, 170);
        g2.dispose();
    }

    private static void card(Graphics2D g2, int y, int h) {
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(300), Theme.px(y), Theme.px(840), Theme.px(h), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(300), Theme.px(y),
                Theme.px(840), Theme.px(h), Theme.fx(12));
    }

    /* ---- small accessors used by the headless checks ---- */

    public String nameValue() { return name.getText(); }

    public String bioValue() { return bio.getText(); }

    public String ratingLine() { return SAMPLE_RATING; }

    public String[] specialties() { return State.I.specialties.toArray(new String[0]); }

    private static JTextField field(String value) {
        JTextField f = new JTextField(value);
        f.setFont(Theme.regular(16));
        f.setForeground(Theme.INK);
        f.setOpaque(false);
        f.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        f.setMargin(new Insets(0, 0, 0, 0));
        f.setHorizontalAlignment(JTextField.RIGHT);
        f.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return f;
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

    /** Outlined specialty chip, same shape language as the design's list rows. */
    private static class SpecialtyChip extends JLabel {
        SpecialtyChip(String text) {
            super(text, JLabel.CENTER);
            setFont(Theme.medium(14));
            setForeground(Theme.INK);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PAGE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.px(16), Theme.px(16));
            g2.setColor(Theme.LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.px(16), Theme.px(16));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
