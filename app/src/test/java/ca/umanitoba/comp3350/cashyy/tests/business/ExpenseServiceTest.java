package ca.umanitoba.comp3350.cashyy.tests.business;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.CategoryPersistenceStub;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Tests expense entry, validation, and editing.
 */
public class ExpenseServiceTest {
    private static final double AMOUNT_TOLERANCE = 0.000001;
    private ExpenseDBService database;
    private CategoryService categoryService;
    private ManualExpenseService service;

    /**
     * Starts each test with its own empty store.
     */
    @Before
    public void setUp() {
        database = new ExpenseDBService(new ExpensePersistenceStub(Collections.emptyList()));
        categoryService = new CategoryService(new CategoryPersistenceStub());
        service = new ManualExpenseService(database, categoryService);
    }

    /** 
     * Saves one expense with all the entered details.
     */
    @Test
    public void testValidForm_WhenCreatingExpense_ThenStoresEnteredDetails() {
        Expense expense = service.createExpense(validForm());

        assertEquals(1, database.getExpenses().size());
        assertSame(expense, database.getExpense(expense.getId()));
        assertEquals("Walmart", expense.getMerchantName());
        assertEquals(12.67, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(LocalDate.of(2026, 10, 9), expense.getPurchaseDate());
        assertEquals(new Category.CategoryBuilder("SHOPPING").build(), expense.getCategory());
        assertEquals("Bought a lamp.", expense.getNotes());
    }

    /**
     * Allows zero amounts and empty notes.
     */
    @Test
    public void testZeroAmountAndEmptyNotes_WhenCreatingExpense_ThenStoresExpense() {
        String[] form = validForm();
        form[1] = "0.00";
        form[4] = "";

        Expense expense = service.createExpense(form);

        assertEquals(0.0, expense.getAmount(), AMOUNT_TOLERANCE);
        assertEquals("", expense.getNotes());
        assertEquals(1, database.getExpenses().size());
    }

    /**
     * Rejects forms that are missing the expected five fields.
     */
    @Test
    public void testMalformedForm_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.createExpense(null));
        assertThrows(IllegalArgumentException.class, () -> service.createExpense(new String[0]));
        assertThrows(IllegalArgumentException.class, () -> service.createExpense(new String[4]));
        assertThrows(IllegalArgumentException.class, () -> service.createExpense(new String[6]));
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Rejects a missing merchant without saving an expense.
     */
    @Test
    public void testInvalidMerchant_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        String[] invalidValues = {null, "", "   "};

        for (String value : invalidValues) {
            String[] form = validForm();
            form[0] = value;
            assertThrows(InvalidMerchantNameException.class, () -> service.createExpense(form));
        }
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Rejects missing, invalid, negative, and excessively large amounts.
     */
    @Test
    public void testInvalidAmount_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        String[] invalidValues = {null, "", "twelve dollars", "-0.01", "NaN",
                "Infinity", "-Infinity", "1e309"};

        for (String value : invalidValues) {
            String[] form = validForm();
            form[1] = value;
            assertThrows(InvalidAmountException.class, () -> service.createExpense(form));
        }
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Rejects incorrectly formatted dates and dates that do not exist.
     */
    @Test
    public void testInvalidDate_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        String[] invalidValues = {null, "", "2026-13-15", "2026-02-29",
                "2026-04-31", "09/10/26"};

        for (String value : invalidValues) {
            String[] form = validForm();
            form[2] = value;
            assertThrows(InvalidDateException.class, () -> service.createExpense(form));
        }
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Accepts a real leap day.
     */
    @Test
    public void testLeapDayInLeapYear_WhenCreatingExpense_ThenAcceptsDate() {
        String[] form = validForm();
        form[2] = "2024-02-29";

        assertEquals(LocalDate.of(2024, 2, 29), service.createExpense(form).getPurchaseDate());
    }

    /**
     * Rejects empty and unknown categories.
     */
    @Test
    public void testInvalidCategory_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        String[] invalidValues = {null, "", "INVALID_CATEGORY"};

        for (String value : invalidValues) {
            String[] form = validForm();
            form[3] = value;
            assertThrows(InvalidCategoryException.class, () -> service.createExpense(form));
        }
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Rejects null notes without saving an expense.
     */
    @Test
    public void testNullNotes_WhenCreatingExpense_ThenRejectsWithoutSaving() {
        String[] form = validForm();
        form[4] = null;

        assertThrows(InvalidNoteException.class, () -> service.createExpense(form));
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Updates the expense while keeping its ID.
     */
    @Test
    public void testValidEdit_WhenUpdatingExpense_ThenReplacesOneRecordWithSameId() {
        Expense original = service.createExpense(validForm());
        String[] updatedForm = {"Bookshop", "25.50", "2026-10-10", "EDUCATION", "Textbook"};

        Expense edited = service.updateExpense(original.getId(), updatedForm);

        assertEquals(1, database.getExpenses().size());
        assertEquals(original.getId(), edited.getId());
        assertSame(edited, database.getExpense(original.getId()));
        assertEquals("Bookshop", edited.getMerchantName());
        assertEquals(25.50, edited.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(LocalDate.of(2026, 10, 10), edited.getPurchaseDate());
        assertEquals(new Category.CategoryBuilder("EDUCATION").build(), edited.getCategory());
        assertEquals("Textbook", edited.getNotes());
        assertEquals("Walmart", original.getMerchantName());
    }

    /**
     * Leaves the original expense unchanged when an edit fails.
     */
    @Test
    public void testInvalidEdit_WhenUpdatingExpense_ThenPreservesOriginalRecord() {
        Expense original = service.createExpense(validForm());
        Class<?>[] exceptionTypes = {InvalidMerchantNameException.class, InvalidAmountException.class,
                InvalidDateException.class, InvalidCategoryException.class, InvalidNoteException.class};
        String[] invalidValues = {"", "-1", "2026-02-30", "UNKNOWN", null};

        for (int field = 0; field < invalidValues.length; field++) {
            String[] form = validForm();
            form[field] = invalidValues[field];
            assertInvalidEdit(exceptionTypes[field], original.getId(), form);
            assertEquals(1, database.getExpenses().size());
            assertSame(original, database.getExpense(original.getId()));
        }
    }

    /**
     * Does not add an expense when the ID being edited is missing.
     */
    @Test
    public void testMissingExpense_WhenEditing_ThenReturnsNullWithoutSaving() {
        Expense absent = new Expense("Absent", 1.0, LocalDate.of(2026, 10, 9),
                new Category.CategoryBuilder("OTHER").build(), "");

        assertNull(service.updateExpense(absent.getId(), validForm()));
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Rejects a missing database service.
     */
    @Test
    public void constructorRejectsNullDatabaseOrCategoryService() {
        assertThrows(NullPointerException.class, () -> new ManualExpenseService(null, categoryService));
        assertThrows(NullPointerException.class, () -> new ManualExpenseService(database, null));
    }

    /**
     * A malformed edit form leaves the saved expense unchanged.
     */
    @Test
    public void testMalformedForm_WhenEditingExpense_ThenPreservesOriginal() {
        Expense original = service.createExpense(validForm());
        String[][] forms = {null, new String[0], new String[4], new String[6]};

        for (String[] form : forms) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.updateExpense(original.getId(), form));
            assertEquals(1, database.getExpenses().size());
            assertSame(original, database.getExpense(original.getId()));
        }
    }

    /**
     * Missing IDs return null without trying to read the form.
     */
    @Test
    public void testMissingExpense_WhenEditingWithMalformedForm_ThenReturnsNullWithoutValidation() {
        Expense missing = new Expense("Missing", 1.0, LocalDate.of(2026, 10, 9),
                new Category.CategoryBuilder("OTHER").build(), "");

        assertNull(service.updateExpense(missing.getId(), null));
        assertNull(service.updateExpense(missing.getId(), new String[0]));
        assertTrue(database.getExpenses().isEmpty());
    }

    /**
     * Repeated edits keep the same ID and position without adding extra records.
     */
    @Test
    public void testRepeatedEdits_WhenUpdatingExpense_ThenPreservesOtherExpensesAndOrder() {
        Expense original = service.createExpense(validForm());
        Expense other = service.createExpense(validForm());
        String[] form = {"Updated merchant", "20.50", "2026-10-10", "FOOD", "Changed"};
        service.updateExpense(original.getId(), form);
        form[1] = "30.25";

        Expense latest = service.updateExpense(original.getId(), form);
        List<Expense> expenses = database.getExpenses();

        assertEquals(2, expenses.size());
        assertSame(latest, expenses.get(0));
        assertSame(other, expenses.get(1));
        assertEquals(original.getId(), latest.getId());
        assertEquals(30.25, latest.getAmount(), AMOUNT_TOLERANCE);
        assertEquals(42.92, database.getTotalSpent(), AMOUNT_TOLERANCE);
        assertEquals(12.67, original.getAmount(), AMOUNT_TOLERANCE);
    }

    /**
     * An edit cannot recreate an expense that has been deleted.
     */
    @Test
    public void testDeletedExpense_WhenEditing_ThenDoesNotReinsertRecord() {
        Expense deleted = service.createExpense(validForm());
        Expense remaining = service.createExpense(validForm());
        database.deleteExpense(deleted);

        assertNull(service.updateExpense(deleted.getId(), validForm()));
        assertEquals(1, database.getExpenses().size());
        assertSame(remaining, database.getExpenses().get(0));
    }

    /**
     * Invalid numeric edits leave the original amount and record unchanged.
     */
    @Test
    public void testInvalidNumericAmount_WhenEditingExpense_ThenPreservesOriginal() {
        Expense original = service.createExpense(validForm());
        String[] invalidAmounts = {null, "", "not a number", "NaN", "Infinity", "1e309"};

        for (String amount : invalidAmounts) {
            String[] form = validForm();
            form[1] = amount;
            assertThrows(InvalidAmountException.class,
                    () -> service.updateExpense(original.getId(), form));
            assertEquals(1, database.getExpenses().size());
            assertSame(original, database.getExpense(original.getId()));
            assertEquals(12.67, database.getTotalSpent(), AMOUNT_TOLERANCE);
        }
    }

    /**
     * Returns null if an expense disappears between lookup and saving the edit.
     */
    @Test
    public void testExpenseRemovedAfterLookup_WhenEditing_ThenDoesNotReinsertRecord() {
        Expense original = service.createExpense(validForm());
        ExpensePersistenceStub records = new ExpensePersistenceStub(
                Collections.singletonList(original));
        ExpensePersistence disappearingStore = new ExpensePersistence() {
            /**
             * Adds an expense to the test store.
             */
            @Override
            public void addExpense(Expense expense) {
                records.addExpense(expense);
            }

            /**
             * Adds an expense to the test store with receipt uri.
             */
            @Override
            public void addExpense(Expense expense, String uri) {
                records.addExpense(expense);
            }

            /**
             * Takes a snapshot before simulating deletion by another writer.
             */
            @Override
            public List<Expense> fetchExpenses() {
                List<Expense> snapshot = records.fetchExpenses();
                records.deleteExpense(original);
                return snapshot;
            }

            /**
             * Deletes the matching expense from the test store.
             *
             * @return true if the expense was removed, or false if it was not found
             */
            @Override
            public boolean deleteExpense(Expense expense) {
                return records.deleteExpense(expense);
            }

            /**
             * Updates the matching expense in the test store.
             *
             * @return true if the expense was updated, or false if it was not found
             */
            @Override
            public boolean updateExpense(Expense expense) {
                return records.updateExpense(expense);
            }
        };
        ManualExpenseService editingService = new ManualExpenseService(
                new ExpenseDBService(disappearingStore), categoryService);

        assertNull(editingService.updateExpense(original.getId(), validForm()));
        assertTrue(records.fetchExpenses().isEmpty());
        assertEquals("Walmart", original.getMerchantName());
    }

    /**
     * Checks that an invalid edit throws the expected exception.
     */
    private void assertInvalidEdit(Class<?> expectedType, long id, String[] form) {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.updateExpense(id, form));
        assertEquals(expectedType, exception.getClass());
    }

    /**
     * Returns sample form values for a test to change.
     */
    private String[] validForm() {
        return new String[]{"Walmart", "12.67", "2026-10-09", "SHOPPING", "Bought a lamp."};
    }
}
