package pl.project.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PeselValidatorTest {

    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 6, 15);

    @ParameterizedTest
    @CsvSource({
            "95851500016, 1895-05-15", // 1800-1899
            "96822900017, 1896-02-29", // 1800-1899 rok przestępny
            "00010100015, 1900-01-01", // początek XX wieku
            "44051401458, 1944-05-14", // 1900-1999
            "99123100010, 1999-12-31", // koniec XX wieku
            "00222900016, 2000-02-29", // 2000 rok przestępny (podzielny przez 400)
            "02270803624, 2002-07-08", // 2000-2099
            "24222900012, 2024-02-29"  // 2024 rok przestępny
    })
    void shouldValidateAndExtractBirthDateForValidPesels(String pesel, LocalDate expectedBirthDate) {
        assertTrue(PeselValidator.isValid(pesel, REFERENCE_DATE));
        assertEquals(Optional.of(expectedBirthDate), PeselValidator.extractBirthDate(pesel, REFERENCE_DATE));
    }

    @ParameterizedTest
    @CsvSource({
            "50451500013, 2150-05-15, 2150-06-01", // 2100-2199 (miesiąc +40)
            "50722400011, 2250-12-24, 2250-12-31"  // 2200-2299 (miesiąc +60)
    })
    void shouldDecodeFutureCenturiesWhenNotAfterReferenceDate(
            String pesel,
            LocalDate expectedBirthDate,
            LocalDate futureReferenceDate
    ) {
        assertTrue(PeselValidator.isValid(pesel, futureReferenceDate));
        assertEquals(Optional.of(expectedBirthDate), PeselValidator.extractBirthDate(pesel, futureReferenceDate));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000", // same zera (poprawna cyfra kontrolna, brak daty)
            "99001500015", // miesiąc 00
            "99131500011", // miesiąc 13 (poza zakresem 1900-1999)
            "99201500011", // miesiąc 20 (poza zakresem)
            "05331500018", // miesiąc 33 (poza zakresem 2000-2099)
            "05531500014", // miesiąc 53 (poza zakresem 2100-2199)
            "05731500010", // miesiąc 73 (poza zakresem 2200-2299)
            "95931500017", // miesiąc 93 (poza zakresem 1800-1899)
            "99050000016", // dzień 00
            "99053200017", // dzień 32
            "99043100019", // 31 kwietnia nie istnieje
            "99023000010", // 30 lutego nie istnieje
            "23222900015", // 29 lutego 2023 (rok nieprzestępny)
            "00022900010", // 29 lutego 1900 (rok nieprzestępny - podzielny przez 100, nie przez 400)
            "00822900014"  // 29 lutego 1800 (rok nieprzestępny)
    })
    void shouldRejectPeselWithValidChecksumButInvalidBirthDate(String pesel) {
        assertFalse(PeselValidator.isValid(pesel, REFERENCE_DATE));
        assertEquals(Optional.empty(), PeselValidator.extractBirthDate(pesel, REFERENCE_DATE));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "99251400019", // 2099-05-14 - data z przyszłości
            "50451500013", // 2150-05-15 - data z przyszłości
            "50722400011"  // 2250-12-24 - data z przyszłości
    })
    void shouldRejectPeselWithFutureBirthDate(String pesel) {
        assertFalse(PeselValidator.isValid(pesel, REFERENCE_DATE));
        assertEquals(Optional.empty(), PeselValidator.extractBirthDate(pesel, REFERENCE_DATE));
    }

    @Test
    void shouldAcceptPeselBornOnReferenceDateAndRejectNextDay() {
        String bornOnReferenceDate = buildPeselForDate(REFERENCE_DATE);
        String bornNextDay = buildPeselForDate(REFERENCE_DATE.plusDays(1));

        assertTrue(PeselValidator.isValid(bornOnReferenceDate, REFERENCE_DATE));
        assertEquals(Optional.of(REFERENCE_DATE), PeselValidator.extractBirthDate(bornOnReferenceDate, REFERENCE_DATE));

        assertFalse(PeselValidator.isValid(bornNextDay, REFERENCE_DATE));
        assertEquals(Optional.empty(), PeselValidator.extractBirthDate(bornNextDay, REFERENCE_DATE));
    }

    @Test
    void shouldValidateRelativeToCurrentDateByDefault() {
        LocalDate today = LocalDate.now();
        String bornToday = buildPeselForDate(today);
        String bornTomorrow = buildPeselForDate(today.plusDays(1));

        assertTrue(PeselValidator.isValid(bornToday));
        assertEquals(Optional.of(today), PeselValidator.extractBirthDate(bornToday));

        assertFalse(PeselValidator.isValid(bornTomorrow));
        assertEquals(Optional.empty(), PeselValidator.extractBirthDate(bornTomorrow));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "           ",  // same spacje
            "4405140145",   // za krótki (10 cyfr)
            "440514014580", // za długi (12 cyfr)
            "4405140145A",  // litera
            "440514-1458",  // znak specjalny
            " 44051401458 ", // spacje (PeselValidator oczekuje przyciętego ciągu)
            "44051401459",  // poprawna data, błędna cyfra kontrolna
            "02270803625"   // poprawna data z XXI w., błędna cyfra kontrolna
    })
    void shouldRejectPeselWithInvalidFormatOrChecksum(String invalidPesel) {
        assertFalse(PeselValidator.isValid(invalidPesel, REFERENCE_DATE));
        assertEquals(Optional.empty(), PeselValidator.extractBirthDate(invalidPesel, REFERENCE_DATE));
    }

    private static String buildPeselForDate(LocalDate date) {
        int year = date.getYear();
        int monthOffset = switch (year / 100) {
            case 18 -> 80;
            case 19 -> 0;
            case 20 -> 20;
            case 21 -> 40;
            case 22 -> 60;
            default -> throw new IllegalArgumentException("Unsupported year: " + year);
        };

        String first10 = String.format("%02d%02d%02d0001",
                year % 100,
                date.getMonthValue() + monthOffset,
                date.getDayOfMonth());

        int[] weights = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            sum += (first10.charAt(i) - '0') * weights[i];
        }
        int controlDigit = (10 - (sum % 10)) % 10;
        return first10 + controlDigit;
    }
}
