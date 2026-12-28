package sal7ly.ui.screens;

import sal7ly.State;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * "12 · /onboarding/coverage — التخصصات ونطاق التغطية"
 * Technician coverage, step 2 of the wizard.
 *
 * Two decisions live here: which trades the technician takes work in, and how
 * far they travel. The chips really toggle and the radius is a real slider: the
 * technician drags it and the km value follows the thumb. Both answers go into
 * the shared {@link State} when the step is saved, and the screen opens on them
 * the next time it is shown.
 */
public class CoverageScreen extends JPanel {

    public interface Actions {
        void next(java.util.List<String> specialties, boolean emergency, int km);

        void back();
    }

    private static final String[] TRADES = {"سباكة", "تأسيس وصيانة صحية", "سخانات غاز", "تكييفات"};

    private final Actions actions;
    private final ToggleChip[] chips = new ToggleChip[TRADES.length];
    private final ToggleChip emergency;
    private final Radius radius;
    private final JLabel kmValue;
    private final JLabel kmLine;

    public CoverageScreen(Actions actions) {
        this.actions = actions;
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("التخصصات ونطاق التغطية", 2, 5);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(ScreenKit.label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(ScreenKit.label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(ScreenKit.label("التغطية", Theme.medium(12), Theme.INK, 1186, 101, 58, 18, JLabel.RIGHT));

        /* ---- card 1: the trades, opened on the ones already chosen ---- */
        Card trades = new Card();
        trades.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(112));
        add(trades);
        trades.add(ScreenKit.label("التخصصات", Theme.bold(16), Theme.INK, 500, 22, 315, 24, JLabel.RIGHT));

        // right to left, so the first trade she picked is the first chip on the right
        int x = 820;
        for (int i = 0; i < TRADES.length; i++) {
            ToggleChip chip = new ToggleChip(TRADES[i], State.I.specialties.contains(TRADES[i]));
            int w = (int) Math.ceil(Ui.width(TRADES[i], Theme.medium(14), true)) + 44;
            x -= w;
            chip.setBounds(Theme.px(x), Theme.px(60), Theme.px(w), Theme.px(34));
            x -= 10;
            chips[i] = chip;
            trades.add(chip);
        }

        /* ---- card 2: the radius slider and the emergency switch ---- */
        Card coverage = new Card();
        coverage.setBounds(Theme.px(300), Theme.px(386), Theme.px(840), Theme.px(160));
        add(coverage);
        coverage.add(ScreenKit.label("نطاق التغطية", Theme.bold(16), Theme.INK, 500, 20, 315, 24, JLabel.RIGHT));

        kmValue = ScreenKit.label(State.I.coverageKm + " كم", Theme.bold(20), Theme.NAVY, 600, 18, 120, 26, JLabel.LEFT);
        coverage.add(kmValue);

        kmLine = ScreenKit.label(State.I.coverageLine(), Theme.regular(12), Theme.MUTED, 300, 88, 520, 20, JLabel.RIGHT);
        coverage.add(kmLine);

        radius = new Radius(State.I.coverageKm);
        radius.onChange = () -> {
            kmValue.setText(radius.km() + " كم");
            kmLine.setText(State.I.city + " وما حواليها · " + radius.km() + " كم");
        };
        radius.setBounds(Theme.px(20), Theme.px(52), Theme.px(800), Theme.px(30));
        coverage.add(radius);

        emergency = new ToggleChip("استقبال طلبات طوارئ", State.I.emergencyOptIn);
        emergency.setBounds(Theme.px(20), Theme.px(112), Theme.px(206), Theme.px(34));
        coverage.add(emergency);

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(578), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> actions.next(picked(), emergency.on, radius.km()));
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(578), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(ScreenKit.label("الطلبات الطارئة بتظهر في تاب الطوارئ، والعميل بيتوقع رد في أقل من ساعة.",
                Theme.regular(12), Theme.MUTED, 300, 640, 840, 20, JLabel.RIGHT));
    }

    /** The trades the technician kept switched on, in the design's order. */
    public java.util.List<String> picked() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (int i = 0; i < chips.length; i++) {
            if (chips[i].on) {
                out.add(TRADES[i]);
            }
        }
        return out;
    }

    public boolean emergencyOn() {
        return emergency.on;
    }

    public int km() {
        return radius.km();
    }

    /** Moves the slider from code; used by the checks. */
    public void setKm(int km) {
        radius.setKm(km);
    }

    public void toggleTrade(int index) {
        chips[index].on = !chips[index].on;
    }

    /**
     * The coverage radius: a real track with a thumb the technician drags. The
     * fill follows the thumb and every move reports the new km to the screen.
     */
    static class Radius extends JPanel {
        static final int MIN = 2;
        static final int MAX = 16;

        private int km;
        Runnable onChange;

        Radius(int km) {
            this.km = clamp(km);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter drag = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    setKm(kmAt(e.getX()));
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    setKm(kmAt(e.getX()));
                }
            };
            addMouseListener(drag);
            addMouseMotionListener(drag);
        }

        int km() {
            return km;
        }

        void setKm(int value) {
            int next = clamp(value);
            if (next == km) {
                return;
            }
            km = next;
            repaint();
            if (onChange != null) {
                onChange.run();
            }
        }

        private static int clamp(int v) {
            return Math.max(MIN, Math.min(MAX, v));
        }

        private int kmAt(int x) {
            double t = x / (double) Math.max(1, getWidth());
            return clamp((int) Math.round(MIN + t * (MAX - MIN)));
        }

        private float ratio() {
            return (km - MIN) / (float) (MAX - MIN);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float w = getWidth();
            int trackY = Theme.px(11);
            int trackH = Theme.px(8);
            Ui.roundRect(g2, Theme.PAGE, 0, trackY, w, trackH, Theme.px(4));
            float filled = w * ratio();
            Ui.roundRect(g2, Theme.NAVY, 0, trackY, Math.max(Theme.px(8), filled), trackH, Theme.px(4));
            g2.setColor(Theme.NAVY);
            int d = Theme.px(20);
            g2.fillOval(Math.round(filled) - d / 2, Theme.px(5), d, d);
            g2.setColor(Color.WHITE);
            g2.fillOval(Math.round(filled) - d / 2 + Theme.px(4), Theme.px(9), d - Theme.px(8), d - Theme.px(8));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A chip that stays on or off: the trades and the emergency switch both use it. */
    static class ToggleChip extends JPanel {
        final String text;
        boolean on;

        ToggleChip(String text, boolean on) {
            this.text = text;
            this.on = on;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    ToggleChip.this.on = !ToggleChip.this.on;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(on ? Theme.NAVY : Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.px(17), Theme.px(17));
            if (!on) {
                g2.setColor(Theme.LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.px(17), Theme.px(17));
            }
            g2.dispose();
            JLabel l = new JLabel(text, JLabel.CENTER);
            l.setFont(Theme.medium(14));
            l.setForeground(on ? Color.WHITE : Theme.MUTED);
            l.setBounds(0, 0, getWidth(), getHeight());
            l.paint(g2 = (Graphics2D) g);
            g2.dispose();
        }
    }
}
