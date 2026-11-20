package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Tests expense storage, lookup, and totals.
 */
public class ExpenseDBServiceTest {
    private static final double AMOUNT_TOLERANCE = 0.000001;
    private ExpenseDBService service;
    private Expense first;
    private Expense second;

    /**
     * Sets up an empty store and sample purchases for each test.
     */
    @Before
    public void setUp() {
        service = new ExpenseDBService(new ExpensePersistenceStub(Collections.emptyList()));
        first = expense("Cafe", 0.10);
        second = expense("Bakery", 0.20);
    }

    /**
     * Checks that an empty store has no expenses and a zero total.
     */
    @Test
    public void testEmptyStore_WhenReadingExpenses_ThenReturnsNoExpensesOrTotal() {
        assertTrue(service.getExpenses().isEmpty());
        assertEquals(0.0, service.getTotalSpent(), AMOUNT_TOLERANCE);
        assertNull(service.getExpense(first.getId()));
    }

    /**
     * Finds saved expenses by ID.
     */
    @Test
    public void testSavedPurchases_WhenLookingUpIds_ThenReturnsEachPurchase() {
        service.addExpense(first);
        service.addExpense(second);

        assertEquals(2, service.getExpenses().size());
        assertSame(first, service.getExpense(first.getId()));
        assertSame(second, service.getExpense(second.getId()));
    }

    /**
     * Checks that changing the returned list does not delete saved expenses.
     */
    @Test
    public void testFetchedList_WhenCleared_ThenStoredExpensesRemain() {
        service.addExpense(first);
        List<Expense> fetched = service.getExpenses();

        fetched.clear();

        assertEquals(1, service.getExpenses().size());
        assertSame(first, service.getExpense(first.getId()));
    }

    /**
     * Removes one purchase without changing any other purchase.
     */
    @Test
    public void testSavedPurchases_WhenDeletingOne_ThenPreservesOtherPurchases() {
        service.addExpense(first);
        service.addExpense(second);

        assertTrue(service.deleteExpense(first));

        assertEquals(1, service.getExpenses().size());
        assertNull(service.getExpense(first.getId()));
        assertSame(second, service.getExpense(second.getId()));
        assertEquals(0.20, service.getTotalSpent(), AMOUNT_TOLERANCE);
    }

    /**
     * Returns false when the expense to delete is missing.
     */
    @Test
    public void testAbsentExpense_WhenDeleting_ThenReturnsFalseWithoutChangingStore() {
        assertFalse(service.deleteExpense(first));
        assertTrue(service.getExpenses().isEmpty());
    }

    /**
     * Updates one expense without changing its ID.
     */
    @Test
    public void testSavedExpense_WhenUpdating_ThenReplacesOnlyMatchingRecord() {
        service.addExpense(first);
        service.addExpense(second);
        Expense edited = first.withDetails("Cafe edited", 1.50,
                first.getPurchaseDate(), first.getCategory(), "Corrected");

        assertTrue(service.updateExpense(edited));

        assertEquals(2, service.getExpenses().size());
        assertSame(edited, service.getExpense(first.getId()));
        assertSame(second, service.getExpense(second.getId()));
        assertEquals(1.70, service.getTotalSpent(), AMOUNT_TOLERANCE);
    }

    /**
     * Checks that updating a missing expense does not add it.
     */
    @Test
    public void testMissingExpense_WhenUpdating_ThenReturnsFalseWithoutAddingRecord() {
        assertFalse(service.updateExpense(first));
        assertTrue(service.getExpenses().isEmpty());
    }

    /**
     * Checks that amounts such as 0.10 and 0.20 add up correctly.
     */
    @Test
    public void testDecimalAmounts_WhenCalculatingTotal_ThenReturnsExactSum() {
        service.addExpense(first);
        service.addExpense(second);

        assertEquals(0.30, service.getTotalSpent(), 0.0);
    }

    /**
     * Checks that services using the same store see the same expenses.
     */
    @Test
    public void testSharedStore_WhenWritingThroughAnotherService_ThenChangesAreVisible() {
        ExpensePersistenceStub shared = new ExpensePersistenceStub(Collections.emptyList());
        ExpenseDBService writer = new ExpenseDBService(shared);
        ExpenseDBService reader = new ExpenseDBService(shared);

        writer.addExpense(first);

        assertSame(first, reader.getExpense(first.getId()));
        assertTrue(reader.deleteExpense(first));
        assertTrue(writer.getExpenses().isEmpty());
    }

    /**
     * Rejects a missing store.
     */
    @Test
    public void testNullPersistence_WhenConstructingService_ThenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ExpenseDBService(null));
    }

    /**
     * Rejects null expenses without changing the store.
     */
    @Test
    public void testNullExpense_WhenCallingStorageOperations_ThenRejectsWithoutChangingStore() {
        assertThrows(NullPointerException.class, () -> service.addExpense(null));
        assertThrows(NullPointerException.class, () -> service.deleteExpense(null));
        assertThrows(NullPointerException.class, () -> service.updateExpense(null));
        assertTrue(service.getExpenses().isEmpty());
    }

    /**
     * The initial sample purchases have the total shown in the app instructions.
     */
    @Test
    public void testSamplePurchases_WhenCalculatingTotal_ThenReturnsThirtySevenDollarsAndFiveCents() {
        ExpenseDBService samples = new ExpenseDBService(new ExpensePersistenceStub());

        assertEquals(3, samples.getExpenses().size());
        assertEquals(37.05, samples.getTotalSpent(), AMOUNT_TOLERANCE);
    }

    /**
     * A fetched list keeps its old details after the stored expense is edited.
     */
    @Test
    public void testFetchedSnapshot_WhenUpdatingStoredExpense_ThenKeepsOriginalDetails() {
        service.addExpense(first);
        List<Expense> snapshot = service.getExpenses();
        Expense edited = first.withDetails("Updated cafe", 5.0, first.getPurchaseDate(),
                first.getCategory(), "Changed");

        service.updateExpense(edited);

        assertSame(first, snapshot.get(0));
        assertEquals("Cafe", snapshot.get(0).getMerchantName());
        assertSame(edited, service.getExpense(first.getId()));
        assertEquals(5.0, service.getTotalSpent(), AMOUNT_TOLERANCE);
    }

    /**
     * Creates a sample purchase with a fixed date.
     */
    private Expense expense(String merchant, double amount) {
        return new Expense(merchant, amount, LocalDate.of(2026, 10, 9),
                new Category.CategoryBuilder("FOOD").build(), "");
    }
}
