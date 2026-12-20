package com.salla7ly.gui.util;

public class Validators {

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    }

    public static boolean isValidPhone(String phone) {
        return !isEmpty(phone) && phone.matches("^01[0125]\\d{8}$");
    }

    public static boolean isValidPassword(String pw) {
        return pw != null && pw.length() >= 6;
    }
}