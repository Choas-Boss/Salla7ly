package com.salla7ly.gui.api;

import java.util.*;

public class ApiException extends Exception {
    private final int status;
    private final Map<String, List<String>> errors;

    public ApiException(String message) { this(message, 0, Map.of()); }

    public ApiException(String message, int status, Map<String, List<String>> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    public int getStatus() { return status; }

    /** رسالة جاهزة للعرض: لو فيه أخطاء تحقق بتجمعها */
    public String getDisplayMessage() {
        if (status == 401) return "انتهت الجلسة، سجلي دخول تاني";
        if (status == 403) return "ليس لديك صلاحية لهذا الإجراء";
        if (!errors.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            errors.values().forEach(l -> l.forEach(m -> sb.append("• ").append(m).append("\n")));
            return sb.toString().trim();
        }
        return getMessage();
    }
}