package ca.umanitoba.comp3350.cashyy;

import android.app.Application;
import android.net.Uri;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistenceSQLite;

/**
 * Sets up the expense store and services used by the app.
 */
public final class CashyyApplication extends Application {
    private ExpenseDBService expenseDBService;
    private ManualExpenseService manualExpenseService;

    private Uri isAReceiptUri;
    private Uri isNotAReceiptUri;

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

    public void setReceiptSampleUris(Uri isAReceiptUri, Uri isNotAReceiptUri) {
        this.isAReceiptUri = isAReceiptUri;
        this.isNotAReceiptUri = isNotAReceiptUri;
    }

    public Uri getIsAReceiptUri() { return isAReceiptUri; }

    public Uri getIsNotAReceiptUri() { return isNotAReceiptUri; }
}
