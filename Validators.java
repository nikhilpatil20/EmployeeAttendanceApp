package com.attendrix.app.util;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Validators {
    private static final Pattern EMPLOYEE_CODE = Pattern.compile("^[A-Z0-9][A-Z0-9_-]{2,19}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+()\\-\\s]{8,18}$");
    private static final Pattern HTTP_URL = Pattern.compile("^https://[A-Za-z0-9._~:/?#\\[\\]@!$&'()*+,;=%-]{8,200}$");

    private Validators() {
    }

    public static String code(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase(Locale.US);
    }

    public static String email(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(Locale.US);
    }

    public static boolean isEmployeeCode(String code) {
        return code != null && EMPLOYEE_CODE.matcher(code).matches();
    }

    public static boolean isEmail(String email) {
        if (email == null) {
            return false;
        }
        String normalized = email.trim().toUpperCase(Locale.US);
        return normalized.length() <= 80 && EMAIL.matcher(normalized).matches();
    }

    public static boolean isPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true;
        }
        return PHONE.matcher(phone.trim()).matches();
    }

    public static boolean isPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 64) {
            return false;
        }
        boolean letter = false;
        boolean digit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                letter = true;
            }
            if (Character.isDigit(c)) {
                digit = true;
            }
        }
        return letter && digit;
    }

    public static boolean isPersonName(String name) {
        if (name == null) {
            return false;
        }
        int length = name.trim().length();
        return length >= 3 && length <= 60;
    }

    public static boolean isReason(String reason) {
        if (reason == null) {
            return false;
        }
        int length = reason.trim().length();
        return length >= 10 && length <= 300;
    }

    public static boolean isHttpsUrl(String url) {
        return url != null && HTTP_URL.matcher(url.trim()).matches();
    }
}
