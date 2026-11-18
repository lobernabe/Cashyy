package ca.umanitoba.comp3350.cashyy;

import android.app.Application;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Sets up the expense store and services used by the app.
 */
public final class CashyyApplication extends Application {
    private ExpenseDBService expenseDBService;
    private ManualExpenseService manualExpenseService;
    private InsightService insightService;

    /**
     * Loads the sample data when the app starts. Reopening a screen does not reset it.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        expenseDBService = new ExpenseDBService(new ExpensePersistenceStub());
        manualExpenseService = new ManualExpenseService(expenseDBService);
        /// Use a fixed clock for testing purposes. In a real app, you would use Clock.systemDefaultZone().
        insightService = new InsightService(expenseDBService, Clock.fixed(Instant.parse("2023-01-01T00:00:00Z"), ZoneOffset.UTC));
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

    /**
     * Returns the spending insight service.
     */
    public InsightService getInsightService() {
        return insightService;
    }
}
