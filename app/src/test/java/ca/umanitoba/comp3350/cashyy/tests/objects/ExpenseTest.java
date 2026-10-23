package ca.umanitoba.comp3350.cashyy.tests.objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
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

    /**
     * Checks the saved fields and trims spaces around the merchant name.
     */
    @Test
    public void constructorRetainsValidDetails() {
        Expense expense = new Expense(" Walmart ", 12.25, PURCHASE_DATE,
                ExpenseCategory.SHOPPING, "Desk lamp");

        assertTrue(expense.getId() > 0);
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.25, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, expense.getPurchaseDate());
        assertEquals(ExpenseCategory.SHOPPING, expense.getCategory());
        assertEquals("Desk lamp", expense.getNotes());
    }

    /**
     * Allows a zero amount and empty notes.
     */
    @Test
    public void constructorAcceptsZeroAmountAndEmptyNotes() {
        Expense expense = new Expense("Library", 0.0, PURCHASE_DATE,
                ExpenseCategory.EDUCATION, "");

        assertEquals(0.0, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals("", expense.getNotes());
    }

    /**
     * Gives each new expense a different ID.
     */
    @Test
    public void separateExpensesHaveDistinctIds() {
        assertNotEquals(validExpense().getId(), validExpense().getId());
    }

    /**
     * Rejects missing and whitespace-only merchant names.
     */
    @Test
    public void constructorRejectsMissingMerchant() {
        String[] invalidNames = {null, "", "   "};

        for (String name : invalidNames) {
            assertThrows(InvalidMerchantNameException.class,
                    () -> new Expense(name, 1.0, PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        }
    }

    /**
     * Rejects negative amounts, NaN, and infinity.
     */
    @Test
    public void constructorRejectsInvalidAmount() {
        double[] invalidAmounts = {-0.01, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

        for (double amount : invalidAmounts) {
            assertThrows(InvalidAmountException.class,
                    () -> new Expense("Cafe", amount, PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        }
    }

    /**
     * Rejects a missing purchase date.
     */
    @Test
    public void constructorRejectsNullDate() {
        assertThrows(InvalidDateException.class,
                () -> new Expense("Cafe", 1.0, null, ExpenseCategory.FOOD, ""));
    }

    /**
     * Rejects a missing category.
     */
    @Test
    public void constructorRejectsNullCategory() {
        assertThrows(InvalidCategoryException.class,
                () -> new Expense("Cafe", 1.0, PURCHASE_DATE, null, ""));
    }

    /**
     * Allows empty notes but rejects null.
     */
    @Test
    public void constructorRejectsNullNotes() {
        assertThrows(InvalidNoteException.class,
                () -> new Expense("Cafe", 1.0, PURCHASE_DATE, ExpenseCategory.FOOD, null));
    }

    /**
     * Keeps the ID when editing and leaves the original expense unchanged.
     */
    @Test
    public void withDetailsPreservesIdentityWithoutMutatingOriginal() {
        Expense original = validExpense();
        LocalDate editedDate = PURCHASE_DATE.plusDays(1);

        Expense edited = original.withDetails("Bookshop", 20.50, editedDate,
                ExpenseCategory.EDUCATION, "Textbook");

        assertEquals(original.getId(), edited.getId());
        assertEquals("Bookshop", edited.getMerchantName());
        assertEquals(20.50, edited.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(editedDate, edited.getPurchaseDate());
        assertEquals(ExpenseCategory.EDUCATION, edited.getCategory());
        assertEquals("Textbook", edited.getNotes());
        assertEquals("Cafe", original.getMerchantName());
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(ExpenseCategory.FOOD, original.getCategory());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Validates edited details using the same rules as new expenses.
     */
    @Test
    public void withDetailsRejectsInvalidReplacement() {
        Expense original = validExpense();

        assertThrows(InvalidAmountException.class, () -> original.withDetails("Cafe", -1.0,
                PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
    }

    /**
     * Missing fields in an edited copy do not alter the original expense.
     */
    @Test
    public void withDetailsRejectsMissingFields() {
        Expense original = validExpense();

        assertThrows(InvalidMerchantNameException.class, () -> original.withDetails(null,
                1.0, PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        assertThrows(InvalidMerchantNameException.class, () -> original.withDetails("  ",
                1.0, PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        assertThrows(InvalidDateException.class, () -> original.withDetails("Cafe",
                1.0, null, ExpenseCategory.FOOD, ""));
        assertThrows(InvalidCategoryException.class, () -> original.withDetails("Cafe",
                1.0, PURCHASE_DATE, null, ""));
        assertThrows(InvalidNoteException.class, () -> original.withDetails("Cafe",
                1.0, PURCHASE_DATE, ExpenseCategory.FOOD, null));

        assertEquals("Cafe", original.getMerchantName());
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(PURCHASE_DATE, original.getPurchaseDate());
        assertEquals(ExpenseCategory.FOOD, original.getCategory());
        assertEquals("Lunch", original.getNotes());
    }

    /**
     * Edited amounts cannot be NaN or infinite.
     */
    @Test
    public void withDetailsRejectsNonFiniteAmounts() {
        Expense original = validExpense();
        double[] invalidAmounts = {Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY};

        for (double amount : invalidAmounts) {
            assertThrows(InvalidAmountException.class, () -> original.withDetails("Cafe",
                    amount, PURCHASE_DATE, ExpenseCategory.FOOD, ""));
        }
        assertEquals(4.50, original.getAmount(), AMOUNT_TOLERANCE);
    }

    /**
     * An edit can trim the merchant name and clear notes while keeping the same ID.
     */
    @Test
    public void withDetailsAllowsZeroAmountAndClearingNotes() {
        Expense original = validExpense();

        Expense edited = original.withDetails("  Library  ", 0.0, PURCHASE_DATE,
                ExpenseCategory.EDUCATION, "");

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
        return new Expense("Cafe", 4.50, PURCHASE_DATE, ExpenseCategory.FOOD, "Lunch");
    }
}
