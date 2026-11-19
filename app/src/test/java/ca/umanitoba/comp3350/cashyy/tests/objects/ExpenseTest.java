package ca.umanitoba.comp3350.cashyy.tests.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

/**
 * Tests expense validation and edited copies.
 */
public class ExpenseTest {
    private static final LocalDate PURCHASE_DATE = LocalDate.of(2026, 10, 9);
    private static final double AMOUNT_TOLERANCE = 0.000001;

    private static final Category FOOD = new Category.CategoryBuilder("FOOD").build();
    private static final Category SHOPPING = new Category.CategoryBuilder("SHOPPING").build();
    private static final Category EDUCATION = new Category.CategoryBuilder("EDUCATION").build();

    /**
     * Checks the saved fields and trims spaces around the merchant name.
     */
    @Test
    public void testValidDetails_WhenConstructingExpense_ThenRetainsDetailsAndTrimsMerchant() {
        Expense expense = new Expense(" Walmart ", 12.25, PURCHASE_DATE,
                SHOPPING, "Desk lamp");

        assertTrue(expense.getId() > 0);
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.25, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, expense.getPurchaseDate());
        assertEquals(SHOPPING, expense.getCategory());
        assertEquals("Desk lamp", expense.getNotes());
    }

    /**
     * Allows a zero amount and empty notes.
     */
    @Test
    public void testZeroAmountAndEmptyNotes_WhenConstructingExpense_ThenAcceptsDetails() {
        Expense expense = new Expense("Library", 0.0, PURCHASE_DATE,
                EDUCATION, "");

        assertEquals(0.0, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals("", expense.getNotes());
    }

    /**
     * Gives each new expense a different ID.
     */
    @Test
    public void testSeparateExpenses_WhenConstructing_ThenAssignsDistinctIds() {
        assertNotEquals(validExpense().getId(), validExpense().getId());
    }

    /**
     * Rejects missing and whitespace-only merchant names.
     */
    @Test
    public void testMissingMerchant_WhenConstructingExpense_ThenThrowsInvalidMerchantNameException() {
        String[] invalidNames = {null, "", "   "};

        for (String name : invalidNames) {
            assertThrows(InvalidMerchantNameException.class,
                    () -> new Expense(name, 1.0, PURCHASE_DATE, FOOD, ""));
        }
    }

    /**
     * Rejects negative amounts, NaN, and infinity.
     */
    @Test
    public void testInvalidAmount_WhenConstructingExpense_ThenThrowsInvalidAmountException() {
        double[] invalidAmounts = {-0.01, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

        for (double amount : invalidAmounts) {
            assertThrows(InvalidAmountException.class,
                    () -> new Expense("Cafe", amount, PURCHASE_DATE, FOOD, ""));
        }
    }

    /**
     * Rejects a missing purchase date.
     */
    @Test
    public void testNullDate_WhenConstructingExpense_ThenThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class,
                () -> new Expense("Cafe", 1.0, null, FOOD, ""));
    }

    /**
     * Rejects a missing category.
     */
    @Test
    public void testNullCategory_WhenConstructingExpense_ThenThrowsInvalidCategoryException() {
        assertThrows(InvalidCategoryException.class,
                () -> new Expense("Cafe", 1.0, PURCHASE_DATE, null, ""));
    }

    /**
     * Allows empty notes but rejects null.
     */
    @Test
    public void testNullNotes_WhenConstructingExpense_ThenThrowsInvalidNoteException() {
        assertThrows(InvalidNoteException.class,
                () -> new Expense("Cafe", 1.0, PURCHASE_DATE, FOOD, null));
    }

    /**
     * Keeps the ID when editing and leaves the original expense unchanged.
     */
    @Test
    public void testValidReplacement_WhenEditingDetails_ThenPreservesIdAndOriginal() {
        Expense original = validExpense();
        LocalDate editedDate = PURCHASE_DATE.plusDays(1);

        Expense edited = original.withDetails("Bookshop", 20.50, editedDate,
                EDUCATION, "Textbook");

        assertEquals(original.getId(), edited.getId());
        assertEquals("Bookshop", edited.getMerchantName());
        assertEquals(20.50, edited.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(editedDate, edited.getPurchaseDate());
        assertEquals(EDUCATION, edited.getCategory());
        assertEquals("Textbook", edited.getNotes());
        assertEquals("Cafe", original.getMerchantName());
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(FOOD, original.getCategory());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Validates edited details using the same rules as new expenses.
     */
    @Test
    public void testInvalidReplacement_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();

        assertThrows(InvalidAmountException.class, () -> original.withDetails("Cafe", -1.0,
                PURCHASE_DATE, FOOD, ""));
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
    }

    /**
     * Missing fields in an edited copy do not alter the original expense.
     */
    @Test
    public void testMissingFields_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();

        assertThrows(InvalidMerchantNameException.class, () -> original.withDetails(null,
                1.0, PURCHASE_DATE, FOOD, ""));
        assertThrows(InvalidMerchantNameException.class, () -> original.withDetails("  ",
                1.0, PURCHASE_DATE, FOOD, ""));
        assertThrows(InvalidDateException.class, () -> original.withDetails("Cafe",
                1.0, null, FOOD, ""));
        assertThrows(InvalidCategoryException.class, () -> original.withDetails("Cafe",
                1.0, PURCHASE_DATE, null, ""));
        assertThrows(InvalidNoteException.class, () -> original.withDetails("Cafe",
                1.0, PURCHASE_DATE, FOOD, null));

        assertEquals("Cafe", original.getMerchantName());
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(FOOD, original.getCategory());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Edited amounts cannot be NaN or infinite.
     */
    @Test
    public void testNonFiniteAmount_WhenEditingDetails_ThenRejectsWithoutChangingOriginal() {
        Expense original = validExpense();
        double[] invalidAmounts = {Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY};

        for (double amount : invalidAmounts) {
            assertThrows(InvalidAmountException.class, () -> original.withDetails("Cafe",
                    amount, PURCHASE_DATE, FOOD, ""));
        }
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
    }

    /**
     * An edit can trim the merchant name and clear notes while keeping the same ID.
     */
    @Test
    public void testZeroAmountAndEmptyNotes_WhenEditingDetails_ThenClearsNotesAndPreservesId() {
        Expense original = validExpense();

        Expense edited = original.withDetails("  Library  ", 0.0, PURCHASE_DATE,
                EDUCATION, "");

        assertEquals(original.getId(), edited.getId());
        assertEquals("Library", edited.getMerchantName());
        assertEquals(0.0, edited.getAmount(), AMOUNT_TOLERANCE);
        assertEquals("", edited.getNotes());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Creates a sample purchase with a fixed date.
     */
    private Expense validExpense() {
        return new Expense("Cafe", 4.50, PURCHASE_DATE, FOOD, "Lunch");
    }
}
