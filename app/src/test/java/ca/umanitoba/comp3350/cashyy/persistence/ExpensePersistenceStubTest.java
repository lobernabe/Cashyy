package ca.umanitoba.comp3350.cashyy.persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Tests the in-memory store and its sample data.
 */
public class ExpensePersistenceStubTest {
    private static final Category FOOD = new Category.CategoryBuilder("FOOD").build();
    private static final Category EDUCATION = new Category.CategoryBuilder("EDUCATION").build();
    private static final Category TRANSPORTATION = new Category.CategoryBuilder("TRANSPORTATION").build();
    private static final Category OTHER = new Category.CategoryBuilder("OTHER").build();

    private ExpensePersistenceStub storage;
    private Expense expense;

    /**
     * Sets up an empty store and a sample purchase.
     */
    @Before
    public void setUp() {
        storage = new ExpensePersistenceStub(Collections.emptyList());
        expense = new Expense("Cafe", 4.50, LocalDate.of(2026, 10, 9),
                FOOD, "Lunch");
    }

    /**
     * Starts a new store with the default sample purchases.
     */
    @Test
    public void testModifiedDefaultStore_WhenStartingNewStore_ThenRestoresSampleData() {
        ExpensePersistenceStub firstSession = new ExpensePersistenceStub();
        List<Expense> initial = firstSession.fetchExpenses();
        assertEquals(3, initial.size());

        firstSession.addExpense(expense);
        firstSession.deleteExpense(initial.get(0));
        ExpensePersistenceStub newSession = new ExpensePersistenceStub();

        assertEquals(3, newSession.fetchExpenses().size());
        assertEquals(initial.get(0).getMerchantName(),
                newSession.fetchExpenses().get(0).getMerchantName());
        assertFalse(newSession.fetchExpenses().contains(expense));
    }

    /**
     * Changing the original list does not change the store.
     */
    @Test
    public void testInitialCollection_WhenCleared_ThenStoredExpensesRemain() {
        List<Expense> initial = new ArrayList<>();
        initial.add(expense);
        ExpensePersistenceStub seeded = new ExpensePersistenceStub(initial);

        initial.clear();

        assertEquals(1, seeded.fetchExpenses().size());
        assertSame(expense, seeded.fetchExpenses().get(0));
    }

    /**
     * Changing a returned list does not remove saved expenses.
     */
    @Test
    public void testFetchedCollection_WhenCleared_ThenStoredExpensesRemain() {
        storage.addExpense(expense);

        storage.fetchExpenses().clear();

        assertEquals(1, storage.fetchExpenses().size());
        assertSame(expense, storage.fetchExpenses().get(0));
    }

    /**
     * Rejects adding the same expense twice.
     */
    @Test
    public void testSavedExpense_WhenAddingSameObject_ThenRejectsDuplicate() {
        storage.addExpense(expense);

        assertThrows(DuplicateEntryException.class, () -> storage.addExpense(expense));
        assertEquals(1, storage.fetchExpenses().size());
    }

    /**
     * Rejects another expense object with an ID already in the store.
     */
    @Test
    public void testSavedExpense_WhenAddingEditedCopy_ThenRejectsDuplicateId() {
        Expense other = new Expense("Bookshop", 12.0, expense.getPurchaseDate(),
                EDUCATION, "");
        storage.addExpense(other);
        storage.addExpense(expense);
        Expense edited = expense.withDetails("Cafe edited", 5.0, expense.getPurchaseDate(),
                FOOD, "");

        assertThrows(DuplicateEntryException.class, () -> storage.addExpense(edited));
        List<Expense> records = storage.fetchExpenses();
        assertEquals(2, records.size());
        assertSame(other, records.get(0));
        assertSame(expense, records.get(1));
    }

    /**
     * Returns false when an expense has already been deleted.
     */
    @Test
    public void testSavedExpense_WhenDeletingTwice_ThenReportsPresence() {
        Expense other = new Expense("Bookshop", 12.0, expense.getPurchaseDate(),
                EDUCATION, "");
        storage.addExpense(other);
        storage.addExpense(expense);

        assertTrue(storage.deleteExpense(expense));
        assertFalse(storage.deleteExpense(expense));
        assertEquals(1, storage.fetchExpenses().size());
        assertSame(other, storage.fetchExpenses().get(0));
    }

    /**
     * Null purchases cannot enter storage or be deleted.
     */
    @Test
    public void testNullExpense_WhenCallingStoreOperations_ThenRejectsWithoutSaving() {
        assertThrows(NullPointerException.class, () -> storage.addExpense(null));
        assertThrows(NullPointerException.class, () -> storage.deleteExpense(null));
        assertThrows(NullPointerException.class, () -> storage.updateExpense(null));
        assertTrue(storage.fetchExpenses().isEmpty());
    }

    /**
     * Rejects null or duplicate expenses in the starting data.
     */
    @Test
    public void testInvalidInitialRecords_WhenConstructingStore_ThenRejectsRecords() {
        assertThrows(NullPointerException.class, () -> new ExpensePersistenceStub(null));
        assertThrows(NullPointerException.class,
                () -> new ExpensePersistenceStub(Collections.singletonList(null)));
        assertThrows(DuplicateEntryException.class,
                () -> new ExpensePersistenceStub(java.util.Arrays.asList(expense, expense)));
    }

    /**
     * Updates the expense with the matching ID without changing the list order.
     */
    @Test
    public void testSavedExpense_WhenUpdating_ThenPreservesPositionAndCount() {
        Expense other = new Expense("Bookshop", 12.0, expense.getPurchaseDate(),
                EDUCATION, "");
        Expense last = new Expense("Bus fare", 3.60, expense.getPurchaseDate(),
                TRANSPORTATION, "");
        storage.addExpense(other);
        storage.addExpense(expense);
        storage.addExpense(last);
        Expense edited = expense.withDetails("Edited cafe", 6.0, expense.getPurchaseDate(),
                FOOD, "");

        assertTrue(storage.updateExpense(edited));

        List<Expense> records = storage.fetchExpenses();
        assertEquals(3, records.size());
        assertSame(other, records.get(0));
        assertSame(edited, records.get(1));
        assertSame(last, records.get(2));
    }

    /**
     * Deletes by ID even when given an older copy of the expense.
     */
    @Test
    public void testEditedExpense_WhenDeletingOriginal_ThenRemovesMatchingId() {
        storage.addExpense(expense);
        storage.updateExpense(expense.withDetails("Edited cafe", 6.0, expense.getPurchaseDate(),
                FOOD, ""));

        assertTrue(storage.deleteExpense(expense));
        assertTrue(storage.fetchExpenses().isEmpty());
    }
    /**
     * Updating a missing ID must not add it or change another expense.
     */
    @Test
    public void testMissingExpense_WhenUpdating_ThenPreservesExistingRecords() {
        storage.addExpense(expense);
        Expense absent = new Expense("Missing", 2.0, expense.getPurchaseDate(),
                OTHER, "");

        assertFalse(storage.updateExpense(absent));
        assertEquals(1, storage.fetchExpenses().size());
        assertSame(expense, storage.fetchExpenses().get(0));
    }

    /**
     * Rejecting null operations must also preserve records that are already saved.
     */
    @Test
    public void testPopulatedStore_WhenRejectingNullOperations_ThenPreservesExistingRecords() {
        storage.addExpense(expense);

        assertThrows(NullPointerException.class, () -> storage.addExpense(null));
        assertThrows(NullPointerException.class, () -> storage.deleteExpense(null));
        assertThrows(NullPointerException.class, () -> storage.updateExpense(null));

        assertEquals(1, storage.fetchExpenses().size());
        assertSame(expense, storage.fetchExpenses().get(0));
    }

}
