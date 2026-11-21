package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

/**
 * Tests expense storage, lookup, and totals.
 */
public class ExpenseServiceTest {

    private Expense cafeExpense;
    private Expense bakeryExpense;
    private ExpenseService expenseService;
    private static final double AMOUNT_TOLERANCE = 0.000001;

    /**
     * Sets up an empty store and sample purchases for each test.
     */
    @Before
    public void setUp() {
        expenseService = new ExpenseService(new ExpensePersistenceStub(Collections.emptyList()));
        cafeExpense = expense("Cafe", "0.10");
        bakeryExpense = expense("Bakery", "0.20");
    }

    /**
     * Checks that an empty store has no expenses and a zero total.
     */
    @Test
    public void testEmptyStore_WhenReadingExpenses_ThenReturnsNoExpensesOrTotal() {
        List<Expense> expenses = expenseService.getExpenses();
        assertTrue(expenses.isEmpty());
        assertEquals(0.0, expenseService.getTotalSpent(expenses), AMOUNT_TOLERANCE);
        assertNull(expenseService.getExpense(cafeExpense.getId()));
    }

    /** Reads only the requested ID through the injected persistence interface. */
    @Test
    public void testSavedExpense_WhenLookingUpId_ThenDelegatesWithoutLoadingOtherExpenses() {
        ExpensePersistence persistence = mock(ExpensePersistence.class);
        Expense saved = cafeExpense.toBuilder().id(12).build();
        when(persistence.fetchExpense(saved.getId())).thenReturn(saved);

        assertSame(saved, new ExpenseService(persistence).getExpense(saved.getId()));
        verify(persistence, never()).fetchExpenses();
    }

    /**
     * Finds saved expenses by ID.
     */
    @Test
    public void testSavedPurchases_WhenLookingUpIds_ThenReturnsEachPurchase() {
        expenseService.addExpense(cafeExpense);
        expenseService.addExpense(bakeryExpense);

        assertEquals(2, expenseService.getExpenses().size());
        assertSame(cafeExpense, expenseService.getExpense(cafeExpense.getId()));
        assertSame(bakeryExpense, expenseService.getExpense(bakeryExpense.getId()));
    }

    /**
     * Checks that changing the returned list does not delete saved expenses.
     */
    @Test
    public void testFetchedList_WhenCleared_ThenStoredExpensesRemain() {
        expenseService.addExpense(cafeExpense);
        List<Expense> fetched = expenseService.getExpenses();

        fetched.clear();

        assertEquals(1, expenseService.getExpenses().size());
        assertSame(cafeExpense, expenseService.getExpense(cafeExpense.getId()));
    }

    /**
     * Removes one purchase without changing any other purchase.
     */
    @Test
    public void testSavedPurchases_WhenDeletingOne_ThenPreservesOtherPurchases() {
        expenseService.addExpense(cafeExpense);
        expenseService.addExpense(bakeryExpense);

        assertTrue(expenseService.deleteExpense(cafeExpense));

        List<Expense> expenses = expenseService.getExpenses();
        assertEquals(1, expenses.size());
        assertNull(expenseService.getExpense(cafeExpense.getId()));
        assertSame(bakeryExpense, expenseService.getExpense(bakeryExpense.getId()));
        assertEquals(0.20, expenseService.getTotalSpent(expenses), AMOUNT_TOLERANCE);
    }

    /**
     * Returns false when the expense to delete is missing.
     */
    @Test
    public void testAbsentExpense_WhenDeleting_ThenReturnsFalseWithoutChangingStore() {
        assertFalse(expenseService.deleteExpense(cafeExpense));
        assertTrue(expenseService.getExpenses().isEmpty());
    }

    /**
     * Updates one expense without changing its ID.
     */
    @Test
    public void testSavedExpense_WhenUpdating_ThenReplacesOnlyMatchingRecord() {
        expenseService.addExpense(cafeExpense);
        expenseService.addExpense(bakeryExpense);

        Expense edited = cafeExpense.toBuilder()
                .merchant("Cafe edited")
                .amount("1.50")
                .category(cafeExpense.getCategory())
                .notes("Corrected")
                .build();

        assertTrue(expenseService.updateExpense(edited));

        List<Expense> expenses = expenseService.getExpenses();
        assertEquals(2, expenses.size());
        assertSame(edited, expenseService.getExpense(cafeExpense.getId()));
        assertSame(bakeryExpense, expenseService.getExpense(bakeryExpense.getId()));
        assertEquals(1.70, expenseService.getTotalSpent(expenses), AMOUNT_TOLERANCE);
    }

    /**
     * Checks that updating a missing expense does not add it.
     */
    @Test
    public void testMissingExpense_WhenUpdating_ThenReturnsFalseWithoutAddingRecord() {
        assertFalse(expenseService.updateExpense(cafeExpense));
        assertTrue(expenseService.getExpenses().isEmpty());
    }

    /**
     * Checks that amounts such as 0.10 and 0.20 add up correctly.
     */
    @Test
    public void testDecimalAmounts_WhenCalculatingTotal_ThenReturnsExactSum() {
        expenseService.addExpense(cafeExpense);
        expenseService.addExpense(bakeryExpense);

        assertEquals(0.30, expenseService.getTotalSpent(expenseService.getExpenses()), 0.0);
    }

    /**
     * Checks that services using the same store see the same expenses.
     */
    @Test
    public void testSharedStore_WhenWritingThroughAnotherService_ThenChangesAreVisible() {
        ExpensePersistenceStub sharedStore = new ExpensePersistenceStub(Collections.emptyList());
        ExpenseService writingService = new ExpenseService(sharedStore);
        ExpenseService readingService = new ExpenseService(sharedStore);

        writingService.addExpense(cafeExpense);

        assertSame(cafeExpense, readingService.getExpense(cafeExpense.getId()));
        assertTrue(readingService.deleteExpense(cafeExpense));
        assertTrue(writingService.getExpenses().isEmpty());
    }

    /**
     * Rejects a missing store.
     */
    @Test
    public void testNullPersistence_WhenConstructingService_ThenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ExpenseService(null));
    }

    /**
     * Rejects null expenses without changing the store.
     */
    @Test
    public void testNullExpense_WhenCallingStorageOperations_ThenRejectsWithoutChangingStore() {
        assertThrows(NullPointerException.class, () -> expenseService.addExpense(null));
        assertThrows(NullPointerException.class, () -> expenseService.deleteExpense(null));
        assertThrows(NullPointerException.class, () -> expenseService.updateExpense(null));
        assertTrue(expenseService.getExpenses().isEmpty());
    }

    /**
     * The initial sample purchases have the total shown in the app
     * instructions.
     */
    @Test
    public void
            testSamplePurchases_WhenCalculatingTotal_ThenReturnsThirtySevenDollarsAndFiveCents() {
        ExpenseService sampleExpenseService = new ExpenseService(new ExpensePersistenceStub());

        List<Expense> expenses = sampleExpenseService.getExpenses();
        assertEquals(3, expenses.size());
        assertEquals(37.05, sampleExpenseService.getTotalSpent(expenses), AMOUNT_TOLERANCE);
    }

    /**
     * A fetched list keeps its old details after the stored expense is edited.
     */
    @Test
    public void testFetchedSnapshot_WhenUpdatingStoredExpense_ThenKeepsOriginalDetails() {
        expenseService.addExpense(cafeExpense);
        List<Expense> snapshot = expenseService.getExpenses();
        Expense edited
                = cafeExpense.toBuilder()
                        .merchant("Updated cafe")
                        .amount("5.0")
                        .category(cafeExpense.getCategory())
                        .notes("Changed")
                        .build();

        expenseService.updateExpense(edited);

        assertSame(cafeExpense, snapshot.get(0));
        assertEquals("Cafe", snapshot.get(0).getMerchantName());
        assertEquals(0.10, expenseService.getTotalSpent(snapshot), AMOUNT_TOLERANCE);
        assertSame(edited, expenseService.getExpense(cafeExpense.getId()));
        assertEquals(5.0, expenseService.getTotalSpent(expenseService.getExpenses()), AMOUNT_TOLERANCE);
    }

    /**
     * Saves the built expense with its exact category and returns the stored
     * object.
     */
    @Test
    public void testBuiltExpense_WhenSaving_ThenReturnsExpenseWithAssignedIdentity() {
        Category selected = new Category.CategoryBuilder().name("  Books  ").id(8).build();
        Expense expense = cafeExpense.toBuilder().category(selected).build();

        Expense saved = expenseService.addExpense(expense);

        assertSame(expense, saved);
        assertTrue(saved.getId() > 0);
        assertSame(selected, expenseService.getExpense(saved.getId()).getCategory());
    }

    /**
     * Signals a failed insert to the caller.
     */
    @Test
    public void testStorageFailure_WhenSaving_ThenPropagatesFailure() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService writingService = new ExpenseService(mockExpensePersistence);
        StorageException failure
                = new StorageException(
                        "Could not insert expense.", new IllegalStateException("Disk unavailable"));
        doThrow(failure).when(mockExpensePersistence).addExpense(cafeExpense);

        assertSame(
                failure,
                assertThrows(
                        StorageException.class,
                        () -> writingService.addExpense(cafeExpense)));
    }

    /**
     * Preserves the storage diagnostic for an already saved ID.
     */
    @Test
    public void testDuplicateIdentity_WhenSaving_ThenPropagatesFailure() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService writingService = new ExpenseService(mockExpensePersistence);
        Expense saved = cafeExpense.toBuilder().id(42).build();
        doThrow(new DuplicateEntryException()).when(mockExpensePersistence).addExpense(saved);

        assertThrows(DuplicateEntryException.class, () -> writingService.addExpense(saved));
    }

    /**
     * An edit of a record deleted since loading stays a failed update.
     */
    @Test
    public void testConcurrentDeletion_WhenEditing_ThenDoesNotReinsert() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService writingService = new ExpenseService(mockExpensePersistence);
        Expense edit = cafeExpense.toBuilder().id(42).amount("20.50").build();
        when(mockExpensePersistence.updateExpense(edit)).thenReturn(false);

        assertFalse(writingService.updateExpense(edit));
        verify(mockExpensePersistence, never()).addExpense(edit);
    }

    /**
     * Sends a storage failure back to the caller for both write operations.
     */
    @Test
    public void testStorageFailure_WhenEditingOrDeleting_ThenPropagatesFailure() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService writingService = new ExpenseService(mockExpensePersistence);
        Expense saved = cafeExpense.toBuilder().id(42).build();
        StorageException failure = new StorageException(
                "Database is read only.", new IllegalStateException("Read only"));
        when(mockExpensePersistence.updateExpense(saved)).thenThrow(failure);
        when(mockExpensePersistence.deleteExpense(saved)).thenThrow(failure);

        assertSame(
                failure,
                assertThrows(
                        StorageException.class, () -> writingService.updateExpense(saved)));
        assertSame(
                failure,
                assertThrows(
                        StorageException.class, () -> writingService.deleteExpense(saved)));
    }

    /**
     * Leaves unexpected read failures visible to the caller.
     */
    @Test
    public void testUnexpectedProgrammingFailure_WhenReading_ThenDoesNotConcealIt() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService readingService = new ExpenseService(mockExpensePersistence);
        when(mockExpensePersistence.fetchExpenses())
                .thenThrow(new IllegalStateException("Cannot read database"));

        assertThrows(IllegalStateException.class, readingService::getExpenses);
    }

    /**
     * Preserves the diagnostic for an unavailable store.
     */
    @Test
    public void testUnavailableStore_WhenReading_ThenPreservesDiagnosticFailure() {
        ExpensePersistence mockExpensePersistence = mock(ExpensePersistence.class);
        ExpenseService readingService = new ExpenseService(mockExpensePersistence);
        StorageException failure
                = new StorageException(
                        "Could not read expenses.",
                        new IllegalStateException("Database unavailable"));
        when(mockExpensePersistence.fetchExpenses()).thenThrow(failure);

        assertSame(
                failure, assertThrows(StorageException.class, readingService::getExpenses));
    }

    /**
     * Creates a sample purchase with a fixed date.
     */
    private Expense expense(String merchant, String amount) {
        return new Expense.ExpenseBuilder()
                .merchant(merchant)
                .amount(amount)
                .purchaseDate("2026-10-09")
                .category(new Category.CategoryBuilder().name("Food").id(1).build())
                .notes("")
                .build();
    }
}
