package ca.umanitoba.comp3350.cashyy.application;

import android.app.Application;

import androidx.sqlite.db.SupportSQLiteOpenHelper;

import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptService;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CashyyDatabaseFactory;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CategoryPersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.ExpensePersistenceSQLite;

/**
 * Sets up the database and services used by the app.
 */
public class CashyyApplication extends Application {

    private final ReceiptService receiptService = new ReceiptService();
    private CategoryService categoryService;
    private ExpenseService expenseService;

    /**
     * Opens persistent storage. Defaults are inserted only when the database is
     * first created.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        setUpServices(createDatabaseHelper());
    }

    /**
     * Creates the helper for the production database.
     */
    protected SupportSQLiteOpenHelper createDatabaseHelper() {
        return CashyyDatabaseFactory.create(this);
    }

    /**
     * Wires each service to its own adapter backed by the same database.
     */
    protected final void setUpServices(SupportSQLiteOpenHelper databaseHelper) {
        expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
        categoryService = new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
    }

    /**
     * Controls demonstration-photo publication; instrumentation overrides this
     * to avoid side effects.
     */
    public boolean shouldInstallSampleReceipts() {
        return true;
    }

    /**
     * Returns the application-scoped receipt parsing service.
     */
    public ReceiptService getReceiptService() {
        return receiptService;
    }

    /**
     * Returns the app's expense service.
     */
    public ExpenseService getExpenseService() {
        return expenseService;
    }

    /**
     * Returns the app's category service.
     */
    public CategoryService getCategoryService() {
        return categoryService;
    }
}
