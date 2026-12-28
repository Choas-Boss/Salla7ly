
package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.CityDto;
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

import sal7ly.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


import sal7ly.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * New request flow. All numbers are design pixels of the 1440x1024 frame.
 */
public class NewRequestPanel extends JPanel {

    public record RequestData(
            long categoryId,
            String category,
            String description,
            List<File> photos,
            String address,
            String urgency
    ) {}

    @FunctionalInterface
    public interface CatalogActions {
        List<ServiceDto> getServices(long categoryId) throws Exception;

        default ServiceDto getService(int serviceId) throws Exception {
            return null;
        }
    }

    @FunctionalInterface
    public interface RequestActions {
        RepairRequestDetailsDto create(CreateRepairRequestDto request)
                throws Exception;
    }

    private static final String[] TITLES = {
            "اختار نوع العطل",
            "وصف المشكلة والصور",
            "العنوان والموقع",
            "مستوى الاستعجال",
            "مراجعة وتأكيد الطلب"
    };

    private static final String[] CRUMBS = {
            "اختيار القسم",
            "الوصف",
            "العنوان",
            "الاستعجال",
            "المراجعة"
    };

    private static final String[] URGENCIES = {
            "عادي",
            "مستعجل",
            "طوارئ"
    };

    private final TopNav.Listener router;

    private final List<File> photos = new ArrayList<>();

    private final JTextArea description = new JTextArea();

    private final JTextField address = new JTextField();
    private final JTextField building = new JTextField();
    private final JTextField floor = new JTextField();

    private final List<CategoryDto> categories;
    private final List<CityDto> cities;

    private final CatalogActions catalogActions;
    private final Long cityId;
    private final RequestActions requestActions;

    private final JComboBox<CityDto> cityPicker = new JComboBox<>();

    private List<ServiceDto> services = List.of();

    private ServiceDto selectedService;

    private long categoryId = -1;

    private String category = "";
    private String urgency = "عادي";

    private boolean loadingServices;

    private int hazardIndex = 0;
    private int step = 0;

    private double selectedLat = 31.2001;
    private double selectedLng = 29.9187;

    private int mapZoom = 14;

    private JButton next;
    private JButton back;

    public NewRequestPanel() {
        this(null, List.of(), null, null, null);
    }

    public NewRequestPanel(TopNav.Listener router) {
        this(router, List.of(), null, null, null);
    }

    public NewRequestPanel(
            TopNav.Listener router,
            List<CategoryDto> categories,
            CatalogActions catalogActions
    ) {
        this(router, categories, catalogActions, null, null);
    }

    /**
     * Existing constructor retained for compatibility with screens
     * that still provide only a city ID.
     */
    public NewRequestPanel(
            TopNav.Listener router,
            List<CategoryDto> categories,
            CatalogActions catalogActions,
            Long cityId,
            RequestActions requestActions
    ) {
        this(
                router,
                categories,
                catalogActions,
                List.of(),
                cityId,
                requestActions,
                null
        );
    }

    /**
     * Existing constructor retained for compatibility with screens
     * that still provide only a city ID and initial category.
     */
    public NewRequestPanel(
            TopNav.Listener router,
            List<CategoryDto> categories,
            CatalogActions catalogActions,
            Long cityId,
            RequestActions requestActions,
            Long initialCategoryId
    ) {
        this(
                router,
                categories,
                catalogActions,
                List.of(),
                cityId,
                requestActions,
                initialCategoryId
        );
    }

    /**
     * New constructor that receives the cities loaded from GET /api/cities.
     */
    public NewRequestPanel(
            TopNav.Listener router,
            List<CategoryDto> categories,
            CatalogActions catalogActions,
            List<CityDto> cities,
            Long preferredCityId,
            RequestActions requestActions,
            Long initialCategoryId
    ) {
        this.router = router;

        this.categories = categories == null
                ? List.of()
                : List.copyOf(categories);

        this.cities = cities == null
                ? List.of()
                : List.copyOf(cities);

        this.catalogActions = catalogActions;
        this.cityId = preferredCityId;
        this.requestActions = requestActions;

        setLayout(null);
        setBackground(Theme.PAGE);

        setPreferredSize(
                new Dimension(
                        Theme.px(Theme.WIDTH),
                        Theme.px(Theme.HEIGHT)
                )
        );

        description.setFont(Theme.regular(15));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setComponentOrientation(
                ComponentOrientation.RIGHT_TO_LEFT
        );

        address.setFont(Theme.regular(15));
        address.setComponentOrientation(
                ComponentOrientation.RIGHT_TO_LEFT
        );

        address.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.LINE),
                        BorderFactory.createEmptyBorder(
                                0,
                                Theme.px(12),
                                0,
                                Theme.px(12)
                        )
                )
        );

        for (JTextField extra : new JTextField[]{building, floor}) {
            extra.setFont(address.getFont());
            extra.setBorder(address.getBorder());
            extra.setComponentOrientation(
                    ComponentOrientation.RIGHT_TO_LEFT
            );
        }

        initializeCityPicker(preferredCityId);

        if (initialCategoryId != null) {
            for (CategoryDto item : this.categories) {
                if (item.id() == initialCategoryId) {
                    categoryId = item.id();
                    category = categoryName(item);
                    break;
                }
            }
        }

        render();

        if (categoryId > 0) {
            loadServices(categoryId);
        }
    }

    private void initializeCityPicker(Long preferredCityId) {
        cityPicker.setFont(Theme.regular(14));
        cityPicker.setComponentOrientation(
                ComponentOrientation.RIGHT_TO_LEFT
        );

        for (CityDto city : cities) {
            cityPicker.addItem(city);
        }

        CityDto initialCity = null;

        if (preferredCityId != null) {
            for (CityDto city : cities) {
                if (city.id() == preferredCityId) {
                    initialCity = city;
                    break;
                }
            }
        }

        if (initialCity == null && !cities.isEmpty()) {
            initialCity = cities.get(0);
        }

        if (initialCity != null) {
            cityPicker.setSelectedItem(initialCity);
            moveMapToCity(initialCity);
        }

        cityPicker.setEnabled(!cities.isEmpty());

        cityPicker.addActionListener(e -> {
            CityDto selected = (CityDto) cityPicker.getSelectedItem();

            if (selected == null) {
                return;
            }

            if (selected.latitude() == null
                    || selected.longitude() == null) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        this,
                        "إحداثيات المدينة غير متاحة حاليًا."
                );
                return;
            }

            moveMapToCity(selected);

            if (step == 2) {
                render();
            }
        });
    }

    private void moveMapToCity(CityDto city) {
        if (city == null
                || city.latitude() == null
                || city.longitude() == null) {
            return;
        }

        selectedLat = city.latitude();
        selectedLng = city.longitude();
        mapZoom = 13;
    }

    // ============================================================
    // Drawing
    // ============================================================

    private void frame(String crumb) {
        removeAll();

        place(
                this,
                new TopNav("orders", true, router),
                0, 0, 1440, 69
        );

        place(
                this,
                new Footer(),
                0, 931, 1440, 93
        );

        // Navigation breadcrumb.
        text(
                this,
                "الرئيسية",
                Theme.regular(12),
                Theme.MUTED,
                JLabel.RIGHT,
                1248, 100, 80, 24
        );

        text(
                this,
                "‹",
                Theme.regular(12),
                Theme.MUTED,
                JLabel.CENTER,
                1232, 100, 16, 24
        );

        text(
                this,
                "طلب جديد",
                Theme.regular(12),
                Theme.MUTED,
                JLabel.RIGHT,
                1152, 100, 80, 24
        );

        text(
                this,
                "‹",
                Theme.regular(12),
                Theme.MUTED,
                JLabel.CENTER,
                1136, 100, 16, 24
        );

        text(
                this,
                crumb,
                Theme.bold(12),
                Theme.INK,
                JLabel.RIGHT,
                1016, 100, 120, 24
        );
    }

    private void render() {
        frame(CRUMBS[step]);

        place(
                this,
                new StepCard(TITLES[step], step + 1, 5),
                300, 137, 840, 103
        );

        int categoryRows = (categories.size() + 3) / 4;

        int height = switch (step) {
            case 0 -> categories.isEmpty()
                    ? 240
                    : Math.max(240, 25 + categoryRows * 101 + 62);
            case 1 -> 300;
            case 2 -> 420;
            case 3 -> 230;
            case 4 -> 380;
            default -> 280;
        };

        RoundPanel card = new RoundPanel(
                Theme.SURFACE,
                Theme.LINE,
                12
        );

        switch (step) {
            case 0 -> categories(card);
            case 1 -> description(card);
            case 2 -> address(card);
            case 3 -> {
                urgencies(card);
                hazardPicker(card);
            }
            default -> review(card);
        }

        place(this, card, 300, 264, 840, height);

        int y = 264 + height + 36;

        next = new FlatButton(
                step == 4 ? "انشر الطلب" : "حفظ وكمل",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        back = new FlatButton(
                "رجوع",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        next.addActionListener(e -> goNext());

        back.addActionListener(e -> {
            if (step > 0) {
                step--;
                render();
            } else {
                navigate("home");
            }
        });

        place(this, next, 300, y, 128, 48);
        place(this, back, 1060, y, 80, 48);

        refresh();
    }

    private void categories(JPanel card) {
        if (categories.isEmpty()) {
            text(
                    card,
                    "لا توجد أقسام محمّلة. ارجع وحاول تحميل الكتالوج مرة أخرى.",
                    Theme.regular(14),
                    Theme.MUTED,
                    JLabel.CENTER,
                    25, 70, 790, 50
            );
            return;
        }

        ButtonGroup group = new ButtonGroup();

        for (int i = 0; i < categories.size(); i++) {
            CategoryDto item = categories.get(i);
            String name = categoryName(item);

            Tile tile = new Tile(
                    name,
                    new LineIcon(i),
                    Theme.NAVY
            );

            tile.setSelected(item.id() == categoryId);

            tile.addActionListener(e -> {
                category = name;
                categoryId = item.id();
                selectedService = null;
                loadServices(item.id());
            });

            group.add(tile);

            // Four columns; first visual column is on the right.
            place(
                    card,
                    tile,
                    25 + (3 - i % 4) * 201,
                    25 + (i / 4) * 101,
                    187,
                    89
            );
        }

        int serviceY = 25 + ((categories.size() + 3) / 4) * 101;

        if (categoryId > 0) {
            text(
                    card,
                    "الخدمات المتاحة",
                    Theme.medium(13),
                    Theme.INK,
                    JLabel.RIGHT,
                    25, serviceY, 790, 20
            );

            if (loadingServices) {
                text(
                        card,
                        "جاري تحميل الخدمات...",
                        Theme.regular(12),
                        Theme.MUTED,
                        JLabel.RIGHT,
                        25, serviceY + 22, 790, 28
                );

            } else if (services.isEmpty()) {
                text(
                        card,
                        "لا توجد خدمات متاحة لهذا القسم حاليًا.",
                        Theme.regular(12),
                        Theme.MUTED,
                        JLabel.RIGHT,
                        25, serviceY + 22, 790, 28
                );

            } else {
                String[] serviceNames = services.stream()
                        .map(this::serviceLabel)
                        .toArray(String[]::new);

                JComboBox<String> servicePicker =
                        new JComboBox<>(serviceNames);

                servicePicker.setFont(Theme.regular(13));
                servicePicker.setComponentOrientation(
                        ComponentOrientation.RIGHT_TO_LEFT
                );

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

                place(
                        card,
                        servicePicker,
                        25,
                        serviceY + 22,
                        635,
                        34
                );

                JButton details = new FlatButton(
                        "تفاصيل الخدمة",
                        FlatButton.Variant.SECONDARY,
                        Theme.R_CTRL,
                        12
                );

                details.addActionListener(
                        e -> showSelectedServiceDetails()
                );

                place(
                        card,
                        details,
                        670,
                        serviceY + 22,
                        145,
                        34
                );
            }
        }
    }

    private void loadServices(long selectedCategoryId) {
        if (catalogActions == null) {
            return;
        }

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
                // Ignore an old result if the user selected another category.
                if (categoryId != selectedCategoryId) {
                    return;
                }

                loadingServices = false;

                try {
                    List<ServiceDto> result = get();
                    services = result == null ? List.of() : result;

                } catch (Exception ex) {
                    services = List.of();

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            NewRequestPanel.this,
                            "تعذر تحميل خدمات القسم: " + ex.getMessage(),
                            "خطأ في تحميل الخدمات",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                render();
            }
        }.execute();
    }

    private void showSelectedServiceDetails() {
        if (selectedService == null) {
            return;
        }

        if (catalogActions == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    serviceLabel(selectedService)
            );
            return;
        }

        int serviceId = selectedService.id();

        new SwingWorker<ServiceDto, Void>() {

            @Override
            protected ServiceDto doInBackground() throws Exception {
                return catalogActions.getService(serviceId);
            }

            @Override
            protected void done() {
                try {
                    ServiceDto details = get();

                    if (details == null) {
                        details = selectedService;
                    }

                    String message = serviceLabel(details)
                            + "\n"
                            + (details.description() == null
                            ? ""
                            : details.description());

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            NewRequestPanel.this,
                            message,
                            "تفاصيل الخدمة",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {
                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            NewRequestPanel.this,
                            ex.getMessage(),
                            "تعذر تحميل تفاصيل الخدمة",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private static String categoryName(CategoryDto category) {
        if (category == null) {
            return "قسم غير معروف";
        }

        if (category.nameAr() != null
                && !category.nameAr().isBlank()) {
            return category.nameAr();
        }

        if (category.nameEn() != null
                && !category.nameEn().isBlank()) {
            return category.nameEn();
        }

        return "قسم " + category.id();
    }

    private String serviceLabel(ServiceDto service) {
        String name = service.name() == null
                || service.name().isBlank()
                ? "خدمة " + service.id()
                : service.name();

        return service.startingPrice() == null
                ? name
                : name + " - يبدأ من "
                + service.startingPrice()
                + " جنيه";
    }

    private void urgencies(JPanel card) {
        ButtonGroup group = new ButtonGroup();

        for (int i = 0; i < URGENCIES.length; i++) {
            String name = URGENCIES[i];

            Tile tile = new Tile(
                    name,
                    null,
                    i == 2 ? Theme.EMERGENCY : Theme.NAVY
            );

            tile.setSelected(name.equals(urgency));

            tile.addActionListener(e -> {
                urgency = name;
                render();
            });

            group.add(tile);

            place(
                    card,
                    tile,
                    25 + (2 - i) * 268,
                    25,
                    254,
                    90
            );
        }
    }

    private void hazardPicker(JPanel card) {
        if (!"طوارئ".equals(urgency)) {
            return;
        }

        text(
                card,
                "نوع الخطر",
                Theme.medium(14),
                Theme.EMERGENCY,
                JLabel.RIGHT,
                25, 130, 790, 24
        );

        JComboBox<String> box = new JComboBox<>(
                new String[]{
                        "تسريب غاز",
                        "خطر كهربائي",
                        "تسريب مياه"
                }
        );

        box.setFont(Theme.regular(14));
        box.setSelectedIndex(hazardIndex);

        box.addActionListener(
                e -> hazardIndex = box.getSelectedIndex()
        );

        place(card, box, 25, 160, 790, 40);
    }

    private void description(JPanel card) {
        JButton add = new FlatButton(
                "+ صورة",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                14
        );

        add.addActionListener(e -> choosePhotos());

        place(card, add, 719, 25, 96, 72);

        int shown = Math.min(photos.size(), 7);

        for (int i = 0; i < shown; i++) {
            Image img = new ImageIcon(
                    photos.get(i).getPath()
            ).getImage().getScaledInstance(
                    Theme.px(72),
                    Theme.px(72),
                    Image.SCALE_SMOOTH
            );

            place(
                    card,
                    new JLabel(new ImageIcon(img)),
                    635 - i * 84,
                    25,
                    72,
                    72
            );
        }

        JScrollPane scroll = new JScrollPane(description);
        scroll.setBorder(
                BorderFactory.createLineBorder(Theme.LINE)
        );

        place(card, scroll, 25, 115, 790, 160);
    }

    private void address(JPanel card) {
        text(
                card,
                "المدينة",
                Theme.medium(14),
                Theme.INK,
                JLabel.RIGHT,
                25, 8, 790, 22
        );

        place(
                card,
                cityPicker,
                25, 31, 790, 34
        );

        if (cities.isEmpty()) {
            text(
                    card,
                    "لم يتم تحميل قائمة المدن.",
                    Theme.regular(11),
                    Theme.MUTED,
                    JLabel.RIGHT,
                    25, 45, 790, 18
            );
        }

        MapPicker map = new MapPicker(
                selectedLat,
                selectedLng,
                mapZoom,
                (lat, lng, zoom) -> {
                    selectedLat = lat;
                    selectedLng = lng;
                    mapZoom = zoom;
                }
        );

        place(card, map, 25, 73, 790, 175);

        text(
                card,
                "الشارع",
                Theme.medium(14),
                Theme.INK,
                JLabel.RIGHT,
                25, 251, 790, 24
        );

        place(
                card,
                address,
                25, 277, 790, 36
        );

        text(
                card,
                "رقم العمارة",
                Theme.medium(14),
                Theme.INK,
                JLabel.RIGHT,
                420, 317, 395, 24
        );

        place(
                card,
                building,
                420, 343, 395, 40
        );

        text(
                card,
                "الدور (اختياري)",
                Theme.medium(14),
                Theme.INK,
                JLabel.RIGHT,
                25, 317, 380, 24
        );

        place(
                card,
                floor,
                25, 343, 380, 40
        );
    }

    private String selectedCityName() {
        CityDto selected = (CityDto) cityPicker.getSelectedItem();

        if (selected != null) {
            return selected.toString();
        }

        return cityId == null
                ? "غير محددة"
                : "مدينة رقم " + cityId;
    }

    private void review(JPanel card) {
        String serviceName = selectedService == null
                ? "لم يتم تحديد خدمة"
                : serviceLabel(selectedService);

        String photoSummary = photos.isEmpty()
                ? "لا توجد"
                : photos.size()
                + " (محفوظة محليًا فقط؛ لن تُرسل مع الطلب)";

        String coords = String.format(
                java.util.Locale.US,
                "%.5f, %.5f",
                selectedLat,
                selectedLng
        );

        String addressText = address.getText()
                + "، عمارة "
                + building.getText()
                + (floor.getText().isBlank()
                ? ""
                : "، الدور " + floor.getText())
                + " (" + coords + ")";

        String[][] rows = {
                {"المدينة", selectedCityName()},
                {"القسم", category.isBlank() ? "غير محدد" : category},
                {"الخدمة", serviceName},
                {"الاستعجال", urgency},
                {"العنوان", addressText},
                {"الوصف", description.getText()},
                {"الصور", photoSummary}
        };

        for (int i = 0; i < rows.length; i++) {
            int y = 18 + i * 48;

            text(
                    card,
                    rows[i][0],
                    Theme.regular(14),
                    Theme.MUTED,
                    JLabel.RIGHT,
                    665, y, 150, 28
            );

            if (i == 3) {
                boolean emergency = urgency.equals("طوارئ");

                place(
                        card,
                        new Pill(
                                urgency,
                                emergency
                                        ? Theme.EMERGENCY_BG
                                        : Theme.CHIP,
                                emergency
                                        ? Theme.EMERGENCY
                                        : Theme.NAVY,
                                Theme.R_CHIP,
                                13,
                                emergency
                        ),
                        25, y, 90, 28
                );

            } else {
                text(
                        card,
                        rows[i][1],
                        Theme.bold(14),
                        Theme.INK,
                        JLabel.LEFT,
                        25, y, 620, 28
                );
            }
        }
    }

    private void success(RepairRequestDetailsDto created) {
        frame("تفاصيل الطلب");

        RoundPanel banner = new RoundPanel(
                new Color(0xECFDF3),
                Theme.SUCCESS,
                Theme.R_CHIP
        );

        text(
                banner,
                "✓ تم إرسال طلب الصيانة بنجاح",
                Theme.medium(15),
                Theme.INK,
                JLabel.RIGHT,
                16, 0, 734, 50
        );

        place(this, banner, 336, 134, 768, 50);

        RoundPanel card = new RoundPanel(
                Theme.SURFACE,
                Theme.LINE,
                12
        );

        RoundPanel circle = new RoundPanel(
                Theme.CHIP,
                32
        );

        place(
                circle,
                new JLabel(new LineIcon(0), JLabel.CENTER),
                0, 0, 64, 64
        );

        place(card, circle, 352, 24, 64, 64);

        text(
                card,
                "رقم طلبك: " + created.id(),
                Theme.bold(24),
                Theme.INK,
                JLabel.CENTER,
                0, 104, 768, 40
        );

        text(
                card,
                "الحالة: " + statusArabic(created.status()),
                Theme.medium(16),
                Theme.NAVY,
                JLabel.CENTER,
                0, 150, 768, 30
        );

        text(
                card,
                "تقدر تتابع حالة الطلب من صفحة طلباتي.",
                Theme.regular(14),
                Theme.MUTED,
                JLabel.CENTER,
                0, 190, 768, 28
        );

        place(this, card, 336, 202, 768, 250);

        JButton mine = new FlatButton(
                "الانتقال إلى طلباتي",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        mine.addActionListener(e -> navigate("orders"));

        place(this, mine, 778, 474, 180, 50);

        refresh();
    }

    private static String statusArabic(String status) {
        if (status == null) {
            return "غير معروف";
        }

        return switch (status) {
            case "Pending" -> "بانتظار فني";
            case "Accepted" -> "تم قبول الطلب";
            case "InProgress" -> "جاري التنفيذ";
            case "Completed" -> "مكتمل";
            case "Cancelled" -> "ملغي";
            default -> status;
        };
    }

    // ============================================================
    // Flow logic
    // ============================================================

    private void goNext() {
        String error = null;

        if (step == 0 && categoryId <= 0) {
            error = "من فضلك اختار قسم الصيانة";
        }

        if (step == 1 && description.getText().isBlank()) {
            error = "من فضلك اكتب وصف المشكلة";
        }

        if (step == 2) {
            if (cities.isEmpty() && cityId == null) {
                error = "من فضلك اختار المدينة";
            } else if (!cities.isEmpty()
                    && cityPicker.getSelectedItem() == null) {
                error = "من فضلك اختار المدينة";
            } else if (address.getText().isBlank()
                    || building.getText().isBlank()) {
                error = "اكتب الشارع ورقم العمارة";
            }
        }

        if (error != null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    error
            );

        } else if (step < 4) {
            step++;
            render();

        } else {
            publish();
        }
    }

    private void publish() {
        if (requestActions == null) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "عملية إنشاء الطلب غير موصّلة في هذه النسخة.",
                    "غير متاح",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Long selectedCityId = cityId;

        if (!cities.isEmpty()) {
            CityDto selectedCity =
                    (CityDto) cityPicker.getSelectedItem();

            if (selectedCity == null) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        this,
                        "من فضلك اختار المدينة.",
                        "بيانات المدينة مطلوبة",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            selectedCityId = selectedCity.id();
        }

        if (selectedCityId == null || selectedCityId <= 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "لا يمكن إرسال الطلب قبل اختيار المدينة.",
                    "بيانات المدينة مطلوبة",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (categoryId <= 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "اختار قسم الصيانة أولًا."
            );
            return;
        }

        String street = address.getText().trim();

        RequestAddressDto requestAddress = new RequestAddressDto(
                street,
                building.getText().trim(),
                floor.getText().isBlank()
                        ? null
                        : floor.getText().trim(),
                null,
                selectedLat,
                selectedLng
        );

        CreateRepairRequestDto body = new CreateRepairRequestDto(
                selectedCityId,
                categoryId,
                description.getText().trim(),
                "طوارئ".equals(urgency),
                "طوارئ".equals(urgency)
                        ? Integer.valueOf(hazardIndex + 1)
                        : null,
                requestAddress
        );

        next.setEnabled(false);
        back.setEnabled(false);

        new SwingWorker<RepairRequestDetailsDto, Void>() {

            @Override
            protected RepairRequestDetailsDto doInBackground()
                    throws Exception {
                return requestActions.create(body);
            }

            @Override
            protected void done() {
                try {
                    RepairRequestDetailsDto created = get();

                    if (created == null) {
                        throw new IllegalStateException(
                                "السيرفر لم يُرجع تفاصيل الطلب."
                        );
                    }

                    success(created);

                } catch (Exception ex) {
                    next.setEnabled(true);
                    back.setEnabled(true);

                    Throwable cause = ex.getCause() == null
                            ? ex
                            : ex.getCause();

                    sal7ly.ui.components.AppDialog.showMessageDialog(
                            NewRequestPanel.this,
                            cause.getMessage() == null
                                    ? "تعذر إرسال الطلب."
                                    : cause.getMessage(),
                            "فشل إرسال الطلب",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void choosePhotos() {
        JFileChooser chooser = new JFileChooser();

        chooser.setMultiSelectionEnabled(true);

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Images",
                        "jpg",
                        "jpeg",
                        "png"
                )
        );

        if (chooser.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        for (File file : chooser.getSelectedFiles()) {
            if (!photos.contains(file)) {
                photos.add(file);
            }
        }

        render();
    }

    public long selectedCategoryId() {
        return categoryId;
    }

    public Long selectedCityId() {
        CityDto selected = (CityDto) cityPicker.getSelectedItem();

        if (selected != null) {
            return selected.id();
        }

        return cityId;
    }

    private void navigate(String section) {
        if (router != null) {
            router.onNavigate(section);
        }
    }

    // ============================================================
    // UI helpers
    // ============================================================

    private void refresh() {
        revalidate();
        repaint();
    }

    private static void place(
            JComponent parent,
            JComponent child,
            int x,
            int y,
            int w,
            int h
    ) {
        child.setBounds(
                Theme.px(x),
                Theme.px(y),
                Theme.px(w),
                Theme.px(h)
        );

        parent.add(child);
    }

    private static void text(
            JComponent parent,
            String value,
            Font font,
            Color color,
            int align,
            int x,
            int y,
            int w,
            int h
    ) {
        JLabel label = new JLabel(value, align);

        label.setFont(font);
        label.setForeground(color);

        place(parent, label, x, y, w, h);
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

            setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int arc = Theme.px(Theme.R_CHIP * 2);

            g2.setColor(
                    isSelected()
                            ? Theme.CHIP
                            : Theme.SURFACE
            );

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    arc,
                    arc
            );

            g2.setColor(
                    isSelected()
                            ? accent
                            : Theme.LINE
            );

            g2.drawRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    arc,
                    arc
            );

            g2.dispose();

            setForeground(
                    isSelected() || accent == Theme.EMERGENCY
                            ? accent
                            : Theme.INK
            );

            super.paintComponent(g);
        }
    }

    /**
     * Line icons drawn in code, using the order of categories from the API.
     */
    private record LineIcon(int type) implements Icon {

        @Override
        public int getIconWidth() {
            return Theme.px(24);
        }

        @Override
        public int getIconHeight() {
            return Theme.px(24);
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.translate(x, y);

            g2.scale(
                    Theme.scale() * 24 / 18,
                    Theme.scale() * 24 / 18
            );

            g2.setStroke(
                    new BasicStroke(
                            1.6f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            g2.setColor(Theme.INK);

            switch (type) {
                case 0 -> {
                    g2.drawLine(3, 15, 10, 8);
                    g2.drawArc(8, 2, 8, 8, 90, 270);
                }

                case 1 -> {
                    g2.drawRoundRect(8, 9, 7, 7, 3, 3);
                    g2.drawArc(2, 2, 8, 8, 0, 270);
                    g2.drawLine(15, 11, 17, 11);
                    g2.drawLine(15, 14, 17, 14);
                }

                case 2 -> {
                    g2.drawRoundRect(3, 1, 12, 16, 3, 3);
                    g2.drawOval(6, 7, 6, 6);
                    g2.drawLine(6, 4, 7, 4);
                }

                case 3 -> {
                    for (int a = 0; a < 180; a += 45) {
                        double r = Math.toRadians(a);
                        double dx = 8 * Math.cos(r);
                        double dy = 8 * Math.sin(r);

                        g2.draw(
                                new Line2D.Double(
                                        9 - dx,
                                        9 - dy,
                                        9 + dx,
                                        9 + dy
                                )
                        );
                    }
                }

                case 4 -> {
                    g2.rotate(Math.PI / 4, 9, 9);
                    g2.drawRect(6, 0, 6, 18);
                    g2.drawLine(6, 6, 9, 6);
                    g2.drawLine(6, 12, 9, 12);
                }

                case 5 -> {
                    g2.drawRoundRect(3, 8, 12, 9, 3, 3);
                    g2.drawArc(5, 1, 8, 10, 0, 180);
                    g2.drawLine(9, 11, 9, 13);
                }

                case 6 -> {
                    g2.drawRoundRect(3, 2, 12, 6, 2, 2);
                    g2.drawLine(3, 11, 15, 11);
                    g2.drawLine(9, 11, 9, 17);
                }

                default -> {
                    g2.drawRect(2, 2, 14, 14);
                    g2.drawLine(9, 2, 9, 16);
                    g2.drawLine(2, 2, 9, 12);
                    g2.drawLine(16, 2, 9, 12);
                }
            }

            g2.dispose();
        }
    }

    // ============================================================
    // Map picker
    // ===========================================================


    /**
     * Interactive OpenStreetMap tile picker used by technician coverage settings.
     * Clicking or dragging on the map moves the selected coverage point.
     */

    /**
     * Interactive OpenStreetMap tile picker used by technician coverage settings.
     * Clicking or dragging on the map moves the selected coverage point.
     */
    public final class MapPicker extends JPanel {

        @FunctionalInterface
        public interface Listener {
            void onChange(double latitude, double longitude, int zoom);
        }

        private static final int TILE_SIZE = 256;
        private static final double MAX_MERCATOR_LAT = 85.05112878;
        private static final Map<String, Image> TILE_CACHE = new ConcurrentHashMap<>();
        private static final Set<String> IN_FLIGHT = ConcurrentHashMap.newKeySet();
        private static final HttpClient HTTP = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        private double centerLatitude;
        private double centerLongitude;
        private double latitude;
        private double longitude;
        private int zoom;
        private final Listener listener;

        public MapPicker(double latitude, double longitude, int zoom, Listener listener) {
            this.listener = listener;
            this.zoom = clamp(zoom, 4, 18);
            setLocation(latitude, longitude, this.zoom);

            setLayout(null);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            JButton zoomIn = zoomButton("+");
            zoomIn.setBounds(Theme.px(12), Theme.px(12), Theme.px(30), Theme.px(30));
            zoomIn.addActionListener(e -> changeZoom(this.zoom + 1));
            add(zoomIn);

            JButton zoomOut = zoomButton("−");
            zoomOut.setBounds(Theme.px(12), Theme.px(48), Theme.px(30), Theme.px(30));
            zoomOut.addActionListener(e -> changeZoom(this.zoom - 1));
            add(zoomOut);

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isMapArea(e)) movePinTo(e.getX(), e.getY());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (isMapArea(e)) movePinTo(e.getX(), e.getY());
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        public double latitude() {
            return latitude;
        }

        public double longitude() {
            return longitude;
        }

        public int zoom() {
            return zoom;
        }

        /** Re-centres the map and moves the pin to the supplied coordinates. */
        public void setLocation(double latitude, double longitude, int zoom) {
            this.latitude = clamp(latitude, -90.0, 90.0);
            this.longitude = clamp(longitude, -180.0, 180.0);
            this.zoom = clamp(zoom, 4, 18);
            this.centerLatitude = clamp(this.latitude, -MAX_MERCATOR_LAT, MAX_MERCATOR_LAT);
            this.centerLongitude = this.longitude;
            repaint();
            notifyChange();
        }

        private boolean isMapArea(MouseEvent e) {
            return e.getX() > Theme.px(52) || e.getY() > Theme.px(86);
        }

        private JButton zoomButton(String caption) {
            JButton button = new JButton(caption);
            button.setFont(Theme.bold(15));
            button.setForeground(Theme.INK);
            button.setBackground(Theme.SURFACE);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createLineBorder(Theme.LINE));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return button;
        }

        private void changeZoom(int nextZoom) {
            int next = clamp(nextZoom, 4, 18);
            if (next == zoom) return;
            zoom = next;
            centerLatitude = clamp(latitude, -MAX_MERCATOR_LAT, MAX_MERCATOR_LAT);
            centerLongitude = longitude;
            notifyChange();
            repaint();
        }

        private void movePinTo(int px, int py) {
            int width = Math.max(1, getWidth());
            int height = Math.max(1, getHeight());
            int x = clamp(px, 0, width);
            int y = clamp(py, 0, height);

            double centerX = longitudeToWorldX(centerLongitude, zoom);
            double centerY = latitudeToWorldY(centerLatitude, zoom);
            double worldX = centerX + (x - width / 2.0);
            double worldY = centerY + (y - height / 2.0);

            longitude = clamp(worldXToLongitude(worldX, zoom), -180.0, 180.0);
            latitude = clamp(worldYToLatitude(worldY, zoom), -MAX_MERCATOR_LAT, MAX_MERCATOR_LAT);
            notifyChange();
            repaint();
        }

        private void notifyChange() {
            if (listener != null) listener.onChange(latitude, longitude, zoom);
        }

        private static double longitudeToWorldX(double longitude, int zoom) {
            return (longitude + 180.0) / 360.0 * TILE_SIZE * (1L << zoom);
        }

        private static double latitudeToWorldY(double latitude, int zoom) {
            double lat = Math.toRadians(clamp(latitude, -MAX_MERCATOR_LAT, MAX_MERCATOR_LAT));
            double sin = Math.sin(lat);
            double y = 0.5 - Math.log((1.0 + sin) / (1.0 - sin)) / (4.0 * Math.PI);
            return y * TILE_SIZE * (1L << zoom);
        }

        private static double worldXToLongitude(double worldX, int zoom) {
            return worldX / (TILE_SIZE * (double) (1L << zoom)) * 360.0 - 180.0;
        }

        private static double worldYToLatitude(double worldY, int zoom) {
            double n = Math.PI - 2.0 * Math.PI * worldY / (TILE_SIZE * (double) (1L << zoom));
            return Math.toDegrees(Math.atan(Math.sinh(n)));
        }

        private void fetchTile(int z, int x, int y) {
            int tileCount = 1 << z;
            if (y < 0 || y >= tileCount) return;
            int wrappedX = ((x % tileCount) + tileCount) % tileCount;
            String key = z + "/" + wrappedX + "/" + y;
            if (TILE_CACHE.containsKey(key) || !IN_FLIGHT.add(key)) return;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://tile.openstreetmap.org/" + key + ".png"))
                    .header("User-Agent", "Salla7lyDesktop/1.0 (technician coverage map)")
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray())
                    .thenAccept(response -> {
                        IN_FLIGHT.remove(key);
                        if (response.statusCode() == 200) {
                            Image tile = new ImageIcon(response.body()).getImage();
                            TILE_CACHE.put(key, tile);
                            SwingUtilities.invokeLater(this::repaint);
                        }
                    })
                    .exceptionally(error -> {
                        IN_FLIGHT.remove(key);
                        return null;
                    });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int arc = Theme.px(Theme.R_CTRL);
            Shape clip = new RoundRectangle2D.Float(0, 0, width, height, arc, arc);
            g.setClip(clip);
            g.setColor(new Color(0xEAF1F8));
            g.fillRect(0, 0, width, height);

            double centerX = longitudeToWorldX(centerLongitude, zoom);
            double centerY = latitudeToWorldY(centerLatitude, zoom);
            double topLeftX = centerX - width / 2.0;
            double topLeftY = centerY - height / 2.0;

            int minTileX = (int) Math.floor(topLeftX / TILE_SIZE);
            int maxTileX = (int) Math.floor((topLeftX + width) / TILE_SIZE);
            int minTileY = (int) Math.floor(topLeftY / TILE_SIZE);
            int maxTileY = (int) Math.floor((topLeftY + height) / TILE_SIZE);
            boolean anyTile = false;

            for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
                for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                    int tileCount = 1 << zoom;
                    if (tileY < 0 || tileY >= tileCount) continue;
                    int wrappedX = ((tileX % tileCount) + tileCount) % tileCount;
                    String key = zoom + "/" + wrappedX + "/" + tileY;
                    Image tile = TILE_CACHE.get(key);
                    int drawX = (int) Math.round(tileX * (double) TILE_SIZE - topLeftX);
                    int drawY = (int) Math.round(tileY * (double) TILE_SIZE - topLeftY);

                    if (tile != null) {
                        g.drawImage(tile, drawX, drawY, TILE_SIZE, TILE_SIZE, null);
                        anyTile = true;
                    } else {
                        fetchTile(zoom, tileX, tileY);
                    }
                }
            }

            if (!anyTile) {
                g.setColor(new Color(0xDCE6F2));
                for (int x = 0; x < width; x += Theme.px(44)) g.drawLine(x, 0, x, height);
                for (int y = 0; y < height; y += Theme.px(44)) g.drawLine(0, y, width, y);
            }

            int pinX = (int) Math.round(longitudeToWorldX(longitude, zoom) - topLeftX);
            int pinY = (int) Math.round(latitudeToWorldY(latitude, zoom) - topLeftY);
            g.setColor(new Color(0, 0, 0, 55));
            g.fillOval(pinX - Theme.px(8), pinY - Theme.px(2), Theme.px(16), Theme.px(6));

            g.setColor(Theme.NAVY);
            int pinSize = Theme.px(22);
            g.fillOval(pinX - pinSize / 2, pinY - Theme.px(28), pinSize, pinSize);
            int[] xs = {pinX - Theme.px(8), pinX + Theme.px(8), pinX};
            int[] ys = {pinY - Theme.px(12), pinY - Theme.px(12), pinY};
            g.fillPolygon(xs, ys, 3);
            g.setColor(Color.WHITE);
            g.fillOval(pinX - Theme.px(4), pinY - Theme.px(21), Theme.px(8), Theme.px(8));

            String coordinates = String.format(Locale.US, "%.5f, %.5f  ·  اسحب الدبوس لتحديد الموقع", latitude, longitude);
            g.setFont(Theme.medium(11));
            int labelWidth = g.getFontMetrics().stringWidth(coordinates) + Theme.px(20);
            int labelHeight = Theme.px(25);
            int labelX = Math.max(Theme.px(54), (width - labelWidth) / 2);
            int labelY = height - labelHeight - Theme.px(8);
            g.setColor(new Color(255, 255, 255, 235));
            g.fillRoundRect(labelX, labelY, labelWidth, labelHeight, labelHeight, labelHeight);
            g.setColor(Theme.NAVY);
            g.drawString(coordinates, labelX + Theme.px(10), labelY + (labelHeight + g.getFontMetrics().getAscent()) / 2 - Theme.px(2));

            String attribution = "© OpenStreetMap contributors";
            g.setFont(Theme.regular(9));
            int attributionWidth = g.getFontMetrics().stringWidth(attribution) + Theme.px(8);
            g.setColor(new Color(255, 255, 255, 220));
            g.fillRect(width - attributionWidth - Theme.px(4), height - Theme.px(17), attributionWidth, Theme.px(14));
            g.setColor(new Color(50, 70, 90));
            g.drawString(attribution, width - attributionWidth, height - Theme.px(6));

            g.setClip(null);
            g.setColor(Theme.LINE);
            g.setStroke(new BasicStroke(Math.max(1f, Theme.fx(1))));
            g.drawRoundRect(0, 0, width - 1, height - 1, arc, arc);
            g.dispose();
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    public static void main(String[] args) {
        Theme.load();

        Rectangle screen = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        Theme.setScale(
                Math.min(
                        1.0,
                        Math.min(
                                (screen.width - 20)
                                        / (double) Theme.WIDTH,
                                (screen.height - 50)
                                        / (double) Theme.HEIGHT
                        )
                )
        );

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("صلحلي");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            frame.setContentPane(new NewRequestPanel());

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
