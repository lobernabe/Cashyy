package ca.umanitoba.comp3350.cashyy.persistence;

/**
 * SQLite table names and schema for expenses and categories.
 */
public final class CashyySQL {

    public static final String EXPENSES_TABLE_NAME = "expenses";
    public static final String CATEGORIES_TABLE_NAME = "categories";

    public static final String CREATE_EXPENSE_TABLE = "CREATE TABLE " + EXPENSES_TABLE_NAME + " ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "merchant TEXT NOT NULL,"
            + "purchase_date TEXT NOT NULL,"
            + "amount REAL NOT NULL,"
            + "category TEXT NOT NULL,"
            + "notes TEXT NOT NULL,"
            + "image_path TEXT,"
            + "category_id INTEGER NOT NULL,"
            + "FOREIGN KEY (category_id) REFERENCES categories(id)"
            + ")";

    public static final String CREATE_CATEGORIES_TABLE = "CREATE TABLE " + CATEGORIES_TABLE_NAME + " ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "name TEXT NOT NULL"
            + ")";

    /**
     * Utility class containing the SQL statements.
     */
    private CashyySQL() {
    }
}
