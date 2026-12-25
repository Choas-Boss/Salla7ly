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
        if (status == 401) return "انتهت الجلسة، سجّل الدخول مرة أخرى.";
        if (status == 403) return "ليس لديك صلاحية لتنفيذ هذا الإجراء.";
        return getMessage();
    }
}
