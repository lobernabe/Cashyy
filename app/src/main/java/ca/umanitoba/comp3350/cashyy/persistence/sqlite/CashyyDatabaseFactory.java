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
import java.util.Locale;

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
                        List<Category> categories = createCategories(database);
                        database.execSQL(CashyySQL.CREATE_EXPENSE_TABLE);

                        for (Expense expense : DefaultExpenses.create(categories)) {
                            ExpensePersistenceSQLite.insertExpense(database, expense);
                        }
                    }

                    /**
                     * Migrates legacy SQLite records without reseeding
                     * expenses.
                     */
                    @Override
                    public void onUpgrade(SupportSQLiteDatabase database, int oldVersion, int newVersion) {
                        migrateExpenses(database, oldVersion);
                    }
                })
                .build();

        return new FrameworkSQLiteOpenHelperFactory().create(configuration);
    }

    /**
     * Inserts the same category data on a fresh install and a version 1
     * upgrade.
     */
    private static List<Category> createCategories(SupportSQLiteDatabase database) {
        database.execSQL(CashyySQL.CREATE_CATEGORIES_TABLE);
        List<Category> categories = DefaultCategories.create();
        for (Category category : categories) {
            CategoryPersistenceSQLite.insertCategory(database, category);
        }
        return categories;
    }

    /**
     * Preserves expenses, category links, and receipt references while changing
     * amount encoding.
     */
    private static void migrateExpenses(SupportSQLiteDatabase database, int oldVersion) {
        database.execSQL("ALTER TABLE expenses RENAME TO previous_expenses");
        if (oldVersion == 1) {
            createCategories(database);
            database.execSQL("""
                    INSERT INTO categories (name)
                    SELECT MIN(e.category) FROM previous_expenses e
                    WHERE NOT EXISTS (SELECT 1 FROM categories c WHERE c.name = e.category COLLATE NOCASE)
                    GROUP BY e.category COLLATE NOCASE
                    """);
        }
        database.execSQL(CashyySQL.CREATE_EXPENSE_TABLE);
        String categoryId = oldVersion == 1
                ? "(SELECT c.id FROM categories c WHERE c.name = e.category COLLATE NOCASE)"
                : "e.category_id";
        database.execSQL(String.format(Locale.ROOT, """
                INSERT INTO expenses (id, merchant, purchase_date, amount, category, notes, image_path, category_id)
                SELECT e.id, e.merchant, e.purchase_date, CAST(e.amount AS TEXT), e.category,
                       COALESCE(e.notes, ''), e.image_path, %s
                FROM previous_expenses e
                """, categoryId));
        database.execSQL("""
                INSERT INTO sqlite_sequence (name, seq)
                SELECT 'expenses', 0 WHERE NOT EXISTS (SELECT 1 FROM sqlite_sequence WHERE name = 'expenses')
                """);
        database.execSQL("""
                UPDATE sqlite_sequence
                SET seq = MAX(seq, COALESCE((SELECT seq FROM sqlite_sequence WHERE name = 'previous_expenses'), 0))
                WHERE name = 'expenses'
                """);
        database.execSQL("DROP TABLE previous_expenses");
    }
}
