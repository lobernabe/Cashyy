package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.business.receipts.TextExtractor;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;

/**
 * Tests receipt totals, dates, and invalid input.
 */
public class TextExtractorTest {

    private static final double AMOUNT_TOLERANCE = 0.000001;
    private final TextExtractor extractor = new TextExtractor();

    /**
     * Checks that SUBTOTAL is not mistaken for TOTAL.
     */
    @Test
    public void testReceiptWithSubtotal_WhenExtractingTotal_ThenReturnsTotalAmount() {
        assertEquals(
                45.50,
                extractor.getTotalFromScannedText(
                        "Cafe\n15/10/26\nSUBTOTAL 40.00\nTAX 5.50\nTOTAL 45.50"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Supports case-insensitive labels, optional colons, currency, and line
     * breaks.
     */
    @Test
    public void testSupportedLabelsAndCurrencies_WhenExtractingTotal_ThenReturnsAmount() {
        String[] receipts = {
            "total 45.50",
            "Total: 45.50",
            "TOTAL $45.50",
            "TOTAL: $45.50",
            "TOTAL $ 45.50",
            "TOTAL\n45.50",
            "TOTAL CAD $45.50"
        };

        for (String receipt : receipts) {
            assertEquals(
                    receipt, 45.50, extractor.getTotalFromScannedText(receipt), AMOUNT_TOLERANCE);
        }
    }

    /**
     * Accepts properly placed thousands separators.
     */
    @Test
    public void testThousandsSeparators_WhenExtractingTotal_ThenReturnsFullAmount() {
        assertEquals(
                1234.56, extractor.getTotalFromScannedText("TOTAL $1,234.56"), AMOUNT_TOLERANCE);
        assertEquals(
                1234567.89,
                extractor.getTotalFromScannedText("TOTAL 1,234,567.89"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Accepts a total of zero.
     */
    @Test
    public void testZeroTotal_WhenExtractingTotal_ThenReturnsZero() {
        assertEquals(0.0, extractor.getTotalFromScannedText("TOTAL 0.00"), AMOUNT_TOLERANCE);
    }

    /**
     * Supports whole-dollar amounts and a single decimal place.
     */
    @Test
    public void testIntegerAndSingleDecimalTotals_WhenExtractingTotal_ThenReturnsAmount() {
        assertEquals(45.0, extractor.getTotalFromScannedText("TOTAL 45"), AMOUNT_TOLERANCE);
        assertEquals(45.5, extractor.getTotalFromScannedText("TOTAL 45.5"), AMOUNT_TOLERANCE);
    }

    /**
     * Rejects totals too large to store as a number.
     */
    @Test
    public void testOverflowingAmount_WhenExtractingTotal_ThenThrowsNoTotalFoundException() {
        String overflowingAmount = String.join("", Collections.nCopies(400, "9"));

        assertThrows(
                NoTotalFoundException.class,
                () -> extractor.getTotalFromScannedText("TOTAL " + overflowingAmount));
    }

    /**
     * Uses the last TOTAL amount on the receipt.
     */
    @Test
    public void testMultipleTotalLabels_WhenExtractingTotal_ThenUsesLastAmount() {
        assertEquals(
                15.00,
                extractor.getTotalFromScannedText("TOTAL 10.00\nDISCOUNT 1.00\nTOTAL 15.00"),
                AMOUNT_TOLERANCE);
    }

    /**
     * Rejects labels that do not identify a complete total amount.
     */
    @Test
    public void testMissingOrUnusableTotal_WhenExtractingTotal_ThenThrowsNoTotalFoundException() {
        String[] receipts = {
            "PRICE 45.50",
            "SUBTOTAL 45.50",
            "TOTAL",
            "TOTAL abc",
            "TOTAL 1.2.3",
            "TOTAL 1,23.45",
            "TOTAL -12.50",
            "TOTAL NaN",
            "TOTAL Infinity",
            "TOTAL 12e3"
        };

        for (String receipt : receipts) {
            assertThrows(
                    receipt,
                    NoTotalFoundException.class,
                    () -> extractor.getTotalFromScannedText(receipt));
        }
    }

    /**
     * Rejects missing text when reading either a total or a date.
     */
    @Test
    public void testNullOrBlankText_WhenExtractingTotalOrDate_ThenThrowsEmptyReceiptException() {
        String[] receipts = {null, "", "   ", "\n\t"};

        for (String receipt : receipts) {
            assertThrows(
                    EmptyReceiptException.class, () -> extractor.getTotalFromScannedText(receipt));
            assertThrows(
                    EmptyReceiptException.class, () -> extractor.getDateFromScannedText(receipt));
        }
    }

    /**
     * Reads a day-first date embedded in surrounding receipt text.
     */
    @Test
    public void testDayFirstDate_WhenExtractingDate_ThenReturnsPurchaseDate() {
        assertEquals(
                LocalDate.of(2026, 10, 15),
                extractor.getDateFromScannedText("Cafe\n15/10/26\nTOTAL 20.00"));
    }

    /**
     * Treats an ambiguous date as day first.
     */
    @Test
    public void testAmbiguousDate_WhenExtractingDate_ThenUsesDayFirstOrder() {
        assertEquals(
                LocalDate.of(2026, 10, 5),
                extractor.getDateFromScannedText("05/10/26 TOTAL 20.00"));
    }

    /**
     * Treats the date as month first when the second number is greater than
     * twelve.
     */
    @Test
    public void testUnambiguousMonthFirstDate_WhenExtractingDate_ThenNormalizesPurchaseDate() {
        assertEquals(
                LocalDate.of(2026, 10, 25),
                extractor.getDateFromScannedText("10/25/26 TOTAL 20.00"));
    }

    /**
     * Accepts leap days and treats two-digit years as 2000–2099.
     */
    @Test
    public void testValidLeapDay_WhenExtractingDate_ThenReturnsLeapDay() {
        assertEquals(
                LocalDate.of(2024, 2, 29),
                extractor.getDateFromScannedText("29/02/24 TOTAL 20.00"));
        assertEquals(
                LocalDate.of(2000, 2, 29),
                extractor.getDateFromScannedText("29/02/00 TOTAL 20.00"));
    }

    /**
     * Rejects dates that do not exist, such as February 31.
     */
    @Test
    public void testInvalidCalendarDate_WhenExtractingDate_ThenThrowsInvalidReceiptDateException() {
        String[] dates = {
            "99/99/26",
            "31/02/26",
            "29/02/26",
            "31/04/26",
            "00/05/26",
            "05/00/26",
            "32/01/26",
            "-1/05/26",
            "01/-1/26"
        };

        for (String date : dates) {
            assertThrows(
                    date,
                    InvalidReceiptDateException.class,
                    () -> extractor.getDateFromScannedText(date + " TOTAL 20.00"));
        }
    }

    /**
     * Rejects dates in unsupported formats.
     */
    @Test
    public void testMissingOrUnsupportedDate_WhenExtractingDate_ThenThrowsNoDateFoundException() {
        String[] receipts = {
            "NO DATE TOTAL 20.00",
            "2026-10-15 TOTAL 20.00",
            "15-10-26 TOTAL 20.00",
            "1/05/26 TOTAL 20.00"
        };

        for (String receipt : receipts) {
            assertThrows(
                    NoDateFoundException.class, () -> extractor.getDateFromScannedText(receipt));
        }
    }

    /**
     * A missing final amount must not fall back to an earlier total.
     */
    @Test
    public void testIncompleteFinalTotal_WhenExtractingTotal_ThenRejectsEarlierAmount() {
        String[] receipts = {
            "TOTAL 10.00\nTOTAL", "TOTAL 10.00\nTOTAL: $", "TOTAL 10.00\nTOTAL invalid"
        };

        for (String receipt : receipts) {
            assertThrows(
                    receipt,
                    NoTotalFoundException.class,
                    () -> extractor.getTotalFromScannedText(receipt));
        }
    }

    /**
     * TOTAL must be a whole word rather than part of another label.
     */
    @Test
    public void testTotalInsideAnotherWord_WhenExtractingTotal_ThenThrowsNoTotalFoundException() {
        String[] receipts = {"SUBTOTAL 10.00", "TOTALS 10.00", "MYTOTAL 10.00"};

        for (String receipt : receipts) {
            assertThrows(
                    receipt,
                    NoTotalFoundException.class,
                    () -> extractor.getTotalFromScannedText(receipt));
        }
    }

    /**
     * Missing dates and dates attached to longer values are not valid receipt
     * dates.
     */
    @Test
    public void testDateInsideLongerValue_WhenExtractingDate_ThenThrowsNoDateFoundException() {
        String[] receipts = {"ref15/10/26", "15/10/2600", "115/10/26", "15/10/26ref"};

        for (String receipt : receipts) {
            assertThrows(
                    receipt,
                    NoDateFoundException.class,
                    () -> extractor.getDateFromScannedText(receipt));
        }
    }

    /**
     * Reads the first date when a receipt contains several dates.
     */
    @Test
    public void testMultipleDates_WhenExtractingDate_ThenUsesFirstDate() {
        assertEquals(
                LocalDate.of(2026, 10, 15),
                extractor.getDateFromScannedText("Purchased: 15/10/26\nReturn before: 20/11/26"));
    }

    /**
     * Two-digit years cover the full supported century.
     */
    @Test
    public void testCenturyBoundaryYears_WhenExtractingDate_ThenReturnsSupportedYear() {
        assertEquals(LocalDate.of(2000, 1, 1), extractor.getDateFromScannedText("01/01/00"));
        assertEquals(LocalDate.of(2099, 12, 31), extractor.getDateFromScannedText("31/12/99"));
    }

    /**
     * A negative year is rejected just like a negative day or month.
     */
    @Test
    public void testNegativeYear_WhenExtractingDate_ThenThrowsInvalidReceiptDateException() {
        assertThrows(
                InvalidReceiptDateException.class,
                () -> extractor.getDateFromScannedText("01/01/-1"));
    }
}
