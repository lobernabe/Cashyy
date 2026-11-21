package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteException;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.CashyySQL;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.DuplicateEntryException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores and retrieves expenses in SQLite.
 */
public final class ExpensePersistenceSQLite implements ExpensePersistence {

    private static final String SELECT_EXPENSES = String.format("""
            SELECT e.id, e.merchant, e.purchase_date, e.amount,
                   COALESCE(c.name, e.category), e.notes, e.image_path, e.category_id
            FROM %s AS e
            LEFT JOIN %s AS c ON e.category_id = c.id
            """, CashyySQL.EXPENSES_TABLE_NAME, CashyySQL.CATEGORIES_TABLE_NAME);

    private final SupportSQLiteOpenHelper databaseHelper;

    /**
     * Uses the database helper shared by both SQLite stores.
     */
    public ExpensePersistenceSQLite(SupportSQLiteOpenHelper databaseHelper) {
        Objects.requireNonNull(databaseHelper, "Database helper must not be null.");

        this.databaseHelper = databaseHelper;
    }

    /**
     * Inserts the expense, including its optional receipt, and assigns a new
     * storage ID.
     */
    @Override
    public void addExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        try {
            insertExpense(databaseHelper.getWritableDatabase(), expense);
        } catch (SQLiteConstraintException exception) {
            if (expense.getId() > 0 && fetchExpense(expense.getId()) != null) {
                throw new DuplicateEntryException();
            }
            throw new StorageException("Could not insert expense.", exception);
        } catch (SQLiteException exception) {
            throw new StorageException("Could not insert expense.", exception);
        }
    }

    /**
     * Inserts a record using the database already open during seeding or a
     * normal write.
     */
    static void insertExpense(SupportSQLiteDatabase database, Expense expense) {
        ContentValues values = expenseValues(expense);
        values.put("image_path", expense.getReceiptUriString());
        if (expense.getId() > 0) {
            values.put("id", expense.getId());
        }
        long id = database.insert(CashyySQL.EXPENSES_TABLE_NAME, SQLiteDatabase.CONFLICT_ABORT, values);
        if (id <= 0) {
            throw new StorageException("Could not insert expense.", null);
        }
        if (expense.getId() == 0) {
            expense.assignId(id);
        }
    }

    /**
     * Loads expense details, receipt references, and storage identities in ID
     * order.
     */
    @Override
    public List<Expense> fetchExpenses() {
        List<Expense> expenses = new ArrayList<>();
        try (Cursor cursor = databaseHelper.getReadableDatabase().query(SELECT_EXPENSES + "ORDER BY e.id")) {
            while (cursor.moveToNext()) {
                expenses.add(readExpense(cursor));
            }
        } catch (SQLiteException exception) {
            throw new StorageException("Could not read expenses.", exception);
        }
        return expenses;
    }

    /**
     * Returns the expense with this ID, or null if it is absent.
     */
    @Override
    public Expense fetchExpense(long id) {
        Expense expense = null;
        try (Cursor cursor = databaseHelper.getReadableDatabase()
                .query(SELECT_EXPENSES + "WHERE e.id = ?", new Object[]{id})) {
            if (cursor.moveToFirst()) {
                expense = readExpense(cursor);
            }
        } catch (SQLiteException exception) {
            throw new StorageException("Could not read expense.", exception);
        }
        return expense;
    }

    /**
     * Builds an expense from the columns in the shared read query.
     */
    private Expense readExpense(Cursor cursor) {
        Category category = new Category.CategoryBuilder()
                .name(cursor.getString(4))
                .id(cursor.getLong(7))
                .build();
        return new Expense.ExpenseBuilder()
                .id(cursor.getLong(0))
                .merchant(cursor.getString(1))
                .purchaseDate(cursor.getString(2))
                .amount(Double.toString(cursor.getDouble(3)))
                .category(category)
                .notes(cursor.getString(5))
                .receiptReference(cursor.getString(6))
                .build();
    }

    /**
     * Removes the expense with the supplied storage ID; returns false if it is
     * absent.
     */
    @Override
    public boolean deleteExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        try {
            return databaseHelper
                    .getWritableDatabase()
                    .delete(
                            CashyySQL.EXPENSES_TABLE_NAME,
                            "id = ?",
                            new String[]{Long.toString(expense.getId())}
                    )
                    > 0;
        } catch (SQLiteException exception) {
            throw new StorageException("Could not delete expense.", exception);
        }
    }

    /**
     * Updates stored details while preserving the existing receipt reference.
     */
    @Override
    public boolean updateExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be null.");

        try {
            return databaseHelper
                    .getWritableDatabase()
                    .update(
                            CashyySQL.EXPENSES_TABLE_NAME,
                            SQLiteDatabase.CONFLICT_ABORT,
                            expenseValues(expense),
                            "id = ?",
                            new String[]{Long.toString(expense.getId())})
                    > 0;
        } catch (SQLiteException exception) {
            throw new StorageException("Could not update expense.", exception);
        }
    }

    /**
     * Updates saved category labels within the caller's category write
     * transaction.
     */
    static void updateCategoryLabels(SupportSQLiteDatabase database, Category category) {
        ContentValues values = new ContentValues();
        values.put("category", category.getName());
        database.update(
                CashyySQL.EXPENSES_TABLE_NAME,
                SQLiteDatabase.CONFLICT_ABORT,
                values,
                "category_id = ?",
                new String[]{Long.toString(category.getId())});
    }

    /**
     * Maps editable expense details to SQL values, excluding identity and
     * receipt.
     */
    private static ContentValues expenseValues(Expense expense) {
        Category category = expense.getCategory();
        if (category.getId() == 0) {
            throw new StorageException("Save the expense category before storing its expense.", null);
        }

        ContentValues values = new ContentValues();
        values.put("merchant", expense.getMerchantName());
        values.put("purchase_date", expense.getPurchaseDate().toString());
        values.put("amount", expense.getAmount());
        values.put("category", category.getName());
        values.put("category_id", category.getId());
        values.put("notes", expense.getNotes());
        return values;
    }
}
