package sal7ly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Everything the technician chose, held for the whole session in one place.
 *
 * The screens read from here and the app writes back what a step was given, so
 * a value picked on one screen shows up on the next one instead of every screen
 * carrying its own fixed mock text. Nothing is sent anywhere: the API is not
 * wired yet, so this object is the only store there is.
 */
public final class State {

    /** The one instance the whole app shares. */
    public static final State I = new State();

    /* ---------------- identity ---------------- */

    /** The technician's name, exactly as it appears in the top bar, the profile step and anywhere else. */
    public String name = "م. أحمد عبد الرحمن";
    public String bio = "فني سباكة وتأسيس وصيانة صحية خبرة 11 سنة.";
    public final String city = "مدينة السادات";
    public String cardMask = "•••• •••• •••• 1234";
    public String cardHolder = "أحمد عبد الرحمن";

    /* ---------------- the wizard's answers ---------------- */

    public final List<String> specialties = new ArrayList<String>(
            Arrays.asList("سباكة", "تأسيس وصيانة صحية", "سخانات غاز"));
    public int coverageKm = 12;
    public boolean emergencyOptIn = false;
    /** file name the technician picked for each document row, null when nothing was picked */
    public final String[] docFiles = new String[3];
    public final List<String> certificates = new ArrayList<String>(
            Arrays.asList("شهادة تدريب صيانة صحية"));
    /** "review" while the team is looking at it, "approved" once they said yes */
    public String verification = "review";

    /* ---------------- the working day ---------------- */

    public final List<Offer> offers = new ArrayList<Offer>();
    public final List<Note> notes = new ArrayList<Note>();

    private State() {
        offers.add(new Offer("تسريب مياه تحت حوض المطبخ",
                "سباكة · " + city + " · 1.8 كم · اتبعت النهاردة 2:40 م", "280 ج.م", "مفتوح"));
        offers.add(new Offer("تغيير محبس الغسالة",
                "سباكة · " + city + " · 3.1 كم · اتبعت امبارح 6:15 م", "195 ج.م", "مفتوح"));
        offers.add(new Offer("تركيب سخان غاز",
                "سباكة · منوف · 9.4 كم · اتبعت امبارح 11:05 ص", "640 ج.م", "مقبول"));
        offers.add(new Offer("تسليك بالوعة الحمام",
                "سباكة · " + city + " · 1.2 كم · اتبعت 22 ديسمبر", "150 ج.م", "مرفوض"));
        offers.add(new Offer("صيانة طلمبة مياه",
                "سباكة · سرس الليان · 12.6 كم · اتبعت 21 ديسمبر", "420 ج.م", "مقبول"));
        offers.add(new Offer("كشف تسريب في الحمام",
                "سباكة · " + city + " · 2.4 كم · اتبعت 20 ديسمبر", "120 ج.م", "مرفوض"));

        notes.add(new Note("request", "طلب جديد في مدينتك",
                "عميل عنده تسريب مياه تحت حوض المطبخ، 1.8 كم منك. تقدر تبعت عرضك.", "من 5 دقايق", "incoming"));
        notes.add(new Note("offer", "العميل قبل عرضك",
                "تركيب سخان غاز · 640 ج.م. الحجز اتأكد، وبيستناك تبدأ.", "من ساعتين", "job"));
        notes.add(new Note("job", "الحجز اتأكد بكرة 5:00 م",
                "العميل وافق على طلبك، والعنوان شارع الجيش، مدينة السادات.", "امبارح 9:10 م", "job"));
        notes.add(new Note("money", "تحويل الأرباح اتنفذ",
                "2,000 ج.م اتحولوا على حسابك في بنك مصر.", "20 ديسمبر", "earnings"));
        notes.add(new Note("verify", "التوثيق محتاج مستند",
                "رخصة مزاولة المهنة اترفضت. ارفع صورة أوضح وابعت تاني.", "19 ديسمبر", "status"));
    }

    /** How many notifications the technician has not opened yet. */
    public int unread() {
        int n = 0;
        for (Note note : notes) {
            if (!note.read) {
                n++;
            }
        }
        return n;
    }

    public Note note(String id) {
        for (Note note : notes) {
            if (note.id.equals(id)) {
                return note;
            }
        }
        return null;
    }

    /** Records a quote the technician just sent, so it shows up at the top of عروضي. */
    public void addOffer(String title, String price, String etaMinutes) {
        offers.add(0, new Offer(title,
                "سباكة · " + city + " · اتبعت دلوقتي · الوصول في " + etaMinutes + " دقيقة",
                price + " ج.م", "مفتوح"));
    }

    /** The trades as one line, the way the review and the status page read them. */
    public String specialtiesLine() {
        return join(specialties, " و");
    }

    /** "مدينة السادات وما حواليها · 12 كم" */
    public String coverageLine() {
        return city + " وما حواليها · " + coverageKm + " كم";
    }

    public String docsLine() {
        int picked = 0;
        for (String f : docFiles) {
            if (f != null) {
                picked++;
            }
        }
        if (picked == 0) {
            return "مفيش ملفات مختارة";
        }
        if (picked == 1) {
            return "ملف واحد · مختار على الجهاز";
        }
        if (picked == 2) {
            return "ملفين · مختارين على الجهاز";
        }
        return picked + " ملفات · مختارة على الجهاز";
    }

    public static String join(List<String> parts, String glue) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                out.append(glue);
            }
            out.append(parts.get(i));
        }
        return out.toString();
    }

    /* ---------------- the small records ---------------- */

    public static final class Offer {
        public final String title;
        public final String meta;
        public final String price;
        public final String state;

        public Offer(String title, String meta, String price, String state) {
            this.title = title;
            this.meta = meta;
            this.price = price;
            this.state = state;
        }
    }

    public static final class Note {
        public final String id;
        public final String title;
        public final String body;
        public final String time;
        /** the section a click opens: incoming, offers, jobs, earnings, status */
        public final String target;
        public boolean read;

        public Note(String id, String title, String body, String time, String target) {
            this.id = id;
            this.title = title;
            this.body = body;
            this.time = time;
            this.target = target;
        }
    }
}
