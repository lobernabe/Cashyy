package ca.umanitoba.comp3350.cashyy.application;

import android.app.Application;

import androidx.sqlite.db.SupportSQLiteOpenHelper;

import java.time.Clock;

import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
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
    private InsightService insightService;

    /**
     * Wires the application services to SQLite. The helper opens the database
     * on first access.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        setUpServices(createDatabaseHelper());
    }

    /**
     * Creates the helper for the on-device database. Instrumentation overrides
     * this factory to supply isolated in-memory SQLite.
     */
    protected SupportSQLiteOpenHelper createDatabaseHelper() {
        return CashyyDatabaseFactory.create(this);
    }

    /**
     * Wires each service to its own adapter backed by the same database.
     *
     * @param databaseHelper the helper shared by the expense and category
     * adapters
     */
    protected final void setUpServices(SupportSQLiteOpenHelper databaseHelper) {
        expenseService = new ExpenseService(new ExpensePersistenceSQLite(databaseHelper));
        categoryService = new CategoryService(new CategoryPersistenceSQLite(databaseHelper));
        insightService = new InsightService(expenseService, Clock.systemDefaultZone());
    }

    /**
     * @return whether Home should publish the bundled demonstration photos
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
     * Returns the service that summarizes the app's saved expenses.
     */
    public InsightService getInsightService() {
        return insightService;
    }

    /**
     * Returns the app's category service.
     */
    public CategoryService getCategoryService() {
        return categoryService;
    }
}
