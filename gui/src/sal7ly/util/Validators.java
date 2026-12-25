package sal7ly.util;

public final class Validators {
    private Validators() {}
    public static boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }
    public static String normalizePhone(String p) {
        if (p == null) return "";
        p = p.replaceAll("[\\s-]", "");
        if (p.startsWith("+20")) p = "0" + p.substring(3);
        return p;
    }
    public static boolean isValidPhone(String p) { return normalizePhone(p).matches("^01[0125]\\d{8}$"); }
    public static boolean isValidCode(String c) { return c != null && c.trim().matches("^\\d{6}$"); }
}
