package com.gathin.tvhome;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/**
 * Local patch: today's Bikram Sambat date for the header (nepali_date), three lines like the Nepali Calendar
 * add-on's panel: "आइतबार, मंसिर २०, २०८३", "Mangsir 20, 2083 BS", "Sunday, December 6, 2026".
 */
final class Nepali {
    private static final String[] MONTHS = {"बैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
            "कार्तिक", "मंसिर", "पौष", "माघ", "फाल्गुन", "चैत"};
    private static final String[] MONTHS_LATIN = {"Baishakh", "Jestha", "Asar", "Shrawan", "Bhadra", "Asoj",
            "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"};
    /** Sunday first. */
    private static final String[] WEEKDAYS = {"आइतबार", "सोमबार", "मंगलबार", "बुधबार", "बिहीबार", "शुक्रबार", "शनिबार"};

    private Nepali() {}

    private static String digits(int number) {
        StringBuilder out = new StringBuilder();
        for (char c : Integer.toString(number).toCharArray()) out.append((char) (c - '0' + '०'));
        return out.toString();
    }

    /** "मंसिर २०, २०८३", or empty outside the table. */
    static String shortLine() {
        BikramSambat bs = BikramSambat.of(LocalDate.now());
        return bs == null ? "" : MONTHS[bs.month - 1] + " " + digits(bs.day) + ", " + digits(bs.year);
    }

    static CharSequence today() {
        LocalDate date = LocalDate.now();
        String gregorian = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault()));
        BikramSambat bs = BikramSambat.of(date);
        if (bs == null) return gregorian;
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append(WEEKDAYS[date.getDayOfWeek().getValue() % 7]).append(", ").append(MONTHS[bs.month - 1])
                .append(" ").append(digits(bs.day)).append(", ").append(digits(bs.year));
        int small = out.length();
        out.append("\n").append(MONTHS_LATIN[bs.month - 1]).append(" ").append(String.valueOf(bs.day)).append(", ")
                .append(String.valueOf(bs.year)).append(" BS\n").append(gregorian);
        out.setSpan(new RelativeSizeSpan(0.62f), small, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new ForegroundColorSpan(0xCCFFFFFF), small, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }
}
