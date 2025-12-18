package com.safetynet.safetynetalerts.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final DateTimeFormatter BIRTHDATE_FORMATTER =
            DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public static int calculateAge(String birthdate) {
        LocalDate birth = LocalDate.parse(birthdate, BIRTHDATE_FORMATTER);
        LocalDate now = LocalDate.now();
        return Period.between(birth, now).getYears();
    }
}