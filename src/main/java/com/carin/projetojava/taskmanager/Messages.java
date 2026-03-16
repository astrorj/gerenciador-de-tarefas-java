package com.carin.projetojava.taskmanager;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Internacionalização (i18n). Use a propriedade de sistema -Dlocale=en para inglês.
 */
public final class Messages {

    private static final String BASE_NAME = "messages";
    private static final Locale LOCALE;

    static {
        String localeProp = System.getProperty("locale", "").trim();
        if ("en".equalsIgnoreCase(localeProp)) {
            LOCALE = Locale.ENGLISH;
        } else if ("pt".equalsIgnoreCase(localeProp) || "pt_BR".equalsIgnoreCase(localeProp)) {
            LOCALE = new Locale("pt", "BR");
        } else {
            LOCALE = Locale.getDefault();
        }
    }

    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle(BASE_NAME, LOCALE);

    private Messages() {
    }

    public static String get(String key) {
        try {
            return BUNDLE.getString(key);
        } catch (Exception e) {
            return key;
        }
    }

    public static String priority(TaskPriority p) {
        if (p == null) return "";
        return get("priority." + p.name());
    }

    public static String status(TaskStatus s) {
        if (s == null) return "";
        return get("status." + s.name());
    }
}
