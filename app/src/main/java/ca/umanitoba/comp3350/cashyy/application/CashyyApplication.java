package ca.umanitoba.comp3350.cashyy.application;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.sqlite.db.SupportSQLiteOpenHelper;

import java.time.Clock;

import ca.umanitoba.comp3350.cashyy.business.BudgetService;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptService;
import ca.umanitoba.comp3350.cashyy.persistence.BudgetPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistence;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistence;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultExpenses;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.BudgetPersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CashyyDatabaseFactory;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.CategoryPersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.sqlite.ExpensePersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.BudgetPersistenceStub;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.CategoryPersistenceStub;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.KeyboardViewHelper;

/**
 * Sets up the database and services used by the app.
 */
public class CashyyApplication extends Application {

    private static final boolean USE_FAKE_PERSISTENCE = false;

    private final ReceiptService receiptService = new ReceiptService();
    private CategoryService categoryService;
    private ExpenseService expenseService;
    private InsightService insightService;
    private BudgetService budgetService;

    @Override
    public void onCreate() {
        super.onCreate();

        setUpPersistence();
        KeyboardViewHelper.setUpKeyboardScrollHandling(this);
    }

    /**
     * Selects on-device SQLite by default or stub for local
     * development. Instrumentation overrides this method to use isolated
     * in-memory SQLite.
     */
    protected void setUpPersistence() {
        if (USE_FAKE_PERSISTENCE) {
            BudgetPersistenceStub budgets = new BudgetPersistenceStub();
            CategoryPersistence categories = new CategoryPersistenceStub(budgets);
            ExpensePersistence expenses = new ExpensePersistenceStub(
                    DefaultExpenses.create(categories.fetchCategories())
            );

            setUpServices(
                    expenses,
                    categories,
                    budgets
            );
        } else {
            SupportSQLiteOpenHelper databaseHelper =
                    CashyyDatabaseFactory.create(this);

            setUpServices(
                    new ExpensePersistenceSQLite(databaseHelper),
                    new CategoryPersistenceSQLite(databaseHelper),
                    new BudgetPersistenceSQLite(databaseHelper)
            );
        }
    }

    /**
     * Injects the selected persistence adapters into the business services.
     *
     * @param expenses storage adapter for expenses
     * @param categories storage adapter for category choices
     */
    protected final void setUpServices(
            ExpensePersistence expenses,
            CategoryPersistence categories,
            BudgetPersistence budgets
    ) {
        expenseService = new ExpenseService(expenses);
        categoryService = new CategoryService(categories);
        insightService = new InsightService(
                expenseService,
                categoryService,
                Clock.systemDefaultZone()
        );
        budgetService = new BudgetService(budgets);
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
     * Returns the app's budget service.
     */
    public BudgetService getBudgetService() {
        return budgetService;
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
