
package sal7ly.ui.screens;

import sal7ly.model.Models.TechnicianProfile;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import sal7ly.ui.components.AppDialog;

/**
 * Technician profile editor backed by GET/PUT /api/technician/profile
 * and PUT /coverage.
 */
public class ProfileScreen extends JPanel {

    public interface Actions {

        /** Kept for compatibility with the original screen self-test. */
        void next(String name, String bio);

        void back();

        default void save(String bio, Integer yearsExperience,
                          boolean acceptsEmergencies,
                          List<Long> categoryIds,
                          List<Long> cityIds)
        {

        }

        default void showReviews() { }

        default void logout() { }
    }

    private final JTextField name = field("");
    private final JTextField bio = field("");
    private final JTextField yearsExperience = field("");
    private final JTextField categoryIds = field("");
    private final JTextField cityIds = field("");

    private final JCheckBox acceptsEmergencies =
            new JCheckBox("استقبال طلبات الطوارئ");

    private final JLabel verification =
            new JLabel("حالة التحقق: —", JLabel.RIGHT);

    /** Compatibility constructor for the UI self-test. */
    public ProfileScreen(Actions actions) {
        this(null, actions);
    }

    public ProfileScreen(TechnicianProfile profile, Actions actions) {

        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("البيانات الأساسية للفني", 1, 5);
        step.setBounds(
                Theme.px(300),
                Theme.px(135),
                Theme.px(840),
                Theme.px(104)
        );
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED,
                1275, 101, 54, 18, JLabel.RIGHT));

        add(label("‹", Theme.regular(14), new Color(0xB6BECC),
                1256, 101, 12, 18, JLabel.CENTER));

        add(label("الملف الشخصي", Theme.medium(12), Theme.INK,
                1177, 101, 74, 18, JLabel.RIGHT));

        name.setText(profile == null ? "" : safe(profile.fullName()));
        name.setEditable(false);

        bio.setText(profile == null ? "" : safe(profile.bio()));

        yearsExperience.setText(
                profile == null || profile.yearsExperience() == null
                        ? ""
                        : profile.yearsExperience().toString()
        );

        acceptsEmergencies.setSelected(
                profile != null && profile.acceptsEmergencies()
        );

        categoryIds.setText(
                profile == null ? "" : join(profile.categoryIds())
        );

        cityIds.setText(
                profile == null ? "" : join(profile.cityIds())
        );

        add(label("الاسم", Theme.medium(14), Theme.MUTED,
                1015, 278, 100, 24, JLabel.RIGHT));

        addField(name, 325, 278, 675, 34);

        add(label("النبذة", Theme.medium(14), Theme.MUTED,
                1015, 324, 100, 24, JLabel.RIGHT));

        addField(bio, 325, 324, 675, 34);

        add(label("سنوات الخبرة", Theme.medium(14), Theme.MUTED,
                985, 370, 130, 24, JLabel.RIGHT));

        addField(yearsExperience, 725, 370, 245, 34);

        add(label(
                "معرّفات التخصصات (Category IDs مفصولة بفاصلة)",
                Theme.medium(12),
                Theme.MUTED,
                700, 420, 415, 22, JLabel.RIGHT
        ));

        addField(categoryIds, 325, 446, 790, 34);

        add(label(
                "معرّفات المدن (City IDs مفصولة بفاصلة)",
                Theme.medium(12),
                Theme.MUTED,
                700, 490, 415, 22, JLabel.RIGHT
        ));

        addField(cityIds, 325, 516, 790, 34);

        acceptsEmergencies.setFont(Theme.regular(13));
        acceptsEmergencies.setOpaque(false);
        acceptsEmergencies.setForeground(Theme.INK);

        acceptsEmergencies.setComponentOrientation(
                java.awt.ComponentOrientation.RIGHT_TO_LEFT
        );

        acceptsEmergencies.setBounds(
                Theme.px(325),
                Theme.px(565),
                Theme.px(320),
                Theme.px(28)
        );

        add(acceptsEmergencies);

        String verificationStatus =
                profile == null ? "—" : safe(profile.verificationStatus());

        verification.setText("حالة التحقق: " + verificationStatus);
        verification.setFont(Theme.medium(13));
        verification.setForeground(Theme.NAVY);

        verification.setBounds(
                Theme.px(760),
                Theme.px(565),
                Theme.px(355),
                Theme.px(28)
        );

        add(verification);

        // Save button
        FlatButton save = new FlatButton(
                "حفظ التعديلات",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        save.setBounds(
                Theme.px(325),
                Theme.px(635),
                Theme.px(150),
                Theme.px(48)
        );

        save.addActionListener(e -> save(actions));
        add(save);

        // Reviews button
        FlatButton reviews = new FlatButton(
                "عرض تقييماتي",
                FlatButton.Variant.GHOST,
                Theme.R_CTRL,
                13
        );

        reviews.setBounds(
                Theme.px(490),
                Theme.px(635),
                Theme.px(150),
                Theme.px(48)
        );

        reviews.addActionListener(e -> actions.showReviews());
        add(reviews);

        // Logout button
        FlatButton logout = new FlatButton(
                "تسجيل الخروج",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                13
        );

        logout.setBounds(
                Theme.px(655),
                Theme.px(635),
                Theme.px(150),
                Theme.px(48)
        );

        logout.addActionListener(e -> confirmLogout(actions));
        add(logout);

        // Back button
        FlatButton back = new FlatButton(
                "رجوع",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        back.setBounds(
                Theme.px(1060),
                Theme.px(635),
                Theme.px(80),
                Theme.px(48)
        );

        back.addActionListener(e -> actions.back());
        add(back);

    }

    private void confirmLogout(Actions actions) {

        int choice = AppDialog.showConfirmDialog(
                this,
                "هل أنت متأكد أنك تريد تسجيل الخروج؟",
                "تسجيل الخروج",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            actions.logout();
        }
    }

    private void save(Actions actions) {

        Integer years = null;
        String yearsText = yearsExperience.getText().trim();

        if (!yearsText.isEmpty()) {
            try {
                years = Integer.parseInt(normalizeDigits(yearsText));

                if (years < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        this,
                        "اكتب عدد سنوات خبرة صحيحًا."
                );
                return;
            }
        }

        try {
            List<Long> categories = parseIds(categoryIds.getText());
            List<Long> cities = parseIds(cityIds.getText());

            actions.save(
                    bio.getText().trim(),
                    years,
                    acceptsEmergencies.isSelected(),
                    categories,
                    cities
            );

        } catch (NumberFormatException ex) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "اكتب معرّفات التخصصات والمدن كأرقام مفصولة بفواصل.",
                    "بيانات التغطية غير صحيحة",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void addField(
            JTextField field,
            int x,
            int y,
            int width,
            int height
    ) {
        field.setBounds(
                Theme.px(x),
                Theme.px(y),
                Theme.px(width),
                Theme.px(height)
        );

        add(field);
    }

    private static List<Long> parseIds(String text) {

        List<Long> result = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return result;
        }

        for (String token : text.split("[,،\\s]+")) {
            if (!token.isBlank()) {
                result.add(Long.parseLong(normalizeDigits(token)));
            }
        }

        return result;
    }

    private static String join(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return "";
        }

        return String.join(
                ",",
                ids.stream().map(String::valueOf).toList()
        );
    }

    private static String normalizeDigits(String value) {

        StringBuilder out = new StringBuilder();

        for (char c : value.toCharArray()) {

            if (c >= '\u0660' && c <= '\u0669') {
                out.append((char) ('0' + c - '\u0660'));

            } else if (c >= '\u06F0' && c <= '\u06F9') {
                out.append((char) ('0' + c - '\u06F0'));

            } else {
                out.append(c);
            }
        }

        return out.toString();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        card(g2, 263, 470);

        g2.dispose();
    }

    private static void card(Graphics2D g2, int y, int h) {

        Ui.roundRect(
                g2,
                Theme.SURFACE,
                Theme.px(300),
                Theme.px(y),
                Theme.px(840),
                Theme.px(h),
                Theme.fx(12)
        );

        Ui.roundBorder(
                g2,
                Theme.LINE,
                Math.max(1f, Theme.fx(1)),
                Theme.px(300),
                Theme.px(y),
                Theme.px(840),
                Theme.px(h),
                Theme.fx(12)
        );
    }

    public String nameValue() {
        return name.getText();
    }

    public String bioValue() {
        return bio.getText();
    }

    public String ratingLine() {
        return verification.getText();
    }

    public String[] specialties() {
        return categoryIds.getText().isBlank()
                ? new String[0]
                : categoryIds.getText().split(",");
    }

    private static JTextField field(String value) {

        JTextField field = new JTextField(value);

        field.setFont(Theme.regular(15));
        field.setForeground(Theme.INK);
        field.setOpaque(false);

        field.setBorder(
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(Theme.LINE),
                        javax.swing.BorderFactory.createEmptyBorder(
                                0,
                                Theme.px(10),
                                0,
                                Theme.px(10)
                        )
                )
        );

        field.setMargin(new Insets(0, 0, 0, 0));
        field.setHorizontalAlignment(JTextField.RIGHT);

        field.setComponentOrientation(
                java.awt.ComponentOrientation.RIGHT_TO_LEFT
        );

        return field;
    }

    private JLabel label(
            String text,
            Font font,
            Color color,
            int x,
            int y,
            int width,
            int height,
            int align
    ) {

        JLabel label = new JLabel(text);

        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(align);

        int pad = 20;

        int labelX = align == JLabel.RIGHT
                ? x - pad
                : (align == JLabel.CENTER ? x - pad / 2 : x);

        label.setBounds(
                Theme.px(labelX),
                Theme.px(y),
                Theme.px(width + pad),
                Theme.px(height)
        );

        return label;
    }
}
