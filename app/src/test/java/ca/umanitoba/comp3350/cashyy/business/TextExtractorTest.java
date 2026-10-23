package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.mlkit.vision.text.Text;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic.TextExtractor;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;

public class TextExtractorTest {

    TextExtractor textExtractor = new TextExtractor();
    String mockCorrectProcessedText;
    String mockMissingTotalText;
    String mockInvalidTotalText;
    String mockCorrectDateText;
    String mockMissingDateText;
    String mockInvalidDateText;
    String mockNegativeDateText;

    public TextExtractorTest() {
        mockCorrectProcessedText = "08/12/26\nTOTAL 45.50";
        mockMissingTotalText = "08/12/26\nPRICE 45.50";
        mockInvalidTotalText = "TOTAL abc";
        mockCorrectDateText = "15/10/26\nTOTAL 20.00";
        mockMissingDateText = "NO DATE\nTOTAL 20.00";
        mockInvalidDateText = "99/99/26\nTOTAL 20.00";
        mockNegativeDateText = "-1/05/26\nTOTAL 20.00";
    }

    @Test
    public void testGetTotalFromScannedText() {
        double correctTotal = textExtractor.getTotalFromScannedText(mockCorrectProcessedText);
        assertTrue(correctTotal == 45.50);
    }

    @Test
    public void testGetDateFromScannedText() {
        LocalDate date = textExtractor.getDateFromScannedText(mockCorrectDateText);
        assertNotNull(date);
        assertEquals(LocalDate.of(2026, 10, 15), date);
    }

    @Test
    public void testGetDateFormat() {
        String formatted = textExtractor.getDateFormat("12/05/26");
        assertEquals("12/05/26", formatted);
    }

    @Test
    public void testGetTotalFromScannedTextNoTotalFound() {
        assertThrows(NoTotalFoundException.class, () -> {
            textExtractor.getTotalFromScannedText(mockMissingTotalText);
        });
    }

    @Test
    public void testGetTotalFromScannedTextInvalidFormat() {
        assertThrows(NoTotalFoundException.class, () -> {
            textExtractor.getTotalFromScannedText(mockInvalidTotalText);
        });
    }

    @Test
    public void testGetDateFromScannedTextNoDateFound() {
        assertThrows(NoDateFoundException.class, () -> {
            textExtractor.getDateFromScannedText(mockMissingDateText);
        });
    }

    @Test
    public void testGetDateFormatInvalidMonthOrDate() {
        assertThrows(InvalidReceiptDateException.class, () -> {
            textExtractor.getDateFromScannedText(mockInvalidDateText);
        });
    }

    @Test
    public void testGetDateFormatNegativeDate() {
        assertThrows(InvalidReceiptDateException.class, () -> {
            textExtractor.getDateFromScannedText(mockNegativeDateText);
        });
    }

    @Test
    public void testGetDateFormatFirstPieceGreaterThan12() {
        String formatted = textExtractor.getDateFormat("25/10/26");
        assertEquals("25/10/26", formatted);
    }

    @Test
    public void testGetDateFormatSecondPieceGreaterThan12() {
        String formatted = textExtractor.getDateFormat("10/25/26");
        assertEquals("25/10/26", formatted);
    }

    @Test
    public void testGetDateFormatNeitherGreaterThan12() {
        String formatted = textExtractor.getDateFormat("05/10/26");
        assertEquals("05/10/26", formatted);
    }

    @Test
    public void testSortArrayVerticalEmptyAndSingle() {
        List<Text.Element> elements = new ArrayList<>();
        // should not throw an exception on empty or small lists
        textExtractor.sortArrayVertical(elements);
        assertTrue(elements.isEmpty());
    }

    @Test
    public void testSortArrayHorizontalEmptyAndSingle() {
        List<Text.Element> row = new ArrayList<>();
        // should not throw an exception on empty or small lists
        textExtractor.sortArrayHorizontal(row);
        assertTrue(row.isEmpty());
    }

}