package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.ServiceDto;
import sal7ly.model.Models.CreateRepairRequestDto;
import sal7ly.model.Models.RequestAddressDto;
import sal7ly.model.Models.RepairRequestDetailsDto;
import sal7ly.ui.components.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.geom.Line2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** New request flow. All numbers are design pixels of the 1440x1024 frame. */
public class NewRequestPanel extends JPanel {

    public record RequestData(long categoryId, String category, String description, List<File> photos,
                              String address, String urgency) {}

    @FunctionalInterface
    public interface CatalogActions {
        List<ServiceDto> getServices(long categoryId) throws Exception;
        default ServiceDto getService(int serviceId) throws Exception { return null; }
    }

    @FunctionalInterface
    public interface RequestActions {
        RepairRequestDetailsDto create(CreateRepairRequestDto request) throws Exception;
    }

    private static final String[] TITLES = {"اختار نوع العطل", "وصف المشكلة والصور",
            "العنوان والموقع", "مستوى الاستعجال", "مراجعة وتأكيد الطلب"};
    private static final String[] CRUMBS = {"اختيار القسم", "الوصف", "العنوان", "الاستعجال", "المراجعة"};
    private static final String[] URGENCIES = {"عادي", "مستعجل", "طوارئ"};

    private final TopNav.Listener router;
    private final List<File> photos = new ArrayList<>();
    private final JTextArea description = new JTextArea();
    private final JTextField address = new JTextField(); private final JTextField building = new JTextField(); private final JTextField floor = new JTextField();
    private final List<CategoryDto> categories;
    private final CatalogActions catalogActions;
    private final Long cityId;
    private final RequestActions requestActions;
    private List<ServiceDto> services = List.of();
    private ServiceDto selectedService;
    private long categoryId = -1;
    private String category = "", urgency = "عادي";
    private boolean loadingServices;
    private int hazardIndex = 0;
    private int step = 0;
    private JButton next, back;

    public NewRequestPanel() {
        this(null, List.of(), null, null, null);
    }

    public NewRequestPanel(TopNav.Listener router) {
        this(router, List.of(), null, null, null);
    }

    public NewRequestPanel(TopNav.Listener router, List<CategoryDto> categories,
                           CatalogActions catalogActions) {
        this(router, categories, catalogActions, null, null);
    }

    public NewRequestPanel(TopNav.Listener router, List<CategoryDto> categories,
                           CatalogActions catalogActions, Long cityId,
                           RequestActions requestActions) {
        this(router, categories, catalogActions, cityId, requestActions, null);
    }

    public NewRequestPanel(TopNav.Listener router, List<CategoryDto> categories,
                           CatalogActions catalogActions, Long cityId,
                           RequestActions requestActions, Long initialCategoryId) {
        this.router = router;
        this.categories = categories == null ? List.of() : List.copyOf(categories);
        this.catalogActions = catalogActions;
        this.cityId = cityId;
        this.requestActions = requestActions;
        setLayout(null);
        setBackground(Theme.PAGE);
        setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT)));

        description.setFont(Theme.regular(15));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        address.setFont(Theme.regular(15));
        address.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        address.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12))));
        for (JTextField extra : new JTextField[]{building, floor}) { extra.setFont(address.getFont()); extra.setBorder(address.getBorder()); extra.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT); } if (initialCategoryId != null) {
            for (CategoryDto item : this.categories) {
                if (item.id() == initialCategoryId) {
                    categoryId = item.id();
                    category = categoryName(item);
                    break;
                }
            }
        }
        render();
        if (categoryId > 0) loadServices(categoryId);
    }

    /* ---------- الرسم ---------- */

    private void frame(String crumb) {
        removeAll();
        place(this, new TopNav("orders", true, router), 0, 0, 1440, 69);
        place(this, new Footer(), 0, 931, 1440, 93);
        // مسار التنقل من اليمين
        text(this, "الرئيسية", Theme.regular(12), Theme.MUTED, JLabel.RIGHT, 1248, 100, 80, 24);
        text(this, "‹", Theme.regular(12), Theme.MUTED, JLabel.CENTER, 1232, 100, 16, 24);
        text(this, "طلب جديد", Theme.regular(12), Theme.MUTED, JLabel.RIGHT, 1152, 100, 80, 24);
        text(this, "‹", Theme.regular(12), Theme.MUTED, JLabel.CENTER, 1136, 100, 16, 24);
        text(this, crumb, Theme.bold(12), Theme.INK, JLabel.RIGHT, 1016, 100, 120, 24);
    }

    private void render() {
        frame(CRUMBS[step]);
        place(this, new StepCard(TITLES[step], step + 1, 5), 300, 137, 840, 103);

        int categoryRows = (categories.size() + 3) / 4;
        int height = switch (step) {
            case 0 -> categories.isEmpty() ? 240 : Math.max(240, 25 + categoryRows * 101 + 62);
            case 1, 2 -> 300;
            case 3 -> 230;
            case 4 -> 320;
            default -> 280;
        };
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        switch (step) {
            case 0 -> categories(card);
            case 1 -> description(card);
            case 2 -> address(card);
            case 3 -> { urgencies(card); hazardPicker(card); }
            default -> review(card);
        }
        place(this, card, 300, 264, 840, height);

        int y = 264 + height + 36;
        next = new FlatButton(step == 4 ? "انشر الطلب" : "حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        next.addActionListener(e -> goNext());
        back.addActionListener(e -> {
            if (step > 0) { step--; render(); }
            else navigate("home");
        });
        place(this, next, 300, y, 128, 48);
        place(this, back, 1060, y, 80, 48);
        refresh();
    }

    private void categories(JPanel card) {
        if (categories.isEmpty()) {
            text(card, "لا توجد أقسام محمّلة. ارجع وحاول تحميل الكتالوج مرة أخرى.",
                    Theme.regular(14), Theme.MUTED, JLabel.CENTER, 25, 70, 790, 50);
            return;
        }

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < categories.size(); i++) {
            CategoryDto item = categories.get(i);
            String name = categoryName(item);
            Tile tile = new Tile(name, new LineIcon(i), Theme.NAVY);
            tile.setSelected(item.id() == categoryId);
            tile.addActionListener(e -> {
                category = name;
                categoryId = item.id();
                selectedService = null;
                loadServices(item.id());
            });
            group.add(tile);
            // نفس ترتيب الشبكة: أربعة أعمدة والعمود الأول ناحية اليمين.
            place(card, tile, 25 + (3 - i % 4) * 201, 25 + (i / 4) * 101, 187, 89);
        }

        int serviceY = 25 + ((categories.size() + 3) / 4) * 101;
        if (categoryId > 0) {
            text(card, "الخدمات المتاحة", Theme.medium(13), Theme.INK,
                    JLabel.RIGHT, 25, serviceY, 790, 20);

            if (loadingServices) {
                text(card, "جاري تحميل الخدمات...", Theme.regular(12), Theme.MUTED,
                        JLabel.RIGHT, 25, serviceY + 22, 790, 28);
            } else if (services.isEmpty()) {
                text(card, "لا توجد خدمات متاحة لهذا القسم حاليًا.", Theme.regular(12), Theme.MUTED,
                        JLabel.RIGHT, 25, serviceY + 22, 790, 28);
            } else {
                String[] serviceNames = services.stream()
                        .map(this::serviceLabel)
                        .toArray(String[]::new);
                JComboBox<String> servicePicker = new JComboBox<>(serviceNames);
                servicePicker.setFont(Theme.regular(13));
                servicePicker.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

                int selectedIndex = 0;
                if (selectedService != null) {
                    for (int i = 0; i < services.size(); i++) {
                        if (services.get(i).id() == selectedService.id()) {
                            selectedIndex = i;
                            break;
                        }
                    }
                }
                servicePicker.setSelectedIndex(selectedIndex);
                selectedService = services.get(selectedIndex);
                servicePicker.addActionListener(e -> {
                    int index = servicePicker.getSelectedIndex();
                    if (index >= 0 && index < services.size()) {
                        selectedService = services.get(index);
                    }
                });
                place(card, servicePicker, 25, serviceY + 22, 635, 34);
                JButton details = new FlatButton("تفاصيل الخدمة", FlatButton.Variant.SECONDARY,
                        Theme.R_CTRL, 12);
                details.addActionListener(e -> showSelectedServiceDetails());
                place(card, details, 670, serviceY + 22, 145, 34);
            }
        }
    }

    private void loadServices(long selectedCategoryId) {
        if (catalogActions == null) return;

        services = List.of();
        loadingServices = true;
        render();

        new SwingWorker<List<ServiceDto>, Void>() {
            @Override
            protected List<ServiceDto> doInBackground() throws Exception {
                return catalogActions.getServices(selectedCategoryId);
            }

            @Override
            protected void done() {
                // تجاهل نتيجة طلب قديم لو المستخدم اختار قسمًا آخر أثناء التحميل.
                if (categoryId != selectedCategoryId) return;

                loadingServices = false;
                try {
                    List<ServiceDto> result = get();
                    services = result == null ? List.of() : result;
                } catch (Exception ex) {
                    services = List.of();
                    sal7ly.ui.components.AppDialog.showMessageDialog(NewRequestPanel.this,
                            "تعذر تحميل خدمات القسم: " + ex.getMessage(),
                            "خطأ في تحميل الخدمات", JOptionPane.ERROR_MESSAGE);
                }
                render();
            }
        }.execute();
    }


    private void showSelectedServiceDetails() {
        if (selectedService == null) return;
        if (catalogActions == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this, serviceLabel(selectedService));
            return;
        }
        int serviceId = selectedService.id();
        new SwingWorker<ServiceDto, Void>() {
            @Override protected ServiceDto doInBackground() throws Exception {
                return catalogActions.getService(serviceId);
            }
            @Override protected void done() {
                try {
                    ServiceDto details = get();
                    if (details == null) details = selectedService;
                    String message = serviceLabel(details)
                            + "\n" + (details.description() == null ? "" : details.description());
                    sal7ly.ui.components.AppDialog.showMessageDialog(NewRequestPanel.this, message,
                            "تفاصيل الخدمة", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(NewRequestPanel.this, ex.getMessage(),
                            "تعذر تحميل تفاصيل الخدمة", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static String categoryName(CategoryDto category) {
        if (category == null) return "قسم غير معروف";
        if (category.nameAr() != null && !category.nameAr().isBlank()) return category.nameAr();
        if (category.nameEn() != null && !category.nameEn().isBlank()) return category.nameEn();
        return "قسم " + category.id();
    }

    private String serviceLabel(ServiceDto service) {
        String name = service.name() == null || service.name().isBlank()
                ? "خدمة " + service.id() : service.name();
        return service.startingPrice() == null
                ? name
                : name + " - يبدأ من " + service.startingPrice() + " جنيه";
    }

    private void urgencies(JPanel card) {
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < URGENCIES.length; i++) {
            String name = URGENCIES[i];
            Tile tile = new Tile(name, null, i == 2 ? Theme.EMERGENCY : Theme.NAVY);
            tile.setSelected(name.equals(urgency));
            tile.addActionListener(e -> { urgency = name; render(); });
            group.add(tile);
            place(card, tile, 25 + (2 - i) * 268, 25, 254, 90);
        }
    }

    private void hazardPicker(JPanel card) {
        if (!"\u0637\u0648\u0627\u0631\u0626".equals(urgency)) return;
        text(card, "\u0646\u0648\u0639 \u0627\u0644\u062e\u0637\u0631", Theme.medium(14), Theme.EMERGENCY,
                JLabel.RIGHT, 25, 130, 790, 24);
        JComboBox<String> box = new JComboBox<>(new String[]{"\u062a\u0633\u0631\u064a\u0628 \u063a\u0627\u0632",
                "\u062e\u0637\u0631 \u0643\u0647\u0631\u0628\u0627\u0626\u064a", "\u062a\u0633\u0631\u064a\u0628 \u0645\u064a\u0627\u0647"});
        box.setFont(Theme.regular(14));
        box.setSelectedIndex(hazardIndex);
        box.addActionListener(e -> hazardIndex = box.getSelectedIndex());
        place(card, box, 25, 160, 790, 40);
    }

    private void description(JPanel card) {
        JButton add = new FlatButton("+ صورة", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        add.addActionListener(e -> choosePhotos());
        place(card, add, 719, 25, 96, 72);

        int shown = Math.min(photos.size(), 7);
        for (int i = 0; i < shown; i++) {
            Image img = new ImageIcon(photos.get(i).getPath()).getImage()
                    .getScaledInstance(Theme.px(72), Theme.px(72), Image.SCALE_SMOOTH);
            place(card, new JLabel(new ImageIcon(img)), 635 - i * 84, 25, 72, 72);
        }
        JScrollPane scroll = new JScrollPane(description);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        place(card, scroll, 25, 115, 790, 160);
    }

    private void address(JPanel card) {
        RoundPanel map = new RoundPanel(Theme.CHIP, Theme.R_CTRL);
        text(map, "\u0627\u0633\u062d\u0628 \u0627\u0644\u062f\u0628\u0648\u0633 \u0644\u062a\u062d\u062f\u064a\u062f \u0645\u0648\u0642\u0639\u0643", Theme.medium(14), Theme.NAVY, JLabel.CENTER, 0, 0, 790, 110);
        place(card, map, 25, 20, 790, 110);
        text(card, "\u0627\u0644\u0634\u0627\u0631\u0639", Theme.medium(14), Theme.INK, JLabel.RIGHT, 25, 140, 790, 24);
        place(card, address, 25, 166, 790, 40);
        text(card, "\u0631\u0642\u0645 \u0627\u0644\u0639\u0645\u0627\u0631\u0629", Theme.medium(14), Theme.INK, JLabel.RIGHT, 420, 214, 395, 24);
        place(card, building, 420, 240, 395, 40);
        text(card, "\u0627\u0644\u062f\u0648\u0631 (\u0627\u062e\u062a\u064a\u0627\u0631\u064a)", Theme.medium(14), Theme.INK, JLabel.RIGHT, 25, 214, 380, 24);
        place(card, floor, 25, 240, 380, 40);
    }

    private void review(JPanel card) {
        String serviceName = selectedService == null
                ? "لم يتم تحديد خدمة"
                : serviceLabel(selectedService);
        String photoSummary = photos.isEmpty() ? "لا توجد" : photos.size() + " (محفوظة محليًا فقط؛ لن تُرسل مع الطلب)";
        String[][] rows = {{"القسم", category.isBlank() ? "غير محدد" : category},
                {"الخدمة", serviceName},
                {"الاستعجال", urgency},
                {"العنوان", address.getText() + "\u060c \u0639\u0645\u0627\u0631\u0629 " + building.getText() + (floor.getText().isBlank() ? "" : "\u060c \u0627\u0644\u062f\u0648\u0631 " + floor.getText())},
                {"الوصف", description.getText()},
                {"الصور", photoSummary}};
        for (int i = 0; i < rows.length; i++) {
            int y = 25 + i * 48;
            text(card, rows[i][0], Theme.regular(14), Theme.MUTED, JLabel.RIGHT, 665, y, 150, 28);
            if (i == 2) {
                boolean emergency = urgency.equals("طوارئ");
                place(card, new Pill(urgency, emergency ? Theme.EMERGENCY_BG : Theme.CHIP,
                                emergency ? Theme.EMERGENCY : Theme.NAVY, Theme.R_CHIP, 13, emergency),
                        25, y, 90, 28);
            } else {
                text(card, rows[i][1], Theme.bold(14), Theme.INK, JLabel.LEFT, 25, y, 620, 28);
            }
        }
    }

    private void success(RepairRequestDetailsDto created) {
        frame("تفاصيل الطلب");

        RoundPanel banner = new RoundPanel(new Color(0xECFDF3), Theme.SUCCESS, Theme.R_CHIP);
        text(banner, "✓ تم إرسال طلب الصيانة بنجاح", Theme.medium(15), Theme.INK,
                JLabel.RIGHT, 16, 0, 734, 50);
        place(this, banner, 336, 134, 768, 50);

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
        RoundPanel circle = new RoundPanel(Theme.CHIP, 32);
        place(circle, new JLabel(new LineIcon(0), JLabel.CENTER), 0, 0, 64, 64);
        place(card, circle, 352, 24, 64, 64);
        text(card, "رقم طلبك: " + created.id(), Theme.bold(24), Theme.INK,
                JLabel.CENTER, 0, 104, 768, 40);
        text(card, "الحالة: " + statusArabic(created.status()), Theme.medium(16), Theme.NAVY,
                JLabel.CENTER, 0, 150, 768, 30);
        text(card, "تقدر تتابع حالة الطلب من صفحة طلباتي.", Theme.regular(14), Theme.MUTED,
                JLabel.CENTER, 0, 190, 768, 28);
        place(this, card, 336, 202, 768, 250);

        JButton mine = new FlatButton("الانتقال إلى طلباتي", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        mine.addActionListener(e -> navigate("orders"));
        place(this, mine, 778, 474, 180, 50);
        refresh();
    }

    private static String statusArabic(String status) {
        if (status == null) return "غير معروف";
        return switch (status) {
            case "Pending" -> "بانتظار فني";
            case "Accepted" -> "تم قبول الطلب";
            case "InProgress" -> "جاري التنفيذ";
            case "Completed" -> "مكتمل";
            case "Cancelled" -> "ملغي";
            default -> status;
        };
    }

    /* ---------- المنطق ---------- */

    private void goNext() {
        String error = null;
        if (step == 0 && categoryId <= 0) error = "من فضلك اختار قسم الصيانة";
        if (step == 1 && description.getText().isBlank()) error = "من فضلك اكتب وصف المشكلة";
        if (step == 2 && (address.getText().isBlank() || building.getText().isBlank())) error = "\u0627\u0643\u062a\u0628 \u0627\u0644\u0634\u0627\u0631\u0639 \u0648\u0631\u0642\u0645 \u0627\u0644\u0639\u0645\u0627\u0631\u0629"; if (false) error = "من فضلك اكتب العنوان";
        if (error != null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this, error);
        } else if (step < 4) {
            step++;
            render();
        } else {
            publish();
        }
    }

    private void publish() {
        if (requestActions == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this,
                    "عملية إنشاء الطلب غير موصّلة في هذه النسخة.",
                    "غير متاح", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cityId == null || cityId <= 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this,
                    "لا يمكن إرسال الطلب قبل ضبط City ID. شغّل التطبيق مع الخاصية -Dsal7ly.cityId=<id>.",
                    "بيانات المدينة مطلوبة", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (categoryId <= 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this, "اختار قسم الصيانة أولًا.");
            return;
        }

        String street = address.getText().trim();
        RequestAddressDto requestAddress = new RequestAddressDto(
                street, building.getText().trim(), floor.getText().isBlank() ? null : floor.getText().trim(), null, null, null);
        CreateRepairRequestDto body = new CreateRepairRequestDto(
                cityId,
                categoryId,
                description.getText().trim(),
                "طوارئ".equals(urgency),
                "\u0637\u0648\u0627\u0631\u0626".equals(urgency) ? Integer.valueOf(hazardIndex + 1) : null,
                requestAddress
        );

        next.setEnabled(false);
        back.setEnabled(false);
        new SwingWorker<RepairRequestDetailsDto, Void>() {
            @Override
            protected RepairRequestDetailsDto doInBackground() throws Exception {
                return requestActions.create(body);
            }

            @Override
            protected void done() {
                try {
                    RepairRequestDetailsDto created = get();
                    if (created == null) {
                        throw new IllegalStateException("السيرفر لم يُرجع تفاصيل الطلب.");
                    }
                    success(created);
                } catch (Exception ex) {
                    next.setEnabled(true);
                    back.setEnabled(true);
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    sal7ly.ui.components.AppDialog.showMessageDialog(NewRequestPanel.this,
                            cause.getMessage() == null ? "تعذر إرسال الطلب." : cause.getMessage(),
                            "فشل إرسال الطلب", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void choosePhotos() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        for (File f : chooser.getSelectedFiles()) {
            if (!photos.contains(f)) photos.add(f);
        }
        render();
    }

    public long selectedCategoryId() {
        return categoryId;
    }

    private void navigate(String section) {
        if (router != null) router.onNavigate(section);
    }

    /* ---------- أدوات ---------- */

    private void refresh() {
        revalidate();
        repaint();
    }

    private static void place(JComponent parent, JComponent child, int x, int y, int w, int h) {
        child.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(child);
    }

    private static void text(JComponent parent, String value, Font font, Color color, int align,
                             int x, int y, int w, int h) {
        JLabel l = new JLabel(value, align);
        l.setFont(font);
        l.setForeground(color);
        place(parent, l, x, y, w, h);
    }

    private static class Tile extends JToggleButton {
        private final Color accent;

        Tile(String label, Icon icon, Color accent) {
            super(label, icon);
            this.accent = accent;
            setUI(new BasicButtonUI());
            setFont(Theme.medium(15));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setVerticalTextPosition(BOTTOM);
            setHorizontalTextPosition(CENTER);
            setIconTextGap(Theme.px(10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = Theme.px(Theme.R_CHIP * 2);
            g2.setColor(isSelected() ? Theme.CHIP : Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(isSelected() ? accent : Theme.LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            setForeground(isSelected() || accent == Theme.EMERGENCY ? accent : Theme.INK);
            super.paintComponent(g);
        }
    }

    /** أيقونات خطية مرسومة بالكود، بنفس ترتيب الأقسام القادمة من الـAPI. */
    private record LineIcon(int type) implements Icon {
        public int getIconWidth() { return Theme.px(24); }
        public int getIconHeight() { return Theme.px(24); }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.scale(Theme.scale() * 24 / 18, Theme.scale() * 24 / 18);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.INK);
            switch (type) {
                case 0 -> { g2.drawLine(3, 15, 10, 8); g2.drawArc(8, 2, 8, 8, 90, 270); }
                case 1 -> { g2.drawRoundRect(8, 9, 7, 7, 3, 3); g2.drawArc(2, 2, 8, 8, 0, 270);
                    g2.drawLine(15, 11, 17, 11); g2.drawLine(15, 14, 17, 14); }
                case 2 -> { g2.drawRoundRect(3, 1, 12, 16, 3, 3); g2.drawOval(6, 7, 6, 6);
                    g2.drawLine(6, 4, 7, 4); }
                case 3 -> { for (int a = 0; a < 180; a += 45) {
                    double r = Math.toRadians(a), dx = 8 * Math.cos(r), dy = 8 * Math.sin(r);
                    g2.draw(new Line2D.Double(9 - dx, 9 - dy, 9 + dx, 9 + dy));
                } }
                case 4 -> { g2.rotate(Math.PI / 4, 9, 9); g2.drawRect(6, 0, 6, 18);
                    g2.drawLine(6, 6, 9, 6); g2.drawLine(6, 12, 9, 12); }
                case 5 -> { g2.drawRoundRect(3, 8, 12, 9, 3, 3); g2.drawArc(5, 1, 8, 10, 0, 180);
                    g2.drawLine(9, 11, 9, 13); }
                case 6 -> { g2.drawRoundRect(3, 2, 12, 6, 2, 2); g2.drawLine(3, 11, 15, 11);
                    g2.drawLine(9, 11, 9, 17); }
                default -> { g2.drawRect(2, 2, 14, 14); g2.drawLine(9, 2, 9, 16);
                    g2.drawLine(2, 2, 9, 12); g2.drawLine(16, 2, 9, 12); }
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        Theme.load();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        Theme.setScale(Math.min(1.0, Math.min((screen.width - 20) / (double) Theme.WIDTH,
                (screen.height - 50) / (double) Theme.HEIGHT)));
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("صلحلي");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new NewRequestPanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}