
package ca.umanitoba.comp3350.cashyy.persistence;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import androidx.sqlite.db.SupportSQLiteDatabase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDatabaseHelper;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.persistence.databases.ExpenseSQL;

public class ExpensePersistenceSQLite implements ExpensePersistence {

    private final ExpenseDatabaseHelper databaseHelper;

    public ExpensePersistenceSQLite(Context context) {
        databaseHelper = new ExpenseDatabaseHelper(context);
    }

    @Override
    public void addExpense(Expense expense) {
        addExpense(expense, null);
    }

    public void addExpense(Expense expense, String imagePath) {
        SupportSQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values = getValues(expense, imagePath);

        long id = db.insert(
                ExpenseSQL.TABLE_NAME,
                0,
                values
        );

        if (id == -1) {
            throw new IllegalStateException("Could not insert expense");
        }
    }

    @Override
    public List<Expense> fetchExpenses() {
        List<Expense> expenses = new ArrayList<>();

        SupportSQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(ExpenseSQL.FETCH_ALL)) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String merchant = cursor.getString(1);
                LocalDate date = LocalDate.parse(cursor.getString(2));
                double amount = cursor.getDouble(3);
                Category category =
                        new Category.CategoryBuilder(cursor.getString(4)).build();
                String notes = cursor.getString(5);
                String imagePath = cursor.getString(6);

                Expense expense = new Expense(
                        id,
                        merchant,
                        amount,
                        date,
                        category,
                        notes
                );
                if (imagePath != null && !imagePath.isEmpty()) {
                    expense.addReceiptUri(Uri.parse(imagePath));
                }
                expenses.add(expense);
            }
        }

        return expenses;
    }

    @Override
    public boolean deleteExpense(Expense expense) {
        SupportSQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        return db.delete(
                ExpenseSQL.TABLE_NAME,
                "id = ?",
                new String[]{String.valueOf(expense.getId())}
        ) > 0;
    }

    @Override
    public boolean updateExpense(Expense expense) {
        SupportSQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        return db.update(
                ExpenseSQL.TABLE_NAME,
                0,
                getValues(expense, expense.getReceiptUriString()),
                "id = ?",
                new String[]{String.valueOf(expense.getId())}
        ) > 0;
    }

    private ContentValues getValues(Expense expense, String imagePath) {
        ContentValues values = new ContentValues();

        values.put("merchant", expense.getMerchantName());
        values.put("purchase_date", expense.getPurchaseDate().toString());
        values.put("amount", expense.getAmount());
        values.put("category", expense.getCategory().toString());
        values.put("notes", expense.getNotes());
        values.put("image_path", imagePath);

        return values;
    }

    public void close() {
        databaseHelper.close();
    }
}
