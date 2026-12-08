package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ExpenseFilterHelper;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptImages;

import java.time.LocalDate;
import java.util.List;

/**
 * Shows saved expenses and lets the user view, edit, or delete them.
 */
public class ViewExpensesActivity extends BaseActivity {

    private ExpenseService expenseService;
    private CategoryService categoryService;
    private LinearLayout expenseList;
    private View filterChipLayout;
    private TextView expenseFilterOn;
    private ImageView clearFilterButton;
    private Expense selectedExpense;
    private View selectedRow;
    private TextView selectedExpenseView;
    private TextView selectedAmountView;
    private LinearLayout selectedRowActions;
    private TextView totalSpent;
    private TextView emptyExpenses;
    private Button goToManualExpenseButton;
    private Button goToScanExpenseButton;
    private Button goToInsightsButton;

    private Category activeCategory = null;
    private LocalDate activeStartDate = null;
    private LocalDate activeEndDate = null;

    /**
     * Sets up the expense list and its buttons.
     *
     * @param savedInstanceState previous activity state, or null on first
     * creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_expenses, R.id.main);
        View main = findViewById(R.id.main);
        expenseList = findViewById(R.id.expenseList);
        filterChipLayout = findViewById(R.id.filterChipLayout);
        expenseFilterOn = findViewById(R.id.expenseFilterOn);
        clearFilterButton = findViewById(R.id.clearFilterButton);
        totalSpent = findViewById(R.id.totalSpentAmount);
        emptyExpenses = findViewById(R.id.emptyExpenses);
        goToManualExpenseButton = findViewById(R.id.goToManualExpenseButton);
        goToScanExpenseButton = findViewById(R.id.goToScanExpenseButton);
        goToInsightsButton = findViewById(R.id.goToInsightsButton);

        expenseService = ((CashyyApplication) getApplication()).getExpenseService();
        categoryService = ((CashyyApplication) getApplication()).getCategoryService();
        clearExpenseSelection();
        main.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expensesHeader).setOnClickListener(view -> clearExpenseSelection());
        totalSpent.setOnClickListener(view -> clearExpenseSelection());
        findViewById(R.id.expenseScrollView).setOnClickListener(view -> clearExpenseSelection());
        expenseList.setClickable(true);
        expenseList.setOnClickListener(view -> clearExpenseSelection());
        goToManualExpenseButton.setOnClickListener(this::goToManualExpense);
        goToScanExpenseButton.setOnClickListener(this::goToScanExpense);
        goToInsightsButton.setOnClickListener(this::goToInsights);
        clearFilterButton.setOnClickListener(v -> displayExpenses());

        getWindow().setStatusBarColor(Color.TRANSPARENT);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);

        View header = findViewById(R.id.expensesHeader);
        int baseTopPadding = header.getPaddingTop();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            int topInset = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(
                    v.getPaddingLeft(),
                    baseTopPadding + topInset,
                    v.getPaddingRight(),
                    v.getPaddingBottom()
            );
            return insets;
        });

        ScrollView expenseScrollView = findViewById(R.id.expenseScrollView);
        View floatingBar = findViewById(R.id.expenseActionButtons);
        int baseScrollBottomPadding = expenseScrollView.getPaddingBottom();
        ViewGroup.MarginLayoutParams barParams =
                (ViewGroup.MarginLayoutParams) floatingBar.getLayoutParams();
        int baseBarBottomMargin = barParams.bottomMargin;

        // allow scrollview to render behind phone's navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sysBars.left, 0, sysBars.right, 0);

            // Lift the floating action bar above the transparent navigation bar
            barParams.bottomMargin = baseBarBottomMargin + sysBars.bottom;
            floatingBar.setLayoutParams(barParams);

            // Pad the ScrollView so the last expense card scrolls above both the nav bar and floating buttons
            expenseScrollView.setPadding(
                    expenseScrollView.getPaddingLeft(),
                    expenseScrollView.getPaddingTop(),
                    expenseScrollView.getPaddingRight(),
                    baseScrollBottomPadding + sysBars.bottom
            );

            return insets;
        });

        try {
            new ExpenseFilterHelper(
                    this,
                    expenseService,
                    categoryService,
                    this::displayFilteredExpenses
                    ).bind(findViewById(R.id.expenseFilterOptionsButton));
        } catch (StorageException exception) {
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Refreshes expenses and their total whenever the activity resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (activeCategory != null) {
                // check if activeCategory's name was changed.
                activeCategory = categoryService.getCategories().stream()
                        .filter(c -> c.getId() == activeCategory.getId())
                        .findFirst()
                        .orElse(activeCategory);
                List<Expense> filtered = expenseService.getFilteredExpensesByCategory(activeCategory);
                displayFilteredExpenses(filtered, String.format("Category: %s", activeCategory.getName()));
            } else if (activeStartDate != null && activeEndDate != null) {
                List<Expense> filtered = expenseService.getFilteredExpensesByDate(activeStartDate, activeEndDate);
                displayFilteredExpenses(filtered, String.format("Dates: %s to %s", activeStartDate, activeEndDate));
            } else {
                displayExpenses();
            }
        } catch (StorageException se) {
            Messages.storageLoadFailure(this, se);
        }
    }

    /**
     * Refreshes the list and total, clearing the current selection.
     */
    public void displayExpenses() {
        activeCategory = null;
        activeStartDate = null;
        activeEndDate = null;

        clearExpenseSelection();
        expenseList.removeAllViews();
        emptyExpenses.setVisibility(View.GONE);
        filterChipLayout.setVisibility(View.GONE);

        try {
            List<Expense> expenses = expenseService.getExpenses();
            totalSpent.setText(getString(R.string.total_spent_amount, expenseService.getTotalSpent(expenses)));
            emptyExpenses.setText(R.string.no_expenses_added);
            emptyExpenses.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
            for (Expense expense : expenses) {
                expenseList.addView(createExpenseRow(expense));
            }
        } catch (StorageException exception) {
            totalSpent.setText(R.string.total_spent_unavailable);
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Refreshes the expense list based on selected filter list.
     * @param expenses              list of filtered expenses.
     * @param filterDescription     string description of the filter to be shown as chipLayout.
     */
    public void displayFilteredExpenses(List<Expense> expenses, String filterDescription) {
        clearExpenseSelection();
        expenseList.removeAllViews();
        emptyExpenses.setVisibility(View.GONE);

        filterChipLayout.setVisibility(View.VISIBLE);
        expenseFilterOn.setText(filterDescription);

        totalSpent.setText(getString(R.string.total_spent_amount, expenseService.getTotalSpent(expenses)));
        emptyExpenses.setText(R.string.no_matching_expenses);
        emptyExpenses.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
        for (Expense expense : expenses) {
            expenseList.addView(createExpenseRow(expense));
        }
    }

    /**
     * Keeps active category filter updated.
     * @param category
     */
    public void updateActiveCategoryState(Category category) {
        this.activeCategory= category;
        this.activeStartDate= null;
        this.activeEndDate= null;
    }

    /**
     * Keeps active date filter updated (persisted).
     * @param startDate     start date of the filter
     * @param endDate       end date of filter
     */
    public void updateActiveDateState(LocalDate startDate, LocalDate endDate) {
        this.activeCategory= null;
        this.activeStartDate= startDate;
        this.activeEndDate= endDate;
    }

    /**
     * Creates an expense row with buttons to view, edit, or delete its details.
     *
     * @param expense the expense to show
     * @return the expense row
     */
    private void selectExpense(Expense expense, View row, TextView expenseView, TextView amountView, LinearLayout rowActions) {
        if (selectedExpenseView == expenseView) {
            clearExpenseSelection();
            return;
        }
        clearExpenseSelection();
        selectedExpense = expense;
        selectedRow = row;
        selectedExpenseView = expenseView;
        selectedAmountView = amountView;
        selectedRowActions = rowActions;

        if (row.getParent() instanceof ViewGroup) {
            AutoTransition transition = new AutoTransition();
            transition.setDuration(50); // Speed in milliseconds
            TransitionManager.beginDelayedTransition((ViewGroup) row.getParent(), transition);
        }

        row.setSelected(true);
        rowActions.setVisibility(View.VISIBLE);

        expenseView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        expenseView.setTextColor(ContextCompat.getColor(this, R.color.header_green));
        expenseView.setTextSize(20f);
    }

    /**
     * Creates an expense row with buttons to view, edit, or delete its details.
     *
     * @param expense the expense to show
     * @return the expense row
     */
    private View createExpenseRow(Expense expense) {
        View row = getLayoutInflater().inflate(R.layout.item_expense, expenseList, false);
        TextView merchantView = row.findViewById(R.id.expenseRowMerchant);
        TextView dateView = row.findViewById(R.id.expenseRowDate);
        TextView amountView = row.findViewById(R.id.expenseRowAmount);
        LinearLayout rowActions = row.findViewById(R.id.expenseRowActions);
        Button viewButton = row.findViewById(R.id.viewExpenseButton);
        Button rowEditButton = row.findViewById(R.id.editExpenseButton);
        Button rowDeleteButton = row.findViewById(R.id.deleteExpenseButton);

        merchantView.setText(expense.getMerchantName());
        dateView.setText(expense.getPurchaseDate() != null ? expense.getPurchaseDate().toString() : "");
        amountView.setText("$" + expense.getAmount().toString());

        View.OnClickListener toggleSelection =
                view -> selectExpense(expense, row, merchantView, amountView, rowActions);
        row.setOnClickListener(toggleSelection);
        merchantView.setOnClickListener(toggleSelection);
        dateView.setOnClickListener(toggleSelection);
        amountView.setOnClickListener(toggleSelection);

        viewButton.setOnClickListener(view -> openExpenseDetails(expense));
        rowEditButton.setOnClickListener(view -> {
            selectedExpense = expense;
            buttonEditExpense(view);
        });
        rowDeleteButton.setOnClickListener(view -> {
            selectedExpense = expense;
            buttonDeleteExpense(view);
        });
        return row;
    }

    /**
     * Clear selection of expensess.
     */
    private void clearExpenseSelection() {
        if (selectedRow != null && selectedRow.getParent() instanceof ViewGroup) {
            AutoTransition transition = new AutoTransition();
            transition.setDuration(50);
            TransitionManager.beginDelayedTransition((ViewGroup) selectedRow.getParent(), transition);
        }

        if (selectedExpenseView != null) {
            selectedExpenseView.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
            selectedExpenseView.setTextColor(ContextCompat.getColor(this, R.color.black));
            selectedExpenseView.setTextSize(18f);

        }
        if (selectedRow != null) {
            selectedRow.setSelected(false);
        }
        if (selectedRowActions != null) {
            selectedRowActions.setVisibility(View.GONE);
        }
        selectedExpense = null;
        selectedRow = null;
        selectedExpenseView = null;
        selectedAmountView = null;
        selectedRowActions = null;

    }

    /**
     * Opens the expense details.
     *
     * @param expense the expense to view
     */
    private void openExpenseDetails(Expense expense) {
        Intent intent = new Intent(this, ViewExpenseDetailsActivity.class);
        intent.putExtra(ViewExpenseDetailsActivity.EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    /**
     * Deletes the selected expense by ID, removes its app-owned receipt copy on
     * success, and refreshes the list after the store responds.
     *
     * @param view the delete button
     */
    public void buttonDeleteExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, R.string.expense_selection_required, Toast.LENGTH_SHORT).show();
        } else {
            try {
                boolean deleted = expenseService.deleteExpense(selectedExpense.getId());
                if (deleted) {
                    ReceiptImages.deleteCopy(this, selectedExpense.getReceiptUriString());
                    Messages.expenseDeletedSuccess(this);
                    onResume();
                } else {
                    Messages.expenseDeleteFailed(this);
                }
            } catch (StorageException exception) {
                Messages.storageOperationFailure(this, exception);
            }
        }
    }

    /**
     * Opens the selected expense's edit form, or displays a selection prompt.
     *
     * @param view the edit button
     */
    public void buttonEditExpense(View view) {
        if (selectedExpense == null) {
            Toast.makeText(this, R.string.expense_selection_required, Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, EditExpenseActivity.class);
            intent.putExtra(ViewExpenseDetailsActivity.EXPENSE_ID, selectedExpense.getId());
            startActivity(intent);
        }
    }

    /**
     * Jumps to manual expense screen.
     */
    public void goToManualExpense(View view) {
        startActivity(new Intent(this, AddManualExpenseActivity.class));
    }

    /**
     * Jumps to scan expense screen.
     */
    public void goToScanExpense(View view) {
        startActivity(new Intent(this, ScanReceiptActivity.class));
    }

    /**
     * Jumps to insights screen.
     */
    public void goToInsights(View view) {
        startActivity(new Intent(this, ViewInsightsActivity.class));
    }

    /**
     * Returns to the previous screen.
     *
     * @param view the back button
     */
    public void buttonBackToMain(View view) {
        finish();
    }
}