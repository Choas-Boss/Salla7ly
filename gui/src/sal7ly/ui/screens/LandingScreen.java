package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Logo;
import sal7ly.ui.components.Pill;
import sal7ly.ui.components.RoundPanel;
import sal7ly.model.Models.CategoryDto;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;

/**
 * "00 Shared entry": the public home page. One long page (1440 x 4646 design px) that the
 * caller puts inside a scroll pane. Everything is placed in design pixels like the other screens.
 * The screen only draws; every button reports through Actions.
 */
public class LandingScreen extends JPanel {

    public static final int HEIGHT = 4646;

    public interface Actions {
        void login();
        void postRequest();
        void joinAsTechnician();
        void emergency();
        void browseStore();
        void browseCategories();
        default void browseCategory(long categoryId) { browseCategories(); }
        void scrollTo(int designY);
    }

    private static final int L = 112, R = 1328, W = 1216;
    private static final Color BLUE = new Color(0x2E90FA);
    private static final Color GREEN = new Color(0x1F8A5B);

    /* section anchors (design y), used by the top bar links */
    private static final int Y_HOW = 653, Y_SPEC = 1085, Y_EMERGENCY = 1491, Y_STORE = 2380, Y_JOIN = 2733, Y_FAQ = 3557;

    private final Actions actions;
    private JPanel liveCategoriesPanel;
    private List<CategoryDto> liveCategories = List.of();

    public LandingScreen(Actions actions) {
        this.actions = actions;
        setLayout(null);
        setOpaque(false);
        nav();
        hero();
        strip();
        how();
        specialties();
        emergency();
        help();
        store();
        join();
        testimonials();
        faq();
        cta();
        footer();
    }

    /* ---------------- sections ---------------- */

    private void nav() {
        Logo logo = new Logo();
        logo.setBounds(Theme.px(1253), Theme.px(24), Theme.px(75), Theme.px(24));
        add(logo);

        link("إزاي بيشتغل", 926, 100, Y_HOW, false);
        link("الأقسام", 861, 66, Y_SPEC, false);
        link("الطوارئ", 790, 70, Y_EMERGENCY, true);
        link("المتجر", 722, 62, Y_STORE, false);
        link("للفنيين", 652, 66, Y_JOIN, false);
        link("الأسئلة الشائعة", 540, 106, Y_FAQ, false);

        btn(this, "انشر طلب صيانة", FlatButton.Variant.PRIMARY, 14, 112, 16, 140, 42, new Runnable() { public void run() { actions.postRequest(); } });
        btn(this, "تسجيل الدخول", FlatButton.Variant.SECONDARY, 14, 266, 16, 116, 42, new Runnable() { public void run() { actions.login(); } });
    }

    private void link(String text, int x, int w, final int targetY, boolean red) {
        FlatButton b = new FlatButton(text, FlatButton.Variant.GHOST, 8, 14);
        b.setForeground(red ? Theme.EMERGENCY : Theme.MUTED);
        b.setBounds(Theme.px(x), Theme.px(20), Theme.px(w), Theme.px(34));
        b.addActionListener(e -> actions.scrollTo(targetY));
        add(b);
    }

    private void hero() {
        Pill pill = new Pill("فنيين موثّقين في القاهرة والجيزة والدلتا", Theme.CHIP, Theme.NAVY, 14f, 12f, false);
        pill.setHorizontalAlignment(JLabel.CENTER);
        pill.setBounds(Theme.px(1088), Theme.px(155), Theme.px(240), Theme.px(28));
        add(pill);

        lab(this, "حاجة باظت في البيت؟ صلحها النهاردة", Theme.bold(38), Theme.INK, 608, 204, 720, 56, JLabel.RIGHT);
        lab(this, "مع فني مضمون", Theme.bold(38), Theme.INK, 608, 262, 720, 56, JLabel.RIGHT);
        para(this, "صوّر العطل في دقيقة، واستلم عروض أسعار واضحة بالمصنعية وقطع الغيار من فنيين قريبين منك، واختار الأنسب ليك.",
                Theme.regular(16), Theme.MUTED, 763, 345, 565, 56);

        btn(this, "انشر طلب صيانة", FlatButton.Variant.PRIMARY, 15, 1144, 420, 184, 48, new Runnable() { public void run() { actions.postRequest(); } });
        btn(this, "سجّل كفني", FlatButton.Variant.SECONDARY, 15, 1008, 420, 124, 48, new Runnable() { public void run() { actions.joinAsTechnician(); } });

        // sample request card
        RoundPanel card = box(this, 112, 140, 486, 357, Theme.SURFACE, Theme.LINE, 16);
        lab(card, "مثال توضيحي · وليس طلبًا من قاعدة البيانات", Theme.regular(12), Theme.MUTED, 24, 24, 438, 18, JLabel.RIGHT);
        lab(card, "تسريب مياه تحت حوض المطبخ", Theme.bold(18), Theme.INK, 24, 46, 438, 26, JLabel.RIGHT);
        Pill count = new Pill("مثال", Theme.CHIP, Theme.NAVY, 13f, 12f, false);
        count.setHorizontalAlignment(JLabel.CENTER);
        count.setBounds(Theme.px(24), Theme.px(34), Theme.px(66), Theme.px(26));
        card.add(count);
        offerRow(card, 95, "م. أحمد عبد الرحمن", "4.9 ★ · الوصول بعد ساعة · شامل الخرطوم", "280 ج.م", true);
        offerRow(card, 178, "أ. محمد السيد", "4.7 ★ · الوصول بعد 3 ساعات · مصنعية فقط", "250 ج.م", false);
        offerRow(card, 260, "م. كريم حسن", "4.8 ★ · بكرة الصبح · ضمان 3 شهور", "500 ج.م", false);
    }

    private void offerRow(RoundPanel card, int y, String name, String meta, String price, boolean best) {
        RoundPanel row = best ? box(card, 24, y, 438, 75, Theme.CHIP, Theme.NAVY, 10)
                : box(card, 24, y, 438, 75, Theme.SURFACE, Theme.LINE, 10);
        lab(row, name, Theme.bold(14), Theme.INK, 14, 12, 390, 22, JLabel.RIGHT);
        lab(row, meta, Theme.regular(12), Theme.MUTED, 14, 40, 410, 18, JLabel.RIGHT);
        lab(row, price, Theme.bold(20), Theme.INK, 16, 20, 130, 32, JLabel.LEFT);
        if (best) {
            Dot dot = new Dot(BLUE);
            dot.setBounds(Theme.px(412), Theme.px(17), Theme.px(12), Theme.px(12));
            row.add(dot);
        }
    }

    private void strip() {
        String[][] items = {
                {"فنيين موثّقين", "مراجعة بالبطاقة والشهادات", "SHIELD"},
                {"تقييمات حقيقية", "من شغل اتنفذ واتأكد بالفعل", "STAR"},
                {"استجابة طوارئ", "أقرب فني متاح في حالات الخطر", "BOLT"},
                {"تغطية واسعة", "مدينة السادات، شبين الكوم، طنطا، القاهرة الجديدة", "PIN"}};
        for (int i = 0; i < 4; i++) {
            int right = R - i * 304;
            IconChip chip = new IconChip(items[i][2], i == 2);
            chip.setBounds(Theme.px(right - 40), Theme.px(558 + 27), Theme.px(40), Theme.px(40));
            add(chip);
            lab(this, items[i][0], Theme.bold(15), Theme.INK, right - 52 - 244, 558 + 24, 244, 22, JLabel.RIGHT);
            para(this, items[i][1], Theme.regular(11), Theme.MUTED, right - 52 - 244, 558 + 48, 244, 34);
        }
    }

    private void how() {
        heading("إزاي صلحلي بيشتغل؟", "ثلاث خطوات بسيطة من ساعة ما العطل يحصل لحد ما الشغل يخلص.", 724);
        String[][] steps = {
                {"1", "صوّر العطل وابعت طلبك", "ارفع صورة قريبة وصورة بعيدة للمشكلة، وحدد منطقتك والوقت اللي يناسبك."},
                {"2", "قارن العروض بالأسعار والمواعيد", "هتوصلك عروض مفصّلة فيها سعر المصنعية، قطع الغيار، الضمان، ووقت الوصول."},
                {"3", "اختار الفني وقيّم الشغل", "تابع الفني في طريقه ليك، وادفع كاش بعد ما الشغل يخلص، واكتب تقييمك."}};
        for (int i = 0; i < 3; i++) {
            RoundPanel c = box(this, 939 - i * 413, 831, 389, 193, Theme.SURFACE, Theme.LINE, 12);
            NumCircle n = new NumCircle(steps[i][0]);
            n.setBounds(Theme.px(329), Theme.px(24), Theme.px(36), Theme.px(36));
            c.add(n);
            lab(c, steps[i][1], Theme.bold(18), Theme.INK, 24, 80, 341, 26, JLabel.RIGHT);
            para(c, steps[i][2], Theme.regular(13), Theme.MUTED, 24, 114, 341, 60);
        }
    }

    private void specialties() {
        heading("كل تخصصات الصيانة المنزلية", "اختار القسم اللي محتاجه وهنوصلك بأقرب فني متخصص.", 1156);
        FlatButton all = new FlatButton("عرض كل الأقسام ‹", FlatButton.Variant.GHOST, 8, 13);
        all.setForeground(Theme.NAVY);
        all.setHorizontalAlignment(JLabel.LEFT);
        all.setBounds(Theme.px(112), Theme.px(1200), Theme.px(300), Theme.px(32));
        all.addActionListener(e -> actions.browseCategories());
        add(all);

        liveCategoriesPanel = new JPanel(null);
        liveCategoriesPanel.setOpaque(false);
        liveCategoriesPanel.setBounds(Theme.px(98), Theme.px(1260), Theme.px(1230), Theme.px(170));
        add(liveCategoriesPanel);
        renderLiveCategories();
    }

    /** Replaces the landing-page examples with categories returned by the API. */
    public void setCategories(List<CategoryDto> categories) {
        liveCategories = categories == null ? List.of() : List.copyOf(categories);
        renderLiveCategories();
    }

    private void renderLiveCategories() {
        if (liveCategoriesPanel == null) return;
        liveCategoriesPanel.removeAll();

        if (liveCategories.isEmpty()) {
            JLabel empty = new JLabel("سجّل الدخول لعرض الأقسام المتاحة من السيرفر.", JLabel.CENTER);
            empty.setFont(Theme.regular(14));
            empty.setForeground(Theme.MUTED);
            empty.setBounds(Theme.px(0), Theme.px(24), Theme.px(1216), Theme.px(40));
            liveCategoriesPanel.add(empty);
        } else {
            int count = Math.min(liveCategories.size(), 10);
            for (int i = 0; i < count; i++) {
                CategoryDto item = liveCategories.get(i);
                String name = item.nameAr() == null || item.nameAr().isBlank()
                        ? (item.nameEn() == null ? "قسم " + item.id() : item.nameEn())
                        : item.nameAr();
                int col = i % 5;
                int row = i / 5;
                RoundPanel tile = new RoundPanel(Theme.SURFACE, Theme.LINE, 12);
                tile.setBounds(Theme.px(1098 - col * 246), Theme.px(row * 78), Theme.px(230), Theme.px(68));
                IconChip chip = new IconChip("DOT", false);
                chip.setBounds(Theme.px(180), Theme.px(16), Theme.px(36), Theme.px(36));
                tile.add(chip);
                JLabel title = new JLabel(name, JLabel.RIGHT);
                title.setFont(Theme.bold(15));
                title.setForeground(Theme.INK);
                title.setBounds(Theme.px(12), Theme.px(20), Theme.px(156), Theme.px(26));
                tile.add(title);
                tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                tile.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                        actions.browseCategory(item.id());
                    }
                });
                liveCategoriesPanel.add(tile);
            }
        }

        liveCategoriesPanel.revalidate();
        liveCategoriesPanel.repaint();
    }

    private void emergency() {
        RoundPanel b = box(this, 112, 1558, 1216, 269, Theme.EMERGENCY_BG, Theme.EMERGENCY, 16);
        Pill p = new Pill("مسار الطوارئ الفوري", Theme.EMERGENCY, Color.WHITE, 13f, 12f, true);
        p.setBounds(Theme.px(1014), Theme.px(24), Theme.px(170), Theme.px(26));
        b.add(p);
        lab(b, "في تسريب مياه بيغرق الشقة أو ماس كهربائي؟", Theme.bold(36), Theme.EMERGENCY, 32, 62, 1152, 50, JLabel.RIGHT);
        para(b, "طلبات الطوارئ بتتعلّم بالأحمر وبتظهر في أول قايمة الفنيين القريبين منك عشان يوصلك أقرب فني متاح بدون انتظار مواعيد.",
                Theme.regular(16), Theme.INK, 424, 124, 760, 56);
        para(b, "تنبيه سلامة: لو فيه خطر مباشر على حياتك أو تسريب غاز شديد، اتصل بالطوارئ الأول (122 النجدة · 123 الإسعاف · 180 الحماية المدنية · 129 الغاز).",
                Theme.bold(12), Theme.EMERGENCY, 330, 196, 854, 44);
        btn(b, "اطلب فني طوارئ دلوقتي", FlatButton.Variant.DANGER, 15, 34, 109, 233, 48, new Runnable() { public void run() { actions.emergency(); } });
    }

    private void help() {
        heading("مش عارف توصف العطل؟ سيبنا نساعدك", "صوّر الجهاز أو جاوب على أسئلة سريعة، وإحنا نحوّلها لوصف دقيق يفهمه الفني من أول نظرة.", 1962);
        RoundPanel ai = box(this, 732, 2072, 596, 242, Theme.SURFACE, Theme.LINE, 12);
        lab(ai, "تحليل الصور بالذكاء الاصطناعي", Theme.bold(20), Theme.INK, 24, 26, 548, 28, JLabel.RIGHT);
        Pill tag = new Pill("احتمال كبير", Theme.CHIP, Theme.NAVY, 12f, 11f, false);
        tag.setHorizontalAlignment(JLabel.CENTER);
        tag.setBounds(Theme.px(24), Theme.px(28), Theme.px(86), Theme.px(24));
        ai.add(tag);
        para(ai, "ارفع صورة العطل، والنظام يقترح عليك الأعطال المحتملة عشان تأكدها أو تعدلها بضغطة واحدة.",
                Theme.regular(13), Theme.MUTED, 24, 64, 548, 40);
        RoundPanel r1 = box(ai, 24, 128, 548, 86, Theme.PAGE, Theme.LINE, 10);
        lab(r1, "تلف أو فك في خرطوم الصرف", Theme.bold(13), Theme.INK, 16, 16, 516, 20, JLabel.RIGHT);
        lab(r1, "يظهر تجمع مياه أسفل الوصلة المرنة تحت الحوض.", Theme.regular(12), Theme.MUTED, 16, 46, 516, 20, JLabel.RIGHT);

        RoundPanel q = box(this, 112, 2072, 596, 242, Theme.SURFACE, Theme.LINE, 12);
        lab(q, "الفحص الموجه للجهاز", Theme.bold(20), Theme.INK, 24, 26, 548, 28, JLabel.RIGHT);
        lab(q, "سؤال 3 من 5", Theme.regular(11), Theme.MUTED, 24, 32, 110, 18, JLabel.LEFT);
        para(q, "جاوب بـ «أيوه» أو «لا» على أسئلة بسيطة عن الغسالة أو التكييف أو السخان، والنتايج بتتضاف تلقائي للطلب.",
                Theme.regular(13), Theme.MUTED, 24, 64, 548, 40);
        RoundPanel r2 = box(q, 24, 128, 548, 86, Theme.PAGE, Theme.LINE, 10);
        lab(r2, "الغسالة بتعمل صوت غريب وقت العصر؟", Theme.bold(13), Theme.INK, 16, 10, 516, 20, JLabel.RIGHT);
        btn(r2, "أيوه", FlatButton.Variant.PRIMARY, 12, 468, 40, 64, 32, null);
        btn(r2, "لا", FlatButton.Variant.SECONDARY, 12, 404, 40, 56, 32, null);
        btn(r2, "مش متأكد", FlatButton.Variant.SECONDARY, 12, 312, 40, 84, 32, null);
    }

    private void store() {
        lab(this, "محتاج قطعة غيار أصلية؟ اطلبها من", Theme.bold(38), Theme.INK, 560, 2442, 768, 52, JLabel.RIGHT);
        lab(this, "المتجر", Theme.bold(38), Theme.INK, 560, 2493, 768, 52, JLabel.RIGHT);
        para(this, "لو العرض فيه قطعة غيار أو حابب تشتريها بنفسك، اطلبها بتوصيل لحد البيت أو استلمها من أقرب فرع في نفس اليوم بدون مصاريف شحن.",
                Theme.regular(14), Theme.MUTED, 760, 2558, 568, 52);
        btn(this, "تصفح متجر قطع الغيار", FlatButton.Variant.SECONDARY, 14, 1150, 2622, 178, 48, new Runnable() { public void run() { actions.browseStore(); } });

        partCard(379, "خرطوم صرف مطبخ من", "80 ج.م", "استلام من فرع مدينة السادات");
        partCard(112, "مكثّف تشغيل تكييف 35uF", "180 ج.م", "توصيل خلال يومين · الدفع عند الاستلام");
    }

    private void partCard(int x, String name, String price, String sub) {
        RoundPanel c = box(this, x, 2492, 254, 92, Theme.SURFACE, Theme.LINE, 12);
        lab(c, name, Theme.regular(12), Theme.MUTED, 12, 10, 230, 18, JLabel.RIGHT);
        lab(c, price, Theme.bold(22), Theme.INK, 12, 28, 230, 32, JLabel.RIGHT);
        lab(c, sub, Theme.regular(11), Theme.MUTED, 8, 64, 238, 18, JLabel.RIGHT);
    }

    private void join() {
        Pill pill = new Pill("للفنيين والصنايعية", Theme.CHIP, Theme.NAVY, 13f, 12f, false);
        pill.setHorizontalAlignment(JLabel.CENTER);
        pill.setBounds(Theme.px(1188), Theme.px(2796), Theme.px(140), Theme.px(26));
        add(pill);
        lab(this, "انضم كفني موثّق وزوّد شغلك في منطقتك", Theme.bold(34), Theme.INK, 628, 2840, 700, 50, JLabel.RIGHT);
        para(this, "استلم طلبات صيانة حقيقية من عملاء قريبين منك، ابعت عروضك بسرعة، وابني سمعتك بملف أعمال وتقييمات موثّقة.",
                Theme.regular(14), Theme.MUTED, 640, 2910, 688, 48);

        String[][] docs = {{"1. البطاقة الشخصية", "توثيق مختصر وآمن للهوية"},
                {"2. الشهادات", "إثبات المهنة والخبرة"},
                {"3. سابقة الأعمال", "صور شغلك اللي فات"}};
        for (int i = 0; i < 3; i++) {
            RoundPanel c = box(this, 1105 - i * 240, 2974, 223, 69, Theme.SURFACE, Theme.LINE, 10);
            lab(c, docs[i][0], Theme.bold(13), Theme.INK, 12, 12, 199, 20, JLabel.RIGHT);
            lab(c, docs[i][1], Theme.regular(11), Theme.MUTED, 12, 38, 199, 18, JLabel.RIGHT);
        }
        btn(this, "سجّل كفني دلوقتي", FlatButton.Variant.PRIMARY, 15, 1162, 3069, 166, 48, new Runnable() { public void run() { actions.joinAsTechnician(); } });

        RoundPanel perks = box(this, 112, 2866, 486, 177, Theme.SURFACE, Theme.LINE, 12);
        lab(perks, "هتستفيد إيه مع صلحلي؟", Theme.bold(18), Theme.INK, 24, 20, 438, 26, JLabel.RIGHT);
        String[] items = {"طلبات في نطاق الكيلومترات اللي تحدده", "تنبيهات فورية لطلبات الطوارئ القريبة", "عرض واضح للمصنعية وقطع الغيار بدون جدال"};
        for (int i = 0; i < 3; i++) {
            int y = 66 + i * 36;
            Check ck = new Check();
            ck.setBounds(Theme.px(438), Theme.px(y), Theme.px(22), Theme.px(22));
            perks.add(ck);
            lab(perks, items[i], Theme.regular(13), Theme.MUTED, 24, y, 404, 22, JLabel.RIGHT);
        }
    }

    private void testimonials() {
        lab(this, "عملاء جربوا صلحلي", Theme.bold(34), Theme.INK, L, 3254, W, 48, JLabel.RIGHT);
        String[][] t = {
                {"“المحبس انكسر والمياه كانت بتغرق المطبخ، عملت طلب طوارئ وفي أقل من نص ساعة الفني وصل وخلّص المشكلة.”", "سارة محمود · مدينة السادات"},
                {"“أحسن حاجة إني شفت سعر المصنعية وسعر قطعة الغيار قبل ما أوافق، مفيش مفاجآت في الحساب بعد ما يخلص.”", "أحمد نبيل · شبين الكوم"},
                {"“الأسئلة السريعة ساعدتني أشرح عطل الغسالة صح، والفني جه معاه الطلمبة المناسبة من أول زيارة.”", "منى طارق · القاهرة الجديدة"}};
        for (int i = 0; i < 3; i++) {
            RoundPanel c = box(this, 939 - i * 413, 3322, 389, 166, Theme.SURFACE, Theme.LINE, 12);
            Stars s = new Stars();
            s.setBounds(Theme.px(389 - 24 - 90), Theme.px(20), Theme.px(90), Theme.px(16));
            c.add(s);
            para(c, t[i][0], Theme.regular(13), Theme.INK, 24, 48, 341, 70);
            lab(c, t[i][1], Theme.regular(12), Theme.MUTED, 24, 130, 341, 20, JLabel.RIGHT);
        }
    }

    private void faq() {
        lab(this, "أسئلة بتتكرر كتير", Theme.bold(34), Theme.INK, L, 3622, W, 48, JLabel.RIGHT);
        String[][] q = {
                {"الأسعار بتتحدد إزاي؟", "الفنيين القريبين بيشوفوا صور العطل والوصف وبيبعتوا عروض أسعار مفصّلة فيها المصنعية وقطع الغيار، وإنت بتختار العرض الأنسب ليك."},
                {"إيه اللي يحصل لو الفني مجاش في ميعاده؟", "تقدر تلغي الحجز مجانًا وتختار عرض تاني من الفنيين اللي ردوا على نفس الطلب أو تبعت طلب جديد بضغطة."},
                {"الدفع بيكون إزاي؟", "الدفع نقدًا (كاش) للفني مباشرة بعد ما الشغل يخلص وتتأكد إنه تمام، وكمان طلبات المتجر دفع عند الاستلام."},
                {"لو الفني احتاج يغير قطعة غيار زيادة وهو شغال؟", "هيبعتلك طلب موافقة بسعر القطعة جوا الحجز، ومش بتتضاف على الإجمالي إلا لو وافقت عليها الأول."},
                {"إزاي بتتأكدوا إن الفنيين موثوقين؟", "كل فني بيقدم البطاقة الشخصية، إثبات المهنة، وسابقة أعماله، ومش بيقدر يبعت عروض إلا بعد مراجعة وتوثيق حسابه."},
                {"هل العنوان الكامل بيظهر لأي حد؟", "لأ. في البداية بيظهر اسم المنطقة فقط، العنوان الكامل ورقم الشقة بيظهروا للفني اللي قبلت عرضه بس."}};
        for (int i = 0; i < 6; i++) {
            int row = i / 2, col = i % 2;
            RoundPanel c = box(this, col == 0 ? 732 : 112, 3703 + row * 141, 596, 125, Theme.SURFACE, Theme.LINE, 12);
            lab(c, q[i][0], Theme.bold(16), Theme.INK, 24, 20, 548, 24, JLabel.RIGHT);
            para(c, q[i][1], Theme.regular(13), Theme.MUTED, 24, 52, 548, 60);
        }
    }

    private void cta() {
        lab(this, "عندك حاجة محتاجة تصليح دلوقتي؟", Theme.bold(38), Color.WHITE, 0, 4262, 1440, 52, JLabel.CENTER);
        lab(this, "انشر طلبك في دقيقة مجانًا، واستقبل عروض فنيين موثّقين في منطقتك.", Theme.regular(16), new Color(0xE6EDF7), 0, 4324, 1440, 24, JLabel.CENTER);
        btn(this, "انضم كفني", FlatButton.Variant.SECONDARY, 15, 572, 4382, 120, 44, new Runnable() { public void run() { actions.joinAsTechnician(); } });
        btn(this, "انشر طلب صيانة", FlatButton.Variant.SECONDARY, 15, 708, 4382, 160, 44, new Runnable() { public void run() { actions.postRequest(); } });
    }

    private void footer() {
        Logo logo = new Logo();
        logo.setBounds(Theme.px(1253), Theme.px(4506), Theme.px(75), Theme.px(24));
        add(logo);
        para(this, "سوق خدمات الصيانة المنزلية وقطع الغيار الموثّق في مصر.", Theme.regular(13), Theme.MUTED, 1046, 4540, 282, 44);
        column(940, "الروابط", new String[]{"إزاي بيشتغل", "أقسام الصيانة", "متجر قطع الغيار", "سجل كفني"});
        column(640, "تواصل معنا", new String[]{"support@sal7ly.eg", "19842", "مدينة السادات، المنوفية"});
        column(340, "القانونية", new String[]{"شروط الاستخدام", "سياسة الخصوصية", "سياسة الإلغاء"});
    }

    private void column(int right, String title, String[] items) {
        lab(this, title, Theme.bold(13), Theme.INK, right - 240, 4504, 240, 20, JLabel.RIGHT);
        for (int i = 0; i < items.length; i++) {
            lab(this, items[i], Theme.regular(12), Theme.MUTED, right - 240, 4536 + i * 24, 240, 18, JLabel.RIGHT);
        }
    }

    private void heading(String title, String sub, int y) {
        lab(this, title, Theme.bold(32), Theme.INK, L, y, W, 44, JLabel.RIGHT);
        lab(this, sub, Theme.regular(15), Theme.MUTED, L, y + 50, W, 24, JLabel.RIGHT);
    }

    /* ---------------- backgrounds ---------------- */

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, getWidth(), getHeight());
        band(g, Y_HOW, Y_SPEC, Theme.PAGE);
        band(g, 1896, Y_STORE, Theme.PAGE);
        band(g, Y_JOIN, 3179, Theme.PAGE);
        band(g, Y_FAQ, 4186, Theme.PAGE);
        band(g, 4186, 4470, Theme.NAVY);
        g.setColor(Theme.LINE);
        for (int y : new int[]{73, 558, 653, 4470}) {
            g.fillRect(0, Theme.px(y), getWidth(), Math.max(1, Theme.px(1)));
        }
    }

    private void band(Graphics g, int y0, int y1, Color c) {
        g.setColor(c);
        g.fillRect(0, Theme.px(y0), getWidth(), Theme.px(y1) - Theme.px(y0));
    }

    /* ---------------- builders ---------------- */

    private static JLabel lab(JComponent parent, String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        l.setHorizontalAlignment(align);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(l);
        return l;
    }

    private static JTextArea para(JComponent parent, String text, Font f, Color c, int x, int y, int w, int h) {
        JTextArea a = new JTextArea(text);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        a.setOpaque(false);
        a.setBorder(null);
        a.setFont(f);
        a.setForeground(c);
        a.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        a.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(a);
        return a;
    }

    private static RoundPanel box(JComponent parent, int x, int y, int w, int h, Color fill, Color border, float radius) {
        RoundPanel p = new RoundPanel(fill, border, radius);
        p.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        parent.add(p);
        return p;
    }

    private static FlatButton btn(JComponent parent, String text, FlatButton.Variant v, float fs,
                                  int x, int y, int w, int h, final Runnable action) {
        FlatButton b = new FlatButton(text, v, Theme.R_CTRL, fs);
        b.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        if (action != null) b.addActionListener(e -> action.run());
        parent.add(b);
        return b;
    }

    /* ---------------- small drawn widgets ---------------- */

    private static class Dot extends JComponent {
        private final Color color;
        Dot(Color c) { color = c; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
            g2.dispose();
        }
    }

    private static class NumCircle extends JLabel {
        NumCircle(String n) {
            super(n, JLabel.CENTER);
            setFont(Theme.bold(15));
            setForeground(Color.WHITE);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.NAVY);
            g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class Stars extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BLUE);
            float cell = getWidth() / 5f;
            for (int i = 0; i < 5; i++) {
                g2.fill(Ui.starPath(cell * i + cell / 2f, getHeight() / 2f, Math.min(cell, getHeight()) / 2f));
            }
            g2.dispose();
        }
    }

    private static class Check extends JComponent {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float s = Math.min(getWidth(), getHeight());
            g2.setColor(GREEN);
            g2.setStroke(new BasicStroke(Math.max(1.4f, s * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Ellipse2D.Float(1, 1, s - 2, s - 2));
            Path2D.Float p = new Path2D.Float();
            p.moveTo(s * 0.28f, s * 0.52f);
            p.lineTo(s * 0.44f, s * 0.68f);
            p.lineTo(s * 0.74f, s * 0.34f);
            g2.draw(p);
            g2.dispose();
        }
    }

    /** Rounded square with a simple drawn glyph (kept simple on purpose: the design icons are vector art). */
    private static class IconChip extends JComponent {
        private final String kind;
        private final boolean red;
        IconChip(String kind, boolean red) { this.kind = kind; this.red = red; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float s = Math.min(getWidth(), getHeight());
            Ui.roundRect(g2, red ? Theme.EMERGENCY_BG : new Color(0xE8F2FE), 0, 0, s, s, s * 0.28f);
            Color fg = red ? Theme.EMERGENCY : Theme.NAVY;
            g2.setColor(fg);
            g2.setStroke(new BasicStroke(Math.max(1.4f, s * 0.07f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float c = s / 2f;
            if ("STAR".equals(kind)) {
                g2.fill(Ui.starPath(c, c, s * 0.28f));
            } else if ("BOLT".equals(kind)) {
                Path2D.Float p = new Path2D.Float();
                p.moveTo(c + s * 0.06f, s * 0.2f);
                p.lineTo(c - s * 0.16f, c + s * 0.04f);
                p.lineTo(c, c + s * 0.04f);
                p.lineTo(c - s * 0.06f, s * 0.8f);
                p.lineTo(c + s * 0.16f, c - s * 0.04f);
                p.lineTo(c, c - s * 0.04f);
                p.closePath();
                g2.fill(p);
            } else if ("PIN".equals(kind)) {
                g2.draw(new Ellipse2D.Float(c - s * 0.17f, s * 0.2f, s * 0.34f, s * 0.34f));
                g2.fill(new Ellipse2D.Float(c - s * 0.05f, s * 0.32f, s * 0.1f, s * 0.1f));
                g2.draw(new java.awt.geom.Line2D.Float(c, s * 0.54f, c, s * 0.76f));
            } else if ("SHIELD".equals(kind)) {
                Path2D.Float p = new Path2D.Float();
                p.moveTo(c, s * 0.2f);
                p.lineTo(s * 0.74f, s * 0.3f);
                p.lineTo(s * 0.72f, s * 0.54f);
                p.quadTo(c, s * 0.82f, s * 0.28f, s * 0.54f);
                p.lineTo(s * 0.26f, s * 0.3f);
                p.closePath();
                g2.draw(p);
            } else {
                g2.draw(new Ellipse2D.Float(c - s * 0.16f, c - s * 0.16f, s * 0.32f, s * 0.32f));
            }
            g2.dispose();
        }
    }
}