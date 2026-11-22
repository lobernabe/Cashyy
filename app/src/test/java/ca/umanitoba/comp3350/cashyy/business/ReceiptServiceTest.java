package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.business.exceptions.*;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptService;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptWord;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests the complete receipt workflow without Android or the OCR SDK.
 */
public class ReceiptServiceTest {

    /**
     * Reads both values after arranging shuffled OCR words into receipt order.
     */
    @Test
    public void testUnorderedWords_WhenReadingReceipt_ThenReturnsTotalAndPurchaseDate() {
        ReceiptService.Result result
                = new ReceiptService()
                        .read(
                                Arrays.asList(
                                        new ReceiptWord("12.67", 100, 30),
                                        new ReceiptWord("09/10/26", 0, 0),
                                        new ReceiptWord("TOTAL", 0, 30)));

        assertEquals(new BigDecimal("12.67"), result.getTotal());
        assertEquals(LocalDate.of(2026, 10, 9), result.getPurchaseDate());
    }

    /**
     * An empty OCR result raises the receipt-specific empty-input error.
     */
    @Test
    public void testNoWords_WhenReadingReceipt_ThenReportsEmptyReceipt() {
        assertThrows(
                EmptyReceiptException.class,
                () -> new ReceiptService().read(Collections.emptyList()));
        assertThrows(EmptyReceiptException.class, () -> new ReceiptService().read(null));
    }

    /**
     * A valid date alone is insufficient to build a receipt result.
     */
    @Test
    public void testNoTotal_WhenReadingReceipt_ThenDoesNotReturnPartialResult() {
        assertThrows(
                NoTotalFoundException.class,
                ()
                -> new ReceiptService()
                        .read(
                                Arrays.asList(
                                        new ReceiptWord("09/10/26", 0, 0),
                                        new ReceiptWord("Hello", 0, 30))));
    }

    /**
     * A valid total alone is insufficient to build a receipt result.
     */
    @Test
    public void testNoDate_WhenReadingReceipt_ThenDoesNotReturnPartialResult() {
        assertThrows(
                NoDateFoundException.class,
                ()
                -> new ReceiptService()
                        .read(
                                Arrays.asList(
                                        new ReceiptWord("TOTAL", 0, 30),
                                        new ReceiptWord("12.67", 100, 30))));
    }

    /**
     * Distinguishes an impossible calendar date from a missing date.
     */
    @Test
    public void testImpossibleDate_WhenReadingReceipt_ThenReportsInvalidDate() {
        assertThrows(
                InvalidReceiptDateException.class,
                ()
                -> new ReceiptService()
                        .read(
                                Arrays.asList(
                                        new ReceiptWord("31/02/26", 0, 0),
                                        new ReceiptWord("TOTAL", 0, 30),
                                        new ReceiptWord("12.67", 100, 30))));
    }
}
