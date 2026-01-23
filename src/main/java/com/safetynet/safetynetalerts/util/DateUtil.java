package com.safetynet.safetynetalerts.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * Utilitaire pour calculer l'âge à partir d'une date de naissance.
 * Format du JSON : MM/dd/yyyy (ex: 03/06/1984)
 */
public class DateUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    /**
     * Retourne l'âge en années à partir d'une date au format MM/dd/yyyy.
     */
    public static int calculateAge(String birthdate) {
        LocalDate birth = LocalDate.parse(birthdate, FORMATTER);
        return Period.between(birth, LocalDate.now()).getYears();
    }
}