package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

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

import java.util.List;
import java.util.UUID;

/**
 * Exercises the expense service against real SQLite storage.
 */
@RunWith(AndroidJUnit4.class)
public class ExpensePersistenceSQLiteTest {

    /**
     * Checks that writes survive reopening and defaults are seeded only once.
     */
    @Test
    public void testStoredChanges_WhenReopening_ThenSurviveWithoutReseeding() {
        Context context = ApplicationProvider.getApplicationContext();
        String databaseName = "expense-reopen-" + UUID.randomUUID() + ".db";
        long savedId;
        long deletedId;
        long categoryId;
        try {
            try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, databaseName)) {
                ExpenseService expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
                CategoryService categoryService = new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
                Category category = categoryService.addCategory(new Category.CategoryBuilder().name("Equipment").build());
                categoryId = category.getId();
                Expense deletedExpense = expenseService.getExpenses().get(0);
                deletedId = deletedExpense.getId();
                assertTrue(expenseService.deleteExpense(deletedExpense.getId()));

                Expense expense = expenseService.addExpense(expenseBuilder(category)
                        .receiptReference("content://receipts/1")
                        .build());
                savedId = expense.getId();
                assertTrue(expenseService.updateExpense(expense.toBuilder().amount("9.50").build()));
            }

            try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, databaseName)) {
                ExpenseService expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
                Expense reopened = expenseService.getExpense(savedId);
                assertEquals(categoryId, reopened.getCategory().getId());
                assertEquals("Equipment", reopened.getCategory().getName());
                assertEquals(9.50, reopened.getAmount(), 0.0);
                assertEquals("content://receipts/1", reopened.getReceiptUriString());
                assertNull(expenseService.getExpense(deletedId));
                List<Expense> expenses = expenseService.getExpenses();
                assertEquals(3, expenses.size());
                assertEquals(38.05, expenseService.getTotalSpent(expenses), 0.0);
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    /** An upgrade discards legacy expenses and seeds a fresh version-2 database. */
    @Test
    public void testVersion1Database_WhenUpgradingToVersion2_ThenRecreatesAndSeedsTables() {
        Context context = ApplicationProvider.getApplicationContext();
        String databaseName = "expense-upgrade-" + UUID.randomUUID() + ".db";
        long oldExpenseId = 42;
        try {
            try (SQLiteDatabase database = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)) {
                database.execSQL("CREATE TABLE expenses (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + " merchant TEXT NOT NULL, purchase_date TEXT NOT NULL, amount REAL NOT NULL,"
                        + " category TEXT NOT NULL, notes TEXT, image_path TEXT)");
                database.execSQL("INSERT INTO expenses (id, merchant, purchase_date, amount, category)"
                        + " VALUES (?, 'Original shop', '2026-10-12', 9.50, 'Shopping')",
                        new Object[]{oldExpenseId});
                database.setVersion(1);
            }

            try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, databaseName)) {
                assertEquals(2, databaseHelper.getReadableDatabase().getVersion());
                ExpensePersistenceSQLite expenses = new ExpensePersistenceSQLite(databaseHelper);
                assertNull(expenses.fetchExpense(oldExpenseId));
                List<Expense> samples = expenses.fetchExpenses();
                assertEquals(3, samples.size());
                assertTrue(samples.get(0).getCategory().getId() > 0);
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    /**
     * Distinguishes duplicate expense IDs from categories that have never been
     * saved.
     */
    @Test
    public void testInvalidWrites_WhenSaving_ThenReportTheCorrectFailure() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            ExpenseService expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
            Expense stored = expenseService.getExpenses().get(0);
            Category unsavedCategory = new Category.CategoryBuilder().name("Unknown").build();

            assertThrows(DuplicateEntryException.class, () -> expenseService.addExpense(stored));
            assertThrows(StorageException.class, () -> expenseService.addExpense(expenseBuilder(unsavedCategory).build()));
            assertThrows(StorageException.class, () -> expenseService.updateExpense(stored.toBuilder().category(unsavedCategory).build()));
            assertEquals(3, expenseService.getExpenses().size());
        }
    }

    /** An explicit expense ID is used for both lookup and deletion. */
    @Test
    public void testExplicitExpenseId_WhenSavingAndDeleting_ThenMatchesOnlyThatId() {
        Context context = ApplicationProvider.getApplicationContext();
        try (SupportSQLiteOpenHelper databaseHelper = CashyyDatabaseFactory.create(context, null)) {
            ExpensePersistenceSQLite expenses = new ExpensePersistenceSQLite(databaseHelper);
            Category category = expenses.fetchExpenses().get(0).getCategory();
            Expense expense = expenseBuilder(category).id(42).build();
            expenses.addExpense(expense);

            assertEquals("Hardware Shop", expenses.fetchExpense(42).getMerchantName());
            assertTrue(expenses.deleteExpense(expense.getId()));
            assertFalse(expenses.deleteExpense(expense.getId()));
            assertFalse(expenses.updateExpense(expense));
            assertNull(expenses.fetchExpense(42));
        }
    }

    /**
     * Supplies valid expense inputs for write and reopen checks.
     */
    private Expense.ExpenseBuilder expenseBuilder(Category category) {
        return new Expense.ExpenseBuilder()
                .merchant("Hardware Shop")
                .amount("8.00")
                .purchaseDate("2026-10-12")
                .category(category);
    }
}
