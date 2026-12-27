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
    private final JTextField address = new JTextField();
    private final JTextField building = new JTextField();
    private final JTextField floor = new JTextField();
    private final List<CategoryDto> categories;
    private final CatalogActions catalogActions;
    private final Long cityId;
    private final RequestActions requestActions;
    private List<ServiceDto> services = List.of();
    private ServiceDto selectedService;
    private long categoryId = -1;
    private String category = "", urgency = "عادي";