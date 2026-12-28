package sal7ly.ui.screens;

import sal7ly.api.ApiClient;
import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.TechnicianProfile;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.AppDialog;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Technician profile editor. Categories are loaded from the API and selected by
 * their display names. City selection is handled in CoverageScreen above the map.
 */
public class ProfileScreen extends JPanel {

    public interface Actions {
        /** Kept for compatibility with the original screen self-test. */
        void next(String name, String bio);

        void back();

        default void save(String bio, Integer yearsExperience,
                          boolean acceptsEmergencies,
                          List<Long> categoryIds,
                          List<Long> cityIds) {
        }

        default void showReviews() {
        }

        default void logout() {
        }
    }

    private record CatalogData(List<CategoryDto> categories) {
    }

    private record SelectionOption(long id, String label) {
    }

    private final Actions actions;
    private final JTextField name = field("");
    private final JTextField bio = field("");
    private final JTextField yearsExperience = field("");
    private final JCheckBox acceptsEmergencies = new JCheckBox("استقبال طلبات الطوارئ");
    private final JLabel verification = new JLabel("حالة التحقق: —", JLabel.RIGHT);
    private final JLabel catalogStatus = new JLabel("جاري تحميل التخصصات...", JLabel.RIGHT);

    private final DefaultListModel<CategoryDto> categoryModel = new DefaultListModel<>();
    private final Set<Long> selectedCategoryIds = new LinkedHashSet<>();
    private final JButton categoryPicker = new JButton("اختيار التخصصات  ▾");

    private final TechnicianProfile profile;
    private final ApiClient api;

    public ProfileScreen(Actions actions) {
        this(null, actions);
    }

    public ProfileScreen(TechnicianProfile profile, Actions actions) {
        this.profile = profile;
        this.actions = actions;
        this.api = new ApiClient(System.getProperty("sal7ly.api.baseUrl", "http://localhost:5159"));

        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("البيانات الأساسية للفني", 1, 5);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(label("الملف الشخصي", Theme.medium(12), Theme.INK, 1177, 101, 74, 18, JLabel.RIGHT));

        name.setText(profile == null ? "" : safe(profile.fullName()));
        name.setEditable(false);
        bio.setText(profile == null ? "" : safe(profile.bio()));
        yearsExperience.setText(profile == null || profile.yearsExperience() == null
                ? "" : profile.yearsExperience().toString());
        acceptsEmergencies.setSelected(profile != null && profile.acceptsEmergencies());

        add(label("الاسم", Theme.medium(14), Theme.MUTED, 1015, 265, 100, 24, JLabel.RIGHT));
        addField(name, 325, 290, 790, 34);
        add(label("النبذة", Theme.medium(14), Theme.MUTED, 1015, 330, 100, 24, JLabel.RIGHT));
        addField(bio, 325, 355, 790, 34);
        add(label("سنوات الخبرة", Theme.medium(14), Theme.MUTED, 985, 395, 130, 24, JLabel.RIGHT));
        addField(yearsExperience, 825, 420, 290, 34);

        add(label("التخصصات", Theme.medium(14), Theme.INK, 1015, 465, 100, 24, JLabel.RIGHT));
        add(label("اضغط لاختيار تخصص واحد أو أكثر", Theme.regular(11), Theme.MUTED,
                325, 465, 430, 24, JLabel.LEFT));
        configurePickerButton(categoryPicker);
        categoryPicker.setBounds(Theme.px(325), Theme.px(490), Theme.px(790), Theme.px(42));
        categoryPicker.addActionListener(e -> showCategoryPopup());
        add(categoryPicker);

        catalogStatus.setFont(Theme.regular(11));
        catalogStatus.setForeground(Theme.MUTED);
        catalogStatus.setBounds(Theme.px(325), Theme.px(555), Theme.px(790), Theme.px(22));
        add(catalogStatus);

        acceptsEmergencies.setFont(Theme.regular(13));
        acceptsEmergencies.setOpaque(false);
        acceptsEmergencies.setForeground(Theme.INK);
        acceptsEmergencies.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        acceptsEmergencies.setBounds(Theme.px(815), Theme.px(610), Theme.px(300), Theme.px(28));
        add(acceptsEmergencies);

        String verificationStatus = profile == null ? "—" : safe(profile.verificationStatus());
        verification.setText("حالة التحقق: " + verificationStatus);
        verification.setFont(Theme.medium(13));
        verification.setForeground(Theme.NAVY);
        verification.setBounds(Theme.px(325), Theme.px(610), Theme.px(355), Theme.px(28));
        add(verification);

        FlatButton save = new FlatButton("حفظ التعديلات", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        save.setBounds(Theme.px(325), Theme.px(690), Theme.px(150), Theme.px(48));
        save.addActionListener(e -> save());
        add(save);

        FlatButton reviews = new FlatButton("عرض تقييماتي", FlatButton.Variant.GHOST, Theme.R_CTRL, 13);
        reviews.setBounds(Theme.px(490), Theme.px(690), Theme.px(150), Theme.px(48));
        reviews.addActionListener(e -> actions.showReviews());
        add(reviews);

        FlatButton logout = new FlatButton("تسجيل الخروج", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 13);
        logout.setBounds(Theme.px(655), Theme.px(690), Theme.px(150), Theme.px(48));
        logout.addActionListener(e -> confirmLogout());
        add(logout);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(690), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        loadCatalog();
    }

    private void loadCatalog() {
        new SwingWorker<CatalogData, Void>() {
            @Override
            protected CatalogData doInBackground() {
                List<CategoryDto> categories = api.getCategories();
                return new CatalogData(categories == null ? List.of() : categories);
            }

            @Override
            protected void done() {
                try {
                    CatalogData data = get();
                    data.categories().forEach(categoryModel::addElement);
                    selectExistingValues();
                    updatePickerLabels();
                    catalogStatus.setText("يمكنك فتح القائمة واختيار تخصص واحد أو أكثر.");
                    if (categoryModel.isEmpty()) {
                        catalogStatus.setText("لا توجد تخصصات متاحة؛ تأكد من بيانات الكتالوج.");
                    }
                } catch (Exception ex) {
                    catalogStatus.setText("تعذر تحميل القوائم من قاعدة البيانات.");
                    AppDialog.showMessageDialog(ProfileScreen.this,
                            "تعذر تحميل التخصصات: " + rootMessage(ex),
                            "خطأ في تحميل البيانات", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void selectExistingValues() {
        selectedCategoryIds.clear();
        if (profile == null) return;
        if (profile.categoryIds() != null) selectedCategoryIds.addAll(profile.categoryIds());
    }

    private static void configurePickerButton(JButton button) {
        button.setFont(Theme.regular(13));
        button.setForeground(Theme.INK);
        button.setBackground(Theme.SURFACE);
        button.setHorizontalAlignment(JButton.RIGHT);
        button.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12))));
    }

    private void showCategoryPopup() {
        List<SelectionOption> options = new ArrayList<>();
        for (int i = 0; i < categoryModel.size(); i++) {
            CategoryDto category = categoryModel.get(i);
            options.add(new SelectionOption(category.id(), categoryName(category)));
        }
        JPopupMenu popup = createMultiSelectPopup(
                "اختَر التخصصات",
                options,
                selectedCategoryIds,
                this::updatePickerLabels);
        popup.show(categoryPicker, 0, categoryPicker.getHeight());
    }


    private JPopupMenu createMultiSelectPopup(
            String title,
            List<SelectionOption> options,
            Set<Long> selectedIds,
            Runnable onSelectionChanged) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.LINE));

        JPanel content = new JPanel(new BorderLayout(0, Theme.px(8)));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(
                Theme.px(10), Theme.px(12), Theme.px(10), Theme.px(12)));

        JLabel heading = new JLabel(title, JLabel.RIGHT);
        heading.setFont(Theme.bold(13));
        heading.setForeground(Theme.INK);
        content.add(heading, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setLayout(new javax.swing.BoxLayout(rows, javax.swing.BoxLayout.Y_AXIS));
        rows.setBackground(Theme.SURFACE);

        if (options.isEmpty()) {
            JLabel empty = new JLabel("لا توجد بيانات متاحة", JLabel.CENTER);
            empty.setFont(Theme.regular(12));
            empty.setForeground(Theme.MUTED);
            rows.add(empty);
        } else {
            for (SelectionOption option : options) {
                JCheckBox item = new JCheckBox(option.label(), selectedIds.contains(option.id()));
                item.setFont(Theme.regular(13));
                item.setForeground(Theme.INK);
                item.setBackground(Theme.SURFACE);
                item.setOpaque(true);
                item.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
                item.setHorizontalAlignment(JCheckBox.RIGHT);
                item.setAlignmentX(Component.RIGHT_ALIGNMENT);
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.px(34)));
                item.setPreferredSize(new Dimension(Theme.px(740), Theme.px(34)));
                item.setBorder(BorderFactory.createEmptyBorder(0, Theme.px(8), 0, Theme.px(8)));
                item.addActionListener(e -> {
                    if (item.isSelected()) selectedIds.add(option.id());
                    else selectedIds.remove(option.id());
                    onSelectionChanged.run();
                });
                rows.add(item);
            }
        }

        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.SURFACE);
        int popupHeight = Math.min(Theme.px(280), Math.max(Theme.px(90), options.size() * Theme.px(34)));
        scroll.setPreferredSize(new Dimension(Theme.px(760), popupHeight));
        content.add(scroll, BorderLayout.CENTER);
        popup.add(content);
        return popup;
    }

    private void updatePickerLabels() {
        String names = selectedCategoryNames();
        if (names.isBlank()) {
            categoryPicker.setText("اختيار التخصصات  ▾");
            categoryPicker.setToolTipText("لم يتم الاختيار بعد");
            return;
        }

        String visibleNames = names.length() > 78
                ? names.substring(0, 75) + "..."
                : names;
        categoryPicker.setText(visibleNames + "  ▾");
        categoryPicker.setToolTipText(names);
    }

    private String selectedCategoryNames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < categoryModel.size(); i++) {
            CategoryDto item = categoryModel.get(i);
            if (selectedCategoryIds.contains(item.id())) names.add(categoryName(item));
        }
        return String.join("، ", names);
    }

    private void confirmLogout() {
        int choice = AppDialog.showConfirmDialog(this,
                "هل أنت متأكد أنك تريد تسجيل الخروج؟", "تسجيل الخروج",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) actions.logout();
    }

    private void save() {
        Integer years = null;
        String yearsText = yearsExperience.getText().trim();
        if (!yearsText.isEmpty()) {
            try {
                years = Integer.parseInt(normalizeDigits(yearsText));
                if (years < 0 || years > 70) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                AppDialog.showMessageDialog(this, "اكتب عدد سنوات خبرة صحيحًا بين 0 و70.");
                return;
            }
        }

        List<Long> categories = new ArrayList<>(selectedCategoryIds);
        if (categories.isEmpty()) {
            AppDialog.showMessageDialog(this, "اختَر تخصصًا واحدًا على الأقل.");
            return;
        }

        // City selection now lives only above the map in CoverageScreen.
        // Keep the technician's previously saved cities unchanged at this step.
        List<Long> existingCities = profile == null || profile.cityIds() == null
                ? List.of()
                : new ArrayList<>(profile.cityIds());

        actions.save(bio.getText().trim(), years, acceptsEmergencies.isSelected(), categories, existingCities);
    }

    private void addField(JTextField field, int x, int y, int width, int height) {
        field.setBounds(Theme.px(x), Theme.px(y), Theme.px(width), Theme.px(height));
        add(field);
    }

    private static JTextField field(String value) {
        JTextField field = new JTextField(value);
        field.setFont(Theme.regular(15));
        field.setForeground(Theme.INK);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(0, Theme.px(10), 0, Theme.px(10))));
        field.setMargin(new Insets(0, 0, 0, 0));
        field.setHorizontalAlignment(JTextField.RIGHT);
        field.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return field;
    }

    private static String categoryName(CategoryDto category) {
        if (category == null) return "قسم غير معروف";
        if (category.nameAr() != null && !category.nameAr().isBlank()) return category.nameAr();
        if (category.nameEn() != null && !category.nameEn().isBlank()) return category.nameEn();
        return "قسم " + category.id();
    }

    private static String normalizeDigits(String value) {
        StringBuilder result = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c >= '\u0660' && c <= '\u0669') result.append((char) ('0' + c - '\u0660'));
            else if (c >= '\u06F0' && c <= '\u06F9') result.append((char) ('0' + c - '\u06F0'));
            else result.append(c);
        }
        return result.toString();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String rootMessage(Exception ex) {
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }

    private JLabel label(String text, Font font, Color color,
                         int x, int y, int width, int height, int align) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(align);
        int pad = 20;
        int labelX = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        label.setBounds(Theme.px(labelX), Theme.px(y), Theme.px(width + pad), Theme.px(height));
        return label;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        card(g, 255, 475);
        g.dispose();
    }

    private static void card(Graphics2D g, int y, int height) {
        Ui.roundRect(g, Theme.SURFACE, Theme.px(300), Theme.px(y),
                Theme.px(840), Theme.px(height), Theme.fx(12));
        Ui.roundBorder(g, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(300), Theme.px(y),
                Theme.px(840), Theme.px(height), Theme.fx(12));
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
        return selectedCategoryNames().isBlank()
                ? new String[0]
                : selectedCategoryNames().split("،\\s*");
    }
}
