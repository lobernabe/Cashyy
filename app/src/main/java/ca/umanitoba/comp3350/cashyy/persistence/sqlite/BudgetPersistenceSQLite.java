
package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.persistence.BudgetPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.CashyySQL;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Stores and retrieves monthly budgets in SQLite.
 */
public final class BudgetPersistenceSQLite implements BudgetPersistence {

    private static final long OVERALL_BUDGET_ID = -1L;

    private final SupportSQLiteOpenHelper databaseHelper;

    public BudgetPersistenceSQLite(SupportSQLiteOpenHelper databaseHelper) {
        this.databaseHelper = Objects.requireNonNull(
                databaseHelper,
                "Database helper must not be null."
        );
    }

    @Override
    public BigDecimal fetchOverallBudget(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");

        String sql = "SELECT amount FROM " + CashyySQL.TABLE_BUDGETS
                + " WHERE month = ? AND category_id = ?";

        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                sql,
                new Object[]{month.toString(), OVERALL_BUDGET_ID}
        )) {
            if (cursor.moveToFirst()) {
                return new BigDecimal(cursor.getString(0));
            }
            return null;
        } catch (SQLiteException | NumberFormatException exception) {
            throw new StorageException("Could not read overall budget.", exception);
        }
    }

    @Override
    public Map<Long, BigDecimal> fetchCategoryBudgets(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");

        Map<Long, BigDecimal> budgets = new LinkedHashMap<>();

        String sql = "SELECT budget.category_id, budget.amount FROM "
                + CashyySQL.TABLE_BUDGETS + " AS budget JOIN "
                + CashyySQL.CATEGORIES_TABLE_NAME + " AS category ON category.id = budget.category_id"
                + " WHERE budget.month = ? ORDER BY budget.category_id";

        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                sql,
                new Object[]{month.toString()}
        )) {
            while (cursor.moveToNext()) {
                budgets.put(
                        cursor.getLong(0),
                        new BigDecimal(cursor.getString(1))
                );
            }
        } catch (SQLiteException | NumberFormatException exception) {
            throw new StorageException("Could not read category budgets.", exception);
        }

        return budgets;
    }

    @Override
    public void saveOverallBudget(YearMonth month, BigDecimal amount) {
        saveBudget(month, OVERALL_BUDGET_ID, amount);
    }

    @Override
    public void saveCategoryBudget(
            YearMonth month,
            long categoryId,
            BigDecimal amount
    ) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        saveBudget(month, categoryId, amount);
    }

    private void saveBudget(
            YearMonth month,
            long categoryId,
            BigDecimal amount
    ) {
        Objects.requireNonNull(month, "Month must not be null.");
        Objects.requireNonNull(amount, "Amount must not be null.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Budget cannot be negative.");
        }

        ContentValues values = new ContentValues();
        values.put("month", month.toString());
        values.put("category_id", categoryId);
        values.put("amount", amount.toPlainString());

        try {
            long result = databaseHelper.getWritableDatabase().insert(
                    CashyySQL.TABLE_BUDGETS,
                    SQLiteDatabase.CONFLICT_REPLACE,
                    values
            );

            if (result < 0) {
                throw new StorageException("Could not save budget.", null);
            }
        } catch (SQLiteException exception) {
            throw new StorageException("Could not save budget.", exception);
        }
    }

    @Override
    public void deleteCategoryBudget(YearMonth month, long categoryId) {
        Objects.requireNonNull(month, "Month must not be null.");

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        try {
            databaseHelper.getWritableDatabase().delete(
                    CashyySQL.TABLE_BUDGETS,
                    "month = ? AND category_id = ?",
                    new String[]{
                            month.toString(),
                            Long.toString(categoryId)
                    }
            );
        } catch (SQLiteException exception) {
            throw new StorageException("Could not delete category budget.", exception);
        }
    }
}
