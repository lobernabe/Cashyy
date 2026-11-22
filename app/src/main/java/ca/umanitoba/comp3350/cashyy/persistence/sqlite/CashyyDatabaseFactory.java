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

    private static final int DB_VERSION = 3;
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

                        List<Category> categories = DefaultCategories.create();
                        for (Category category : categories) {
                            CategoryPersistenceSQLite.insertCategory(database, category);
                        }
                        for (Expense expense : DefaultExpenses.create(categories)) {
                            ExpensePersistenceSQLite.insertExpense(database, expense);
                        }
                    }

                    /**
                     * Schema migration when db version changes
                     */
                    @Override
                    public void onUpgrade(SupportSQLiteDatabase database, int oldVersion, int newVersion) {
                        // to keep things simple, we will just drop the tables and recreate them for new versions.
                        if ((oldVersion == 1 && newVersion == 2) || (oldVersion == 2 && newVersion == 3)) {
                            database.execSQL("DROP TABLE IF EXISTS " + CashyySQL.EXPENSES_TABLE_NAME);
                            database.execSQL("DROP TABLE IF EXISTS " + CashyySQL.CATEGORIES_TABLE_NAME);
                            onCreate(database);
                        }
                    }
                })
                .build();

        return new FrameworkSQLiteOpenHelperFactory().create(configuration);
    }
}
