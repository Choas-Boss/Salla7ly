package sal7ly.api;

public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(String message) {
        this(message, 0);
    }

    public ApiException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public int status() {
        return status;
    }

    public String getDisplayMessage() {
        String msg = getMessage() == null ? "" : getMessage().trim();
        if (status == 401) {
            if ("Invalid phone or password.".equalsIgnoreCase(msg)) {
                return "رقم الموبايل أو كلمة المرور غير صحيحة.";
            }
            return "انتهت الجلسة، سجّل الدخول مرة أخرى.";
        }
        if (status == 403) return "ليس لديك صلاحية لتنفيذ هذا الإجراء.";
        if (status >= 500 || "Something went wrong.".equalsIgnoreCase(msg)) {
            return "حدث خطأ غير متوقع، حاول مرة أخرى.";
        }
        if (msg.contains("Password must contain a letter")) {
            return "كلمة المرور لازم تحتوي على حرف إنجليزي واحد على الأقل.";
        }
        if (msg.contains("Password must contain a digit")) {
            return "كلمة المرور لازم تحتوي على رقم واحد على الأقل.";
        }
        if (msg.contains("Password") && (msg.contains("8") || msg.toLowerCase().contains("length"))) {
            return "كلمة المرور لازم تكون 8 أحرف على الأقل وتحتوي على حرف إنجليزي ورقم.";
        }
        if ("Phone number is already registered.".equalsIgnoreCase(msg)) {
            return "رقم الموبايل مسجل بالفعل.";
        }
        if ("Email is already in use.".equalsIgnoreCase(msg)) {
            return "البريد الإلكتروني مستخدم بالفعل.";
        }
        return msg;
    }
}