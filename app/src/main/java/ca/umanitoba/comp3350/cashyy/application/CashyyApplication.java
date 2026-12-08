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
        setUpKeyboardScrollHandling();
    }

    /**
     * pads ScrollViews across all activities when keyboard opens.
     */
    private void setUpKeyboardScrollHandling() {
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                View contentRoot = activity.findViewById(android.R.id.content);
                if (contentRoot != null) {
                    contentRoot.post(() -> applyKeyboardInsetsToScrollViews(activity, contentRoot));
                }
            }

            @Override public void onActivityStarted(@NonNull Activity a) {}
            @Override public void onActivityResumed(@NonNull Activity a) {}
            @Override public void onActivityPaused(@NonNull Activity a) {}
            @Override public void onActivityStopped(@NonNull Activity a) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}
            @Override public void onActivityDestroyed(@NonNull Activity a) {}
        });
    }

    private void applyKeyboardInsetsToScrollViews(Activity activity, View root) {
        if (root instanceof ScrollView || root instanceof NestedScrollView) {
            ViewGroup scrollContainer = (ViewGroup) root;
            scrollContainer.setClipToPadding(false);

            final int initialLeft = scrollContainer.getPaddingLeft();
            final int initialTop = scrollContainer.getPaddingTop();
            final int initialRight = scrollContainer.getPaddingRight();
            final int initialBottom = scrollContainer.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(scrollContainer, (v, insets) -> {
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                int keyboardHeight = Math.max(0, ime.bottom - systemBars.bottom);

                v.setPadding(
                        initialLeft,
                        initialTop,
                        initialRight,
                        initialBottom + keyboardHeight
                );

                if (keyboardHeight > 0) {
                    v.post(() -> scrollFocusedViewAboveKeyboard(activity, scrollContainer, ime.bottom));
                }

                return insets;
            });

            scrollContainer.getViewTreeObserver().addOnGlobalFocusChangeListener((oldFocus, newFocus) -> {
                if (newFocus != null && isDescendantOf(newFocus, scrollContainer)) {
                    WindowInsetsCompat rootInsets = ViewCompat.getRootWindowInsets(scrollContainer);
                    int imeBottom = rootInsets != null
                            ? rootInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                            : 0;
                    if (imeBottom > 0) {
                        scrollContainer.post(() ->
                                scrollFocusedViewAboveKeyboard(activity, scrollContainer, imeBottom));
                    }
                }
            });

            return;
        }

        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyKeyboardInsetsToScrollViews(activity, group.getChildAt(i));
            }
        }
    }

    private void scrollFocusedViewAboveKeyboard(Activity activity, ViewGroup scrollContainer, int imeBottom) {
        View focused = activity.getCurrentFocus();
        if (focused == null || !isDescendantOf(focused, scrollContainer)) {
            return;
        }

        int[] focusedLocation = new int[2];
        focused.getLocationOnScreen(focusedLocation);
        int focusedBottomOnScreen = focusedLocation[1] + focused.getHeight();

        int screenHeight = scrollContainer.getRootView().getHeight();
        int keyboardTopOnScreen = screenHeight - imeBottom;

        int marginPx = (int) (24 * scrollContainer.getResources().getDisplayMetrics().density);
        int overlap = (focusedBottomOnScreen + marginPx) - keyboardTopOnScreen;

        if (overlap > 0) {
            if (scrollContainer instanceof ScrollView) {
                ((ScrollView) scrollContainer).smoothScrollBy(0, overlap);
            } else if (scrollContainer instanceof NestedScrollView) {
                ((NestedScrollView) scrollContainer).smoothScrollBy(0, overlap);
            }
        }
    }

    private boolean isDescendantOf(View child, ViewGroup parent) {
        android.view.ViewParent current = child.getParent();
        while (current != null) {
            if (current == parent) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    /**
     * Selects on-device SQLite by default or stub for local
     * development. Instrumentation overrides this method to use isolated
     * in-memory SQLite.
     */
    protected void setUpPersistence() {
        if (USE_FAKE_PERSISTENCE) {
            CategoryPersistence categories = new CategoryPersistenceStub();
            ExpensePersistence expenses = new ExpensePersistenceStub(
                    DefaultExpenses.create(categories.fetchCategories())
            );

            setUpServices(
                    expenses,
                    categories,
                    new BudgetPersistenceStub()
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