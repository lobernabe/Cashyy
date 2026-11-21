package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.business.exceptions.*;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptService;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptWord;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

/** Tests the complete receipt workflow without Android or the OCR SDK. */
public class ReceiptServiceTest {
    /**
     * Verifies unordered words when reading receipt then returns total and purchase date.
     */
    @Test
    public void testUnorderedWords_WhenReadingReceipt_ThenReturnsTotalAndPurchaseDate() {
        ReceiptService.Result result =
                new ReceiptService()
                        .read(
                                Arrays.asList(
                                        new ReceiptWord("12.67", 100, 30),
                                        new ReceiptWord("09/10/26", 0, 0),
                                        new ReceiptWord("TOTAL", 0, 30)));

        assertEquals(12.67, result.getTotal(), 0.0);
        assertEquals(LocalDate.of(2026, 10, 9), result.getPurchaseDate());
    }

    /**
     * Verifies no words when reading receipt then reports empty receipt.
     */
    @Test
    public void testNoWords_WhenReadingReceipt_ThenReportsEmptyReceipt() {
        assertThrows(
                EmptyReceiptException.class,
                () -> new ReceiptService().read(Collections.emptyList()));
        assertThrows(EmptyReceiptException.class, () -> new ReceiptService().read(null));
    }

    /**
     * Verifies no total when reading receipt then does not return partial result.
     */
    @Test
    public void testNoTotal_WhenReadingReceipt_ThenDoesNotReturnPartialResult() {
        assertThrows(
                NoTotalFoundException.class,
                () ->
                        new ReceiptService()
                                .read(
                                        Arrays.asList(
                                                new ReceiptWord("09/10/26", 0, 0),
                                                new ReceiptWord("Hello", 0, 30))));
    }

    /**
     * Verifies no date when reading receipt then does not return partial result.
     */
    @Test
    public void testNoDate_WhenReadingReceipt_ThenDoesNotReturnPartialResult() {
        assertThrows(
                NoDateFoundException.class,
                () ->
                        new ReceiptService()
                                .read(
                                        Arrays.asList(
                                                new ReceiptWord("TOTAL", 0, 30),
                                                new ReceiptWord("12.67", 100, 30))));
    }

    /**
     * Verifies impossible date when reading receipt then reports invalid date.
     */
    @Test
    public void testImpossibleDate_WhenReadingReceipt_ThenReportsInvalidDate() {
        assertThrows(
                InvalidReceiptDateException.class,
                () ->
                        new ReceiptService()
                                .read(
                                        Arrays.asList(
                                                new ReceiptWord("31/02/26", 0, 0),
                                                new ReceiptWord("TOTAL", 0, 30),
                                                new ReceiptWord("12.67", 100, 30))));
    }
}
