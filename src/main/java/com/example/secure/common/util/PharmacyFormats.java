package com.example.secure.common.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class PharmacyFormats {

    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final DateTimeFormatter EXPIRY = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY =
        DateTimeFormatter.ofPattern("M/d/yyyy, h:mm:ss a");

    private PharmacyFormats() {}

    public static String expiry(LocalDate date) {
        return date == null ? "" : EXPIRY.format(date);
    }

    public static String rxDate(LocalDate date) {
        return expiry(date);
    }

    public static String saleDate(Instant instant) {
        return instant == null ? "" : DISPLAY.format(instant.atZone(ZONE));
    }

    public static String auditTime(Instant instant) {
        return saleDate(instant);
    }

    public static String copilotTime(Instant instant) {
        return instant == null ? "" : DateTimeFormatter.ofPattern("h:mm:ss a").format(instant.atZone(ZONE));
    }
}
