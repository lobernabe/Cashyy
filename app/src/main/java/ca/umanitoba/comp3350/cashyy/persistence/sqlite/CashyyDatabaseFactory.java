package ca.umanitoba.comp3350.cashyy.persistence.sqlite;

import android.content.Context;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.CashyySQL;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultCategories;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultExpenses;

import java.util.List;

/**
 * Creates the shared SQLite database for categories and expenses.
 */
public final class CashyyDatabaseFactory {

    // Forces a reset on installs that the skipped upgrade already marked as version 3.
    private static final int DB_VERSION = 6;
    private static final String DATABASE_NAME = "cashyy.db";

    /**
     * Creates helpers through the factory methods.
     */
    private CashyyDatabaseFactory() {
    }

    /**
     * Configures a helper for the app's on-device database.
     */
    public static SupportSQLiteOpenHelper create(Context context) {
        return create(context, DATABASE_NAME);
    }

    /**
     * Uses an isolated in-memory database when the supplied name is null.
     */
    public static SupportSQLiteOpenHelper create(Context context, String databaseName) {
        SupportSQLiteOpenHelper.Configuration configuration = SupportSQLiteOpenHelper.Configuration
                .builder(context.getApplicationContext())
                .name(databaseName)
                .callback(new SupportSQLiteOpenHelper.Callback(DB_VERSION) {
                    /**
                     * Creates and seeds both tables on first use.
                     */
                    @Override
                    public void onCreate(SupportSQLiteDatabase database) {
                        database.execSQL(CashyySQL.CREATE_CATEGORIES_TABLE);
                        database.execSQL(CashyySQL.CREATE_EXPENSE_TABLE);
                        database.execSQL(CashyySQL.CREATE_BUDGETS_TABLE);

                        List<Category> categories = DefaultCategories.create();
                        for (Category category : categories) {
                            CategoryPersistenceSQLite.insertCategory(database, category);
                        }
                        for (Expense expense : DefaultExpenses.create(categories)) {
                            ExpensePersistenceSQLite.insertExpense(database, expense);
                        }
                    }

                    /**
                     * Resets saved data and seeds the latest schema on every upgrade.
                     */
                    @Override
                    public void onUpgrade(
                            SupportSQLiteDatabase db,
                            int oldVersion,
                            int newVersion
                    ) {
                        db.execSQL("DROP TABLE IF EXISTS budgets");
                        db.execSQL("DROP TABLE IF EXISTS expenses");
                        db.execSQL("DROP TABLE IF EXISTS categories");

                        db.execSQL(CashyySQL.CREATE_CATEGORIES_TABLE);
                        db.execSQL(CashyySQL.CREATE_EXPENSE_TABLE);
                        db.execSQL(CashyySQL.CREATE_BUDGETS_TABLE);

                        List<Category> categories = DefaultCategories.create();

                        for (Category category : categories) {
                            CategoryPersistenceSQLite.insertCategory(db, category);
                        }

                        for (Expense expense : DefaultExpenses.create(categories)) {
                            ExpensePersistenceSQLite.insertExpense(db, expense);
                        }
                    }
                }).build();

        return new FrameworkSQLiteOpenHelperFactory().create(configuration);
    }
}
