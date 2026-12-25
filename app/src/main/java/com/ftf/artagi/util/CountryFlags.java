package com.ftf.artagi.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Country picker, flag emojis and country-name recognition (en, fr, ar). */
public final class CountryFlags {

    public static final class Country {
        public final String code;
        public final String nameEn;
        public final String label;

        Country(String code, String nameEn, String label) {
            this.code = code;
            this.nameEn = nameEn;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static Map<String, String> index;

    private CountryFlags() { }

    public static String emoji(String code) {
        if (code == null || code.length() != 2) {
            return "";
        }
        String c = code.toUpperCase(Locale.ROOT);
        return new String(Character.toChars(0x1F1E6 + c.charAt(0) - 'A'))
                + new String(Character.toChars(0x1F1E6 + c.charAt(1) - 'A'));
    }

    /** Returns the ISO code for a team name in English, French or Arabic, or null. */
    public static String guessCode(String teamName) {
        ensureIndex();
        return index.get(norm(teamName));
    }

    /** Country name in the current app language; other names stay unchanged. */
    public static String displayName(String teamName) {
        String code = guessCode(teamName);
        return code == null
                ? teamName
                : new Locale("", code).getDisplayCountry(Locale.getDefault());
    }

    public static List<Country> all() {
        List<Country> list = new ArrayList<>();
        Locale current = Locale.getDefault();

        for (String code : Locale.getISOCountries()) {
            Locale country = new Locale("", code);
            String en = country.getDisplayCountry(Locale.ENGLISH);
            if (en.isEmpty() || en.equals(code)) {
                continue;
            }
            list.add(new Country(code, en,
                    emoji(code) + "  " + country.getDisplayCountry(current)));
        }

        Collections.sort(list, (a, b) -> a.nameEn.compareToIgnoreCase(b.nameEn));
        return list;
    }

    private static synchronized void ensureIndex() {
        if (index != null) {
            return;
        }
        Map<String, String> map = new HashMap<>();
        String[] languages = {"en", "fr", "ar"};

        for (String code : Locale.getISOCountries()) {
            for (String lang : languages) {
                String name = new Locale("", code).getDisplayCountry(new Locale(lang));
                if (!name.isEmpty() && !name.equals(code)) {
                    map.put(norm(name), code);
                }
            }
        }

        map.put(norm("Ivory Coast"), "CI");
        map.put(norm("Turkey"), "TR");
        map.put(norm("South Korea"), "KR");
        map.put(norm("USA"), "US");
        map.put(norm("England"), "GB");
        map.put(norm("DR Congo"), "CD");
        map.put(norm("Cape Verde"), "CV");
        map.put(norm("Czech Republic"), "CZ");
        index = map;
    }

    private static String norm(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n.length(); i++) {
            if (Character.isLetterOrDigit(n.charAt(i))) {
                sb.append(n.charAt(i));
            }
        }
        return sb.toString();
    }
}