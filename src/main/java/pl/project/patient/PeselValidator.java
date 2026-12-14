package pl.project.patient;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public final class PeselValidator {

    private static final int[] WEIGHTS = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};

    private PeselValidator() {
    }

    public static boolean isValid(String pesel) {
        return isValid(pesel, LocalDate.now());
    }

    static boolean isValid(String pesel, LocalDate referenceDate) {
        return extractBirthDate(pesel, referenceDate).isPresent();
    }

    public static Optional<LocalDate> extractBirthDate(String pesel) {
        return extractBirthDate(pesel, LocalDate.now());
    }

    static Optional<LocalDate> extractBirthDate(String pesel, LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "referenceDate must not be null");

        if (!hasValidFormat(pesel) || !hasValidChecksum(pesel)) {
            return Optional.empty();
        }

        return parseBirthDate(pesel)
                .filter(birthDate -> !birthDate.isAfter(referenceDate));
    }

    private static boolean hasValidFormat(String pesel) {
        return pesel != null && pesel.matches("[0-9]{11}");
    }

    private static boolean hasValidChecksum(String pesel) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            int digit = pesel.charAt(i) - '0';
            sum += digit * WEIGHTS[i];
        }
        int controlDigit = (10 - (sum % 10)) % 10;
        return controlDigit == (pesel.charAt(10) - '0');
    }

    private static Optional<LocalDate> parseBirthDate(String pesel) {
        int yearPart = Integer.parseInt(pesel.substring(0, 2));
        int monthPart = Integer.parseInt(pesel.substring(2, 4));
        int day = Integer.parseInt(pesel.substring(4, 6));

        int century;
        int month;

        if (monthPart >= 1 && monthPart <= 12) {
            century = 1900;
            month = monthPart;
        } else if (monthPart >= 21 && monthPart <= 32) {
            century = 2000;
            month = monthPart - 20;
        } else if (monthPart >= 41 && monthPart <= 52) {
            century = 2100;
            month = monthPart - 40;
        } else if (monthPart >= 61 && monthPart <= 72) {
            century = 2200;
            month = monthPart - 60;
        } else if (monthPart >= 81 && monthPart <= 92) {
            century = 1800;
            month = monthPart - 80;
        } else {
            return Optional.empty();
        }

        try {
            return Optional.of(LocalDate.of(century + yearPart, month, day));
        } catch (DateTimeException e) {
            return Optional.empty();
        }
    }
}
