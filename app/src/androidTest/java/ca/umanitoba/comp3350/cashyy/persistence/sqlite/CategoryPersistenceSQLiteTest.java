package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Exercises replacement of categories and historical labels in an isolated
 * SQLite database.
 */
@RunWith(AndroidJUnit4.class)
public class CategoryPersistenceSQLiteTest {

    /**
     * Updates a category by ID and preserves the last name after the category
     * is deleted.
     */
    @Test
    public void testReplacement_WhenRenamingOrDeleting_ThenRetainsExpenseHistory() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            CategoryPersistenceSQLite categoryPersistence = new CategoryPersistenceSQLite(databaseHelper);
            CategoryService categoryService = new CategoryService(categoryPersistence);
            ExpenseService expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
            Category original
                    = categoryService.addCategory(
                            new Category.CategoryBuilder().name("Travel").build());
            Expense saved
                    = expenseService.addExpense(
                            new Expense.ExpenseBuilder()
                                    .merchant("Train")
                                    .amount("20.00")
                                    .purchaseDate("2026-10-09")
                                    .category(original)
                                    .build());

            Category renamed = original.toBuilder().name("Holidays").build();
            assertTrue(categoryService.updateCategory(renamed));
            assertEquals("Travel", original.getName());
            assertEquals("Holidays", categoryPersistence.fetchCategory(original.getId()).getName());
            Expense afterRename = expenseService.getExpense(saved.getId());
            assertEquals(original.getId(), afterRename.getCategory().getId());
            assertEquals("Holidays", afterRename.getCategory().getName());
            assertTrue(expenseService.updateExpense(saved.toBuilder().amount("25.00").build()));

            assertTrue(categoryService.deleteCategory(original.getId()));
            assertNull(categoryPersistence.fetchCategory(original.getId()));
            Category missingReplacement = original.toBuilder().name("Unstored").build();
            assertFalse(categoryService.updateCategory(missingReplacement));
            Expense historical = expenseService.getExpense(saved.getId());
            assertEquals(original.getId(), historical.getCategory().getId());
            assertEquals("Holidays", historical.getCategory().getName());
        }
    }

    /**
     * SQLite preserves explicit IDs and rejects attempts to insert them again.
     */
    @Test
    public void testExplicitCategoryId_WhenInsertingDuplicate_ThenKeepsOriginal() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            CategoryPersistenceSQLite categories = new CategoryPersistenceSQLite(databaseHelper);
            Category original = new Category.CategoryBuilder().id(42).name("Equipment").build();
            categories.addCategory(original);

            Category duplicate = original.toBuilder().name("Duplicate").build();
            assertThrows(DuplicateEntryException.class, () -> categories.addCategory(duplicate));
            assertEquals("Equipment", categories.fetchCategory(42).getName());
            assertTrue(categories.deleteCategory(42));
            assertFalse(categories.deleteCategory(42));
        }
    }

    /**
     * Category changes roll back when updating an expense's saved label fails.
     */
    @Test
    public void testExpenseLabelFailure_WhenRenamingOrDeletingCategory_ThenKeepsStoredRecords() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            CategoryPersistenceSQLite categories = new CategoryPersistenceSQLite(databaseHelper);
            ExpensePersistenceSQLite expenses = new ExpensePersistenceSQLite(databaseHelper);
            Expense saved = expenses.fetchExpenses().get(0);
            Category original = saved.getCategory();
            databaseHelper.getWritableDatabase().execSQL("""
                    CREATE TRIGGER reject_expense_label
                    BEFORE UPDATE OF category ON expenses
                    BEGIN
                        SELECT RAISE(ABORT, 'Could not change expense label');
                    END
                    """);

            Category replacement = original.toBuilder().name("Renamed").build();
            assertThrows(StorageException.class, () -> categories.updateCategory(replacement));
            assertThrows(StorageException.class, () -> categories.deleteCategory(original.getId()));
            assertEquals(original.getName(), categories.fetchCategory(original.getId()).getName());
            assertEquals(original.getName(), expenses.fetchExpense(saved.getId()).getCategory().getName());
        }
    }

    /**
     * Both category queries and new writes report an unavailable table as a
     * storage failure.
     */
    @Test
    public void testUnavailableCategoryTable_WhenReadingOrAdding_ThenReportsStorageFailure() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            CategoryPersistenceSQLite categories = new CategoryPersistenceSQLite(databaseHelper);
            Category draft = new Category.CategoryBuilder().name("Equipment").build();
            databaseHelper.getWritableDatabase().execSQL("DROP TABLE categories");

            assertThrows(StorageException.class, categories::fetchCategories);
            assertThrows(StorageException.class, () -> categories.fetchCategory(1));
            assertThrows(StorageException.class, () -> categories.addCategory(draft));
            assertEquals(0, draft.getId());
        }
    }
}
