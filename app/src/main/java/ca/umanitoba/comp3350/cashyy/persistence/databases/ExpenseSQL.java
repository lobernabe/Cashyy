
package ca.umanitoba.comp3350.cashyy.persistence.databases;

public final class ExpenseSQL {

    public static final String TABLE_NAME = "expenses";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "merchant TEXT NOT NULL, " +
                    "purchase_date TEXT NOT NULL, " +
                    "amount REAL NOT NULL, " +
                    "category TEXT NOT NULL, " +
                    "notes TEXT, " +
                    "image_path TEXT" +
                    ")";

    public static final String FETCH_ALL =
            "SELECT id, merchant, purchase_date, amount, " +
                    "category, notes, image_path " +
                    "FROM " + TABLE_NAME;

    private ExpenseSQL() {}
}
