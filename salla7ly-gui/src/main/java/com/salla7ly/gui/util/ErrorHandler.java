// util/ErrorHandler.java
package com.salla7ly.gui.util;

import com.salla7ly.gui.api.ApiException;
import java.util.concurrent.ExecutionException;

public class ErrorHandler {
    public static String messageOf(Throwable ex) {
        Throwable t = (ex instanceof ExecutionException && ex.getCause() != null) ? ex.getCause() : ex;
        if (t instanceof ApiException api) return api.getDisplayMessage();
        return "حصل خطأ غير متوقع";
    }
}