package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests expense storage, lookup, and totals.
 */
public class ExpenseServiceTest {

    private Expense cafeExpense;
    private Expense bakeryExpense;
    private ExpensePersistence persistence;
    private ExpenseService expenseService;

    /**
     * Injects a mock store and supplies two sample purchases.
     */
    @Before
    public void setUp() {
        persistence = mock(ExpensePersistence.class);
        expenseService = new ExpenseService(persistence);
        cafeExpense = expense("Cafe", "0.10");
        bakeryExpense = expense("Bakery", "0.20");
    }

    /**
     * Checks that an empty store has no expenses and a zero total.
     */
    @Test
    public void testEmptyStore_WhenReadingExpenses_ThenReturnsNoExpensesOrTotal() {
        when(persistence.fetchExpenses()).thenReturn(Collections.emptyList());
        List<Expense> expenses = expenseService.getExpenses();
        assertTrue(expenses.isEmpty());
        assertEquals(new BigDecimal("0.00"), expenseService.getTotalSpent(expenses));
        assertNull(expenseService.getExpense(cafeExpense.getId()));
    }

    /**
     * Reads only the requested ID through the injected persistence interface.
     */
    @Test
    public void testSavedExpense_WhenLookingUpId_ThenDelegatesWithoutLoadingOtherExpenses() {
        Expense saved = cafeExpense.toBuilder().id(12).build();
        when(persistence.fetchExpense(saved.getId())).thenReturn(saved);

        assertSame(saved, expenseService.getExpense(saved.getId()));
        verify(persistence, never()).fetchExpenses();
    }

    /**
     * Finds saved expenses by ID.
     */
    @Test
    public void testSavedPurchases_WhenLookingUpIds_ThenReturnsEachPurchase() {
        Expense savedCafe = cafeExpense.toBuilder().id(12).build();
        Expense savedBakery = bakeryExpense.toBuilder().id(13).build();
        when(persistence.fetchExpenses()).thenReturn(List.of(savedCafe, savedBakery));
        when(persistence.fetchExpense(12)).thenReturn(savedCafe);
        when(persistence.fetchExpense(13)).thenReturn(savedBakery);

        assertEquals(2, expenseService.getExpenses().size());
        assertSame(savedCafe, expenseService.getExpense(12));
        assertSame(savedBakery, expenseService.getExpense(13));
    }

    /**
     * Checks that changing the returned list does not delete saved expenses.
     */
    @Test
    public void testFetchedList_WhenCleared_ThenStoredExpensesRemain() {
        ExpenseService serviceWithFake = new ExpenseService(new ExpensePersistenceStub(Collections.emptyList()));
        serviceWithFake.addExpense(cafeExpense);
        List<Expense> fetched = serviceWithFake.getExpenses();

        fetched.clear();

        assertEquals(1, serviceWithFake.getExpenses().size());
        assertSame(cafeExpense, serviceWithFake.getExpense(cafeExpense.getId()));
    }

    /**
     * Requests deletion of the selected ID through the store.
     */
    @Test
    public void testSavedExpense_WhenDeleting_ThenDelegatesOnlyItsId() {
        when(persistence.deleteExpense(12)).thenReturn(true);

        assertTrue(expenseService.deleteExpense(12));
        verify(persistence).deleteExpense(12);
        verify(persistence, never()).fetchExpenses();
    }

    /**
     * Returns the store's failure when the selected expense is missing.
     */
    @Test
    public void testAbsentExpense_WhenDeleting_ThenReturnsFalse() {
        when(persistence.deleteExpense(12)).thenReturn(false);

        assertFalse(expenseService.deleteExpense(12));
        verify(persistence).deleteExpense(12);
    }

    /**
     * Sends the replacement to storage with its original ID.
     */
    @Test
    public void testSavedExpense_WhenUpdating_ThenDelegatesReplacement() {
        Expense saved = cafeExpense.toBuilder().id(12).build();
        Expense edited = saved.toBuilder()
                .merchant("Cafe edited")
                .amount("1.50")
                .notes("Corrected")
                .build();
        when(persistence.updateExpense(edited)).thenReturn(true);

        assertTrue(expenseService.updateExpense(edited));
        assertEquals(saved.getId(), edited.getId());
        verify(persistence).updateExpense(edited);
    }

    /**
     * Checks that updating a missing expense does not add it.
     */
    @Test
    public void testMissingExpense_WhenUpdating_ThenReturnsFalseWithoutAddingRecord() {
        Expense missing = cafeExpense.toBuilder().id(12).build();
        when(persistence.updateExpense(missing)).thenReturn(false);

        assertFalse(expenseService.updateExpense(missing));
        verify(persistence, never()).addExpense(missing);
    }

    /**
     * Checks that amounts such as 0.10 and 0.20 add up correctly.
     */
    @Test
    public void testDecimalAmounts_WhenCalculatingTotal_ThenReturnsExactSum() {
        assertEquals(new BigDecimal("0.30"), expenseService.getTotalSpent(List.of(cafeExpense, bakeryExpense)));
        verifyNoInteractions(persistence);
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
        assertTrue(readingService.deleteExpense(cafeExpense.getId()));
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
        assertThrows(NullPointerException.class, () -> expenseService.updateExpense(null));
        verifyNoInteractions(persistence);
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
        assertEquals(new BigDecimal("37.05"), sampleExpenseService.getTotalSpent(expenses));
    }

    /**
     * A fetched list keeps its old details after the stored expense is edited.
     */
    @Test
    public void testFetchedSnapshot_WhenUpdatingStoredExpense_ThenKeepsOriginalDetails() {
        ExpenseService serviceWithFake = new ExpenseService(new ExpensePersistenceStub(Collections.emptyList()));
        serviceWithFake.addExpense(cafeExpense);
        List<Expense> snapshot = serviceWithFake.getExpenses();
        Expense edited
                = cafeExpense.toBuilder()
                        .merchant("Updated cafe")
                        .amount("5.0")
                        .category(cafeExpense.getCategory())
                        .notes("Changed")
                        .build();

        serviceWithFake.updateExpense(edited);

        assertSame(cafeExpense, snapshot.get(0));
        assertEquals("Cafe", snapshot.get(0).getMerchantName());
        assertEquals(new BigDecimal("0.10"), serviceWithFake.getTotalSpent(snapshot));
        assertSame(edited, serviceWithFake.getExpense(cafeExpense.getId()));
        assertEquals(new BigDecimal("5.00"), serviceWithFake.getTotalSpent(serviceWithFake.getExpenses()));
    }

    /**
     * Saves the built expense with its exact category and returns the stored
     * object.
     */
    @Test
    public void testBuiltExpense_WhenSaving_ThenReturnsExpenseWithAssignedIdentity() {
        Category selected = new Category.CategoryBuilder().name("  Books  ").id(8).build();
        Expense expense = cafeExpense.toBuilder().category(selected).build();
        doAnswer(invocation -> {
            Expense stored = invocation.getArgument(0);
            stored.assignId(12);
            return null;
        }).when(persistence).addExpense(expense);

        Expense saved = expenseService.addExpense(expense);

        assertSame(expense, saved);
        assertEquals(12, saved.getId());
        assertSame(selected, saved.getCategory());
        verify(persistence).addExpense(expense);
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
        when(mockExpensePersistence.deleteExpense(saved.getId())).thenThrow(failure);

        assertSame(
                failure,
                assertThrows(
                        StorageException.class, () -> writingService.updateExpense(saved)));
        assertSame(
                failure,
                assertThrows(
                        StorageException.class, () -> writingService.deleteExpense(saved.getId())));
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
     * Filters expense by category.
     */
    @Test
    public void testFetchExpensesFilteredByCategory_WhenMatchingCategory_ThenReturnsSubset() {
        Category restaurant = new Category.CategoryBuilder().name("restaurant").id(2).build();
        Category groceries = new Category.CategoryBuilder().name("groceries").id(3).build();

        Expense cafe = cafeExpense.toBuilder().category(restaurant).id(21).build();
        Expense bakery = bakeryExpense.toBuilder().category(groceries).id(22).build();

        when(persistence.fetchExpenses()).thenReturn(Arrays.asList(cafe, bakery));
        List<Expense> filtered = expenseService.getFilteredExpensesByCategory(restaurant);

        assertEquals(1, filtered.size());
        assertEquals("Cafe", filtered.get(0).getMerchantName());
    }

    /**
     * Filters expenses by date.
     */
    @Test
    public void testFetchExpensesFilteredByDate_WhenMatchingDate_ThenReturnsSubset() {
        Expense cafe = cafeExpense.toBuilder().purchaseDate("2026-12-07").build();
        Expense bakery = bakeryExpense.toBuilder().purchaseDate("2026-12-01").build();
        Expense walmart = expense("Walmart", "24.5").toBuilder().purchaseDate("2026-12-21").build();

        when(persistence.fetchExpenses()).thenReturn(Arrays.asList(cafe, bakery, walmart));
        List<Expense> filtered = expenseService.getFilteredExpensesByDate(
                LocalDate.parse("2026-12-05"),
                LocalDate.parse("2026-12-15")
        );

        assertEquals(1, filtered.size());
        assertEquals("Cafe", filtered.get(0).getMerchantName());
    }

    /**
     * Filtering by a date range with exact boundary dates includes matching expenses.
     */
    @Test
    public void testFetchExpensesFilteredByDate_WhenExactBoundaryDates_ThenIncludesInclusiveRange() {
        Expense cafe = cafeExpense.toBuilder().purchaseDate("2026-12-10").build();
        Expense bakery = bakeryExpense.toBuilder().purchaseDate("2026-12-15").build();

        when(persistence.fetchExpenses()).thenReturn(Arrays.asList(cafe, bakery));
        List<Expense> filtered = expenseService.getFilteredExpensesByDate(
                LocalDate.parse("2026-12-10"),
                LocalDate.parse("2026-12-15")
        );

        assertEquals(2, filtered.size());
    }

    /**
     * Filtering by category or date with no matching records returns an empty list.
     */
    @Test
    public void testFetchExpensesFiltered_WhenNoMatches_ThenReturnsEmptyList() {
        Category emptyCategory = new Category.CategoryBuilder().name("Unused").id(99).build();
        Expense cafe = cafeExpense.toBuilder().purchaseDate("2026-12-01").build();

        when(persistence.fetchExpenses()).thenReturn(Collections.singletonList(cafe));

        assertTrue(expenseService.getFilteredExpensesByCategory(emptyCategory).isEmpty());
        assertTrue(expenseService.getFilteredExpensesByDate(
                LocalDate.parse("2020-01-01"),
                LocalDate.parse("2020-01-02")
        ).isEmpty());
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
