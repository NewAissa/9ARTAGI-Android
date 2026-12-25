package com.ftf.artagi.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Dates are stored as text: yyyy-MM-dd HH:mm. */
public final class DateUtil {

    private static final String STORE = "yyyy-MM-dd HH:mm";

    private DateUtil() { }

    public static String now() {
        return new SimpleDateFormat(STORE, Locale.US).format(new Date());
    }

    public static Date parse(String value) {
        try {
            return new SimpleDateFormat(STORE, Locale.US).parse(value);
        } catch (ParseException | NullPointerException e) {
            return new Date();
        }
    }

    public static long millis(String value) { return parse(value).getTime(); }

    public static String build(int year, int month0, int day, int hour, int minute) {
        return String.format(Locale.US, "%04d-%02d-%02d %02d:%02d", year, month0 + 1, day, hour, minute);
    }

    public static String dateLong(String v) {
        return new SimpleDateFormat("EEEE d MMMM yyyy", Locale.getDefault()).format(parse(v));
    }

    public static String dateShort(String v) {
        return new SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(parse(v));
    }

    public static String time(String v) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(parse(v));
    }
}