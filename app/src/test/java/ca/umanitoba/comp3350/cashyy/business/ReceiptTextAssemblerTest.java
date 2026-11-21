package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptTextAssembler;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptWord;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests how recognized words are arranged into receipt lines.
 */
public class ReceiptTextAssemblerTest {

    /**
     * Puts shuffled words into reading order.
     */
    @Test
    public void testShuffledWords_WhenAssembling_ThenReturnsReadingOrder() {
        List<ReceiptWord> words = Arrays.asList(
                new ReceiptWord("45.50", 90, 40),
                new ReceiptWord("15/10/26", 10, 20),
                new ReceiptWord("TOTAL", 10, 40),
                new ReceiptWord("CAFE", 10, 0));

        assertEquals("CAFE\n15/10/26\nTOTAL 45.50", ReceiptTextAssembler.assemble(words).trim());
    }

    /**
     * Words ten pixels apart share a row; an eleven-pixel gap starts another.
     */
    @Test
    public void testWordsAtRowBoundary_WhenAssembling_ThenUsesInclusiveTenPixelTolerance() {
        List<ReceiptWord> words
                = Arrays.asList(
                        new ReceiptWord("third", 10, 11),
                        new ReceiptWord("second", 90, 10),
                        new ReceiptWord("first", 10, 0));

        assertEquals("first second\nthird", ReceiptTextAssembler.assemble(words).trim());
    }

    /**
     * Checks that nearby words do not gradually merge separate rows.
     */
    @Test
    public void testNearbyWordsAcrossRows_WhenAssembling_ThenDoesNotChainRows() {
        List<ReceiptWord> words = Arrays.asList(
                new ReceiptWord("first", 0, 0),
                new ReceiptWord("second", 30, 9),
                new ReceiptWord("third", 0, 18));

        assertEquals("first second\nthird", ReceiptTextAssembler.assemble(words).trim());
    }

    /**
     * Sorts words in a row from left to right.
     */
    @Test
    public void testWordsInOneRow_WhenAssembling_ThenSortsLeftToRight() {
        List<ReceiptWord> words = Arrays.asList(
                new ReceiptWord("three", 90, 0),
                new ReceiptWord("one", 0, 0),
                new ReceiptWord("two", 45, 0));

        assertEquals("one two three", ReceiptTextAssembler.assemble(words).trim());
    }

    /**
     * Leaves the original word list unchanged.
     */
    @Test
    public void testWordCollection_WhenAssembling_ThenLeavesInputUnchanged() {
        ReceiptWord lower = new ReceiptWord("lower", 0, 30);
        ReceiptWord upper = new ReceiptWord("upper", 0, 0);
        List<ReceiptWord> words = new ArrayList<>(Arrays.asList(lower, upper));

        assertEquals("upper\nlower", ReceiptTextAssembler.assemble(words).trim());
        assertEquals(2, words.size());
        assertSame(lower, words.get(0));
        assertSame(upper, words.get(1));
    }

    /**
     * Accepts a single recognized word.
     */
    @Test
    public void testSingleWord_WhenAssembling_ThenReturnsWord() {
        assertEquals(
                "CAFE",
                ReceiptTextAssembler.assemble(Collections.singletonList(new ReceiptWord("CAFE", 0, 0))).trim()
        );
    }

    /**
     * Reports an empty receipt when there are no words.
     */
    @Test
    public void testMissingWords_WhenAssembling_ThenThrowsEmptyReceiptException() {
        assertThrows(EmptyReceiptException.class, () -> ReceiptTextAssembler.assemble(null));
        assertThrows(EmptyReceiptException.class, () -> ReceiptTextAssembler.assemble(Collections.emptyList()));
    }

    /**
     * Rejects null words and words with no text.
     */
    @Test
    public void testNullWordOrText_WhenProcessing_ThenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReceiptTextAssembler.assemble(Collections.singletonList(null)));
        assertThrows(NullPointerException.class, () -> new ReceiptWord(null, 0, 0));
    }

    /**
     * Words from a cropped image can have negative positions and still sort
     * correctly.
     */
    @Test
    public void testNegativeCoordinates_WhenAssembling_ThenReturnsReadingOrder() {
        List<ReceiptWord> words = Arrays.asList(
                new ReceiptWord("TOTAL", -20, -10),
                new ReceiptWord("5.00", 10, -10),
                new ReceiptWord("CAFE", -30, -30)
        );

        assertEquals("CAFE\nTOTAL 5.00", ReceiptTextAssembler.assemble(words));
    }

    /**
     * A very large vertical gap must not overflow and merge unrelated rows.
     */
    @Test
    public void testExtremeVerticalCoordinates_WhenAssembling_ThenKeepsRowsSeparate() {
        List<ReceiptWord> words = Arrays.asList(
                new ReceiptWord("BOTTOM", 0, Integer.MAX_VALUE),
                new ReceiptWord("TOP", 0, Integer.MIN_VALUE)
        );

        assertEquals("TOP\nBOTTOM", ReceiptTextAssembler.assemble(words));
    }
}
