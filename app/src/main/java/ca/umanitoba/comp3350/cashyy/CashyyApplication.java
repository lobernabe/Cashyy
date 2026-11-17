package ca.umanitoba.comp3350.cashyy;

import android.app.Application;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.databases.ExpenseSQL;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Sets up the expense store and services used by the app.
 */
public final class CashyyApplication extends Application {
    private ExpenseDBService expenseDBService;
    private ManualExpenseService manualExpenseService;

    /**
     * Loads the sample data when the app starts. Reopening a screen does not reset it.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        expenseDBService = new ExpenseDBService(new ExpensePersistenceSQLite(this));
        manualExpenseService = new ManualExpenseService(expenseDBService);
    }

    /**
     * Returns the app's expense database service.
     */
    public ExpenseDBService getExpenseDBService() {
        return expenseDBService;
    }

    /**
     * Returns the app's expense entry service.
     */
    public ManualExpenseService getManualExpenseService() {
        return manualExpenseService;
    }
}
