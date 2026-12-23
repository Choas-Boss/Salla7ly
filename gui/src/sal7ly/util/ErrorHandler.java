package sal7ly.util;

import sal7ly.api.ApiException;
import java.util.concurrent.ExecutionException;

public final class ErrorHandler {
    private ErrorHandler() {}
    public static String messageOf(Throwable ex) {
        Throwable t = (ex instanceof ExecutionException && ex.getCause() != null) ? ex.getCause() : ex;
        if (t instanceof ApiException) return ((ApiException) t).getDisplayMessage();
        return "حصل خطأ غير متوقع";
    }
}
