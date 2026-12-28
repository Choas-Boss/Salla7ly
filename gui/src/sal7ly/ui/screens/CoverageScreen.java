package sal7ly.ui.screens;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Image;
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


import sal7ly.api.ApiClient;
import sal7ly.model.Models.CategoryDto;
import sal7ly.model.Models.CityDto;
import sal7ly.model.Models.TechnicianProfile;
import sal7ly.model.Models.UpdateCoverageDto;
import sal7ly.model.Models.UpdateTechnicianProfileDto;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.AppDialog;
import sal7ly.ui.components.Card;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingWorker;
import javax.swing.event.ChangeListener;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Technician coverage step. It loads the saved categories/cities from the API,
 * displays a city selector above an interactive map, and persists the selected
 * point and radius through PUT /api/technician/coverage. The radius is saved as
 * data only; no radius circle is drawn over the map.
 */
public class CoverageScreen extends JPanel {

    public interface Actions {
        void next(List<String> specialties, boolean emergency, int km);
        void back();
    }

    private record InitialData(TechnicianProfile profile,
                               List<CategoryDto> categories,
                               List<CityDto> cities) {
    }

    private static final double DEFAULT_LATITUDE = 30.0444;
    private static final double DEFAULT_LONGITUDE = 31.2357;

    private final Actions actions;
    private final ApiClient api;
    private final JComboBox<CityDto> cityPicker = new JComboBox<>();
    private final JLabel loading = new JLabel("جاري تحميل بيانات التغطية...", JLabel.RIGHT);
    private final JLabel radiusValue = new JLabel("5 كم", JLabel.LEFT);
    private final JCheckBox emergency = new JCheckBox("استقبال طلبات الطوارئ");
    private final JSlider radius = new JSlider(2, 50, 5);
    private final MapPicker map = new MapPicker(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, 12,
            (latitude, longitude, zoom) -> { });

    private TechnicianProfile profile;
    private List<CategoryDto> categories = List.of();
    private List<CityDto> cities = List.of();
    private boolean loadingCities;

    public CoverageScreen(Actions actions) {
        this.actions = actions;
        this.api = new ApiClient(System.getProperty("sal7ly.api.baseUrl", "http://localhost:5159"));

        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("التخصصات ونطاق التغطية", 2, 5);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(label("التغطية", Theme.medium(12), Theme.INK, 1186, 101, 58, 18, JLabel.RIGHT));

        Card card = new Card();
        card.setBounds(Theme.px(300), Theme.px(258), Theme.px(840), Theme.px(440));
        add(card);

        card.add(label("مدينة مرجعية للخريطة", Theme.medium(14), Theme.INK,
                540, 16, 275, 24, JLabel.RIGHT));
        cityPicker.setFont(Theme.regular(13));
        cityPicker.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        cityPicker.setEnabled(false);
        cityPicker.setBounds(Theme.px(25), Theme.px(43), Theme.px(790), Theme.px(34));
        cityPicker.addActionListener(e -> onCityChanged());
        card.add(cityPicker);

        map.setBounds(Theme.px(25), Theme.px(88), Theme.px(790), Theme.px(225));
        card.add(map);

        card.add(label("نطاق التغطية", Theme.bold(15), Theme.INK,
                650, 325, 165, 24, JLabel.RIGHT));
        radiusValue.setFont(Theme.bold(18));
        radiusValue.setForeground(Theme.NAVY);
        radiusValue.setBounds(Theme.px(25), Theme.px(321), Theme.px(130), Theme.px(28));
        card.add(radiusValue);

        radius.setMinimum(2);
        radius.setMaximum(50);
        radius.setValue(5);
        radius.setOpaque(false);
        radius.setForeground(Theme.NAVY);
        radius.setMajorTickSpacing(10);
        radius.setMinorTickSpacing(5);
        radius.setPaintTicks(true);
        radius.setPaintLabels(true);
        radius.setBounds(Theme.px(25), Theme.px(355), Theme.px(790), Theme.px(48));
        radius.addChangeListener(e -> radiusValue.setText(radius.getValue() + " كم"));
        card.add(radius);

        emergency.setFont(Theme.regular(13));
        emergency.setOpaque(false);
        emergency.setForeground(Theme.INK);
        emergency.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        emergency.setBounds(Theme.px(25), Theme.px(405), Theme.px(260), Theme.px(28));
        card.add(emergency);

        loading.setFont(Theme.regular(11));
        loading.setForeground(Theme.MUTED);
        loading.setBounds(Theme.px(300), Theme.px(710), Theme.px(840), Theme.px(22));
        add(loading);

        FlatButton next = new FlatButton("حفظ وكمل", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(750), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> saveCoverage(next));
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(750), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        loadData();
    }

    private void loadData() {
        loadingCities = true;
        new SwingWorker<InitialData, Void>() {
            @Override
            protected InitialData doInBackground() {
                TechnicianProfile loadedProfile = api.getTechnicianProfile();
                List<CategoryDto> loadedCategories = api.getCategories();
                List<CityDto> loadedCities = api.getCities();
                return new InitialData(loadedProfile,
                        loadedCategories == null ? List.of() : loadedCategories,
                        loadedCities == null ? List.of() : loadedCities);
            }

            @Override
            protected void done() {
                loadingCities = false;
                try {
                    InitialData data = get();
                    profile = data.profile();
                    categories = data.categories();
                    cities = data.cities();
                    populateCities();
                    if (profile != null) {
                        emergency.setSelected(profile.acceptsEmergencies());
                        Integer savedRadius = profile.coverageRadiusKm();
                        if (savedRadius != null) radius.setValue(Math.max(2, Math.min(50, savedRadius)));
                    }
                    loading.setText(cities.isEmpty()
                            ? "لم يتم العثور على مدن؛ لا يمكن حفظ نطاق التغطية بدون مدينة."
                            : "حرّك الدبوس على الخريطة لتحديد مركز نطاق التغطية.");
                } catch (Exception ex) {
                    loading.setText("تعذر تحميل بيانات التغطية.");
                    AppDialog.showMessageDialog(CoverageScreen.this,
                            "تعذر تحميل بيانات التغطية: " + rootMessage(ex),
                            "خطأ في تحميل البيانات", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void populateCities() {
        cityPicker.removeAllItems();
        for (CityDto city : cities) cityPicker.addItem(city);
        cityPicker.setEnabled(!cities.isEmpty());

        CityDto preferred = null;
        if (profile != null && profile.cityIds() != null && !profile.cityIds().isEmpty()) {
            long preferredId = profile.cityIds().get(0);
            for (CityDto city : cities) {
                if (city.id() == preferredId) {
                    preferred = city;
                    break;
                }
            }
        }
        if (preferred == null && !cities.isEmpty()) preferred = cities.get(0);
        if (preferred != null) cityPicker.setSelectedItem(preferred);

        if (profile != null && profile.coverageLatitude() != null && profile.coverageLongitude() != null) {
            map.setLocation(profile.coverageLatitude(), profile.coverageLongitude(), 13);
        } else if (preferred != null && preferred.latitude() != null && preferred.longitude() != null) {
            map.setLocation(preferred.latitude(), preferred.longitude(), 13);
        }
    }

    private void onCityChanged() {
        CityDto selected = (CityDto) cityPicker.getSelectedItem();
        if (selected == null || selected.latitude() == null || selected.longitude() == null) return;
        map.setLocation(selected.latitude(), selected.longitude(), 13);
    }

    private void saveCoverage(FlatButton button) {
        if (profile == null) {
            AppDialog.showMessageDialog(this, "بيانات الفني لم يتم تحميلها بعد.");
            return;
        }
        List<Long> categoryIds = profile.categoryIds() == null ? List.of() : profile.categoryIds();
        CityDto selectedCity = (CityDto) cityPicker.getSelectedItem();
        List<Long> cityIds = selectedCity == null ? List.of() : List.of(selectedCity.id());
        if (categoryIds.isEmpty()) {
            AppDialog.showMessageDialog(this, "ارجع للملف الشخصي واختَر تخصصًا واحدًا على الأقل.");
            return;
        }
        if (cityPicker.getSelectedItem() == null || cityIds.isEmpty()) {
            AppDialog.showMessageDialog(this, "اختَر مدينة لعرض الخريطة.");
            return;
        }

        button.setEnabled(false);
        loading.setText("جاري حفظ موقع ونطاق التغطية...");
        double selectedLatitude = map.latitude();
        double selectedLongitude = map.longitude();
        int selectedRadius = radius.getValue();
        boolean acceptsEmergency = emergency.isSelected();

        new SwingWorker<TechnicianProfile, Void>() {
            @Override
            protected TechnicianProfile doInBackground() {
                api.updateTechnicianProfile(new UpdateTechnicianProfileDto(
                        profile.bio(), profile.yearsExperience(), acceptsEmergency));
                return api.updateTechnicianCoverage(new UpdateCoverageDto(
                        categoryIds, cityIds, selectedLatitude, selectedLongitude, selectedRadius));
            }

            @Override
            protected void done() {
                button.setEnabled(true);
                try {
                    TechnicianProfile updated = get();
                    loading.setText("تم حفظ موقع ونطاق التغطية بنجاح.");
                    List<String> specialties = selectedSpecialtyNames(categoryIds);
                    actions.next(specialties, acceptsEmergency, selectedRadius);
                } catch (Exception ex) {
                    loading.setText("تعذر حفظ بيانات التغطية.");
                    AppDialog.showMessageDialog(CoverageScreen.this,
                            "تعذر حفظ بيانات التغطية: " + rootMessage(ex),
                            "فشل الحفظ", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private List<String> selectedSpecialtyNames(List<Long> categoryIds) {
        List<String> names = new ArrayList<>();
        for (CategoryDto category : categories) {
            if (categoryIds.contains(category.id())) {
                String name = category.nameAr() == null || category.nameAr().isBlank()
                        ? category.nameEn() : category.nameAr();
                if (name != null && !name.isBlank()) names.add(name);
            }
        }
        return names;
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

    private static String rootMessage(Exception ex) {
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ui.roundRect(g, Theme.SURFACE, Theme.px(300), Theme.px(258),
                Theme.px(840), Theme.px(440), Theme.fx(12));
        Ui.roundBorder(g, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(300), Theme.px(258),
                Theme.px(840), Theme.px(440), Theme.fx(12));
        g.dispose();
    }

    // Self-contained interactive map implementation; no separate MapPicker.java needed.
    /**
     * Interactive OpenStreetMap tile picker used by technician coverage settings.
     * Clicking or dragging on the map moves the selected coverage point.
     */
    private static final class MapPicker extends JPanel {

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
}
