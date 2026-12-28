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

    public static String passwordError(String password) {
        if (isEmpty(password)) {
            return "اكتب كلمة المرور";
        }
        if (password.length() < 8) {
            return "كلمة المرور لازم تكون 8 أحرف على الأقل وتحتوي على حرف إنجليزي ورقم";
        }
        if (password.length() > 72) {
            return "كلمة المرور لازم ما تزيدش عن 72 حرف";
        }
        if (!password.matches(".*[A-Za-z].*")) {
            return "كلمة المرور لازم تحتوي على حرف إنجليزي واحد على الأقل";
        }
        if (!password.matches(".*[0-9].*")) {
            return "كلمة المرور لازم تحتوي على رقم واحد على الأقل";
        }
        return null;
    }
}