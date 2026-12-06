package ca.umanitoba.comp3350.cashyy.presentation;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ScrollView;
import java.util.LinkedHashMap;
import android.view.MotionEvent;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.BudgetService;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

import android.graphics.Color;

/**
 * Displays spending totals, monthly budgets, and expenses grouped by category.
 */
public class ViewInsightsActivity extends BaseActivity {

    private InsightService insightService;
    private BudgetService budgetService;
    private CategoryService categoryService;
    private ExpenseService expenseService;

    private TextView currentTotalText;
    private TextView previousTotalText;
    private TextView differenceText;

    private TextView overallBudgetText;
    private TextView budgetSpentText;
    private TextView budgetRemainingText;

    private LinearLayout categoryList;

    /**
     * Callback used when a budget amount has been entered.
     */
    private interface BudgetSaveAction {
        void save(BigDecimal amount);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_insights, R.id.main);

        CashyyApplication application =
                (CashyyApplication) getApplication();

        insightService = application.getInsightService();
        budgetService = application.getBudgetService();
        categoryService = application.getCategoryService();
        expenseService = application.getExpenseService();

        currentTotalText = findViewById(R.id.currentTotalText);
        previousTotalText = findViewById(R.id.previousTotalText);
        differenceText = findViewById(R.id.differenceText);

        overallBudgetText = findViewById(R.id.overallBudgetText);
        budgetSpentText = findViewById(R.id.budgetSpentText);
        budgetRemainingText = findViewById(R.id.budgetRemainingText);

        categoryList = findViewById(R.id.categoryList);

        findViewById(R.id.backToMainButton)
                .setOnClickListener(view -> finish());

        findViewById(R.id.editOverallBudgetButton)
                .setOnClickListener(view -> showOverallBudgetDialog());

        ScrollView scrollView = findViewById(R.id.main);

        scrollView.setFocusable(true);
        scrollView.setFocusableInTouchMode(true);

        scrollView.setOnGenericMotionListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_SCROLL) {
                float verticalScroll =
                        event.getAxisValue(MotionEvent.AXIS_VSCROLL);

                if (verticalScroll != 0) {
                    scrollView.scrollBy(
                            0,
                            (int) (-verticalScroll * dp(48))
                    );
                    return true;
                }
            }

            return false;
        });
    }

    /**
     * Reloads the screen whenever it becomes visible.
     */
    @Override
    protected void onResume() {
        super.onResume();
        refreshScreen();
    }

    /**
     * Loads and displays the current spending summary and budgets.
     */
    private void refreshScreen() {
        try {
            SpendingSummary summary = insightService.getSummary();

            displayInsights(summary);
            displayBudgets(summary);

        } catch (StorageException exception) {
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Displays the spending totals.
     */
    private void displayInsights(SpendingSummary summary) {
        currentTotalText.setText(
                getString(
                        R.string.insights_current_total,
                        summary.getCurrentTotal()
                )
        );

        previousTotalText.setText(
                getString(
                        R.string.insights_previous_total,
                        summary.getPreviousTotal()
                )
        );

        differenceText.setText(
                getString(
                        R.string.insights_difference,
                        summary.getDifference()
                )
        );

        BigDecimal difference = summary.getDifference();

        if (difference.signum() < 0) {
            // Spending decreased.
            differenceText.setTextColor(Color.rgb(30, 140, 75));
        } else if (difference.signum() > 0) {
            // Spending increased.
            differenceText.setTextColor(Color.rgb(200, 45, 45));
        } else {
            differenceText.setTextColor(Color.GRAY);
        }
    }

    /**
     * Displays the overall budget and category breakdown.
     */
    private void displayBudgets(SpendingSummary summary)
            throws StorageException {

        YearMonth month = YearMonth.now();

        BigDecimal overallBudget =
                budgetService.getOverallBudget(month);

        BigDecimal spent = summary.getCurrentTotal();

        NumberFormat currency =
                NumberFormat.getCurrencyInstance(Locale.CANADA);

        TextView monthLabel = findViewById(R.id.monthLabel);

        monthLabel.setText(
                month.getMonth().getDisplayName(
                        TextStyle.FULL,
                        Locale.getDefault()
                ) + " " + month.getYear()
        );

        if (overallBudget == null) {
            overallBudgetText.setText("Overall budget: Not set");

            budgetRemainingText.setText("SET A MONTHLY BUDGET");
            budgetRemainingText.setTextColor(Color.GRAY);
            budgetSpentText.setTextColor(Color.GRAY);

        } else {
            overallBudgetText.setText(
                    "Budget: " + currency.format(overallBudget));

            BigDecimal remaining = overallBudget.subtract(spent);

            if (remaining.signum() > 0) {
                budgetRemainingText.setText(
                        "REMAINING\n" + currency.format(remaining));

                budgetRemainingText.setTextColor(
                        Color.rgb(30, 140, 75));

            } else if (remaining.signum() < 0) {
                budgetRemainingText.setText(
                        "OVER BUDGET\n" + currency.format(remaining.abs()));

                budgetRemainingText.setTextColor(
                        Color.rgb(200, 45, 45));

            } else {
                budgetRemainingText.setText(
                        "NO MONEY LEFT\n" + currency.format(BigDecimal.ZERO));

                budgetRemainingText.setTextColor(
                        Color.rgb(200, 45, 45));
            }
        }

        budgetRemainingText.setTypeface(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.BOLD
        );

        budgetSpentText.setText("Spent: " + currency.format(spent));

        budgetSpentText.setText(
                "Spent: " + currency.format(spent)
        );



        displayCategoryCards(month, currency);
    }

    /**
     * Groups this month's expenses by category and creates one card per category.
     */
    private void displayCategoryCards(
            YearMonth month,
            NumberFormat currency
    ) throws StorageException {

        categoryList.removeAllViews();

        List<Expense> monthlyExpenses = new ArrayList<>();

        for (Expense expense : expenseService.getExpenses()) {
            LocalDate purchaseDate = expense.getPurchaseDate();

            if (purchaseDate != null
                    && YearMonth.from(purchaseDate).equals(month)) {
                monthlyExpenses.add(expense);
            }
        }

        // Newest expenses appear first.
        monthlyExpenses.sort(
                Comparator.comparing(Expense::getPurchaseDate)
                        .reversed()
        );

        Map<Long, List<Expense>> expensesByCategory = new HashMap<>();
        Map<Long, Category> categoriesById = new LinkedHashMap<>();

// Start with every category returned by the category service.
        for (Category category : categoryService.getCategories()) {
            categoriesById.put(category.getId(), category);
        }

// Group expenses and recover any categories missing from the service list.
        for (Expense expense : monthlyExpenses) {
            Category category = expense.getCategory();

            if (category == null) {
                continue;
            }

            long categoryId = category.getId();

            categoriesById.putIfAbsent(categoryId, category);

            expensesByCategory
                    .computeIfAbsent(categoryId, key -> new ArrayList<>())
                    .add(expense);
        }

        Map<Long, BigDecimal> categoryBudgets =
                budgetService.getCategoryBudgets(month);

        List<Category> categories = new ArrayList<>(categoriesById.values());

        categories.sort(
                Comparator.comparing(
                        Category::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        for (Category category : categories) {
            List<Expense> expenses = expensesByCategory.getOrDefault(
                    category.getId(),
                    new ArrayList<>()
            );

            BigDecimal budget = categoryBudgets.get(category.getId());

            addCategoryCard(category, expenses, budget, currency);
        }
    }

    /**
     * Creates a card containing a category's budget and expenses.
     */
    private void addCategoryCard(
            Category category,
            List<Expense> expenses,
            BigDecimal budget,
            NumberFormat currency
    ) {
        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setStrokeWidth(0);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
        );

        // Category heading.

        TextView categoryName = new TextView(this);
        categoryName.setText(category.getName());
        categoryName.setTextSize(19);
        categoryName.setTextColor(
                ContextCompat.getColor(this, R.color.primary_color)
        );
        categoryName.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        content.addView(categoryName);

        // Calculate category spending.

        BigDecimal categorySpent = BigDecimal.ZERO;

        for (Expense expense : expenses) {
            categorySpent = categorySpent.add(
                    expense.getAmount()
            );
        }

        // Category budget.

        TextView budgetText = new TextView(this);

        budgetText.setText(
                budget == null
                        ? "Budget: Not set"
                        : "Budget: " + currency.format(budget)
        );

        budgetText.setTextSize(14);
        budgetText.setTextColor(
                ContextCompat.getColor(this, R.color.secondary_color)
        );
        budgetText.setPadding(0, dp(8), 0, 0);

        content.addView(budgetText);

        // Category spending.

        TextView spentText = new TextView(this);
        spentText.setText(
                "Spent: " + currency.format(categorySpent)
        );
        spentText.setTextSize(14);
        spentText.setPadding(0, dp(4), 0, 0);

        content.addView(spentText);

        // Remaining category budget.

        if (budget != null) {
            BigDecimal remaining =
                    budget.subtract(categorySpent);

            TextView remainingText = new TextView(this);

            if (remaining.signum() < 0) {
                remainingText.setText(
                        "Over budget: " + currency.format(
                                remaining.abs()
                        )
                );
            } else {
                remainingText.setText(
                        "Remaining: " + currency.format(remaining)
                );
            }

            remainingText.setTextSize(14);
            remainingText.setPadding(0, dp(4), 0, dp(8));

            remainingText.setTextColor(
                    remaining.signum() > 0
                            ? Color.rgb(30, 140, 75)
                            : Color.rgb(200, 45, 45)
            );

            content.addView(remainingText);
        }

        // Budget controls.

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);

        Button editButton = new Button(this);
        editButton.setText(
                budget == null ? "Set Budget" : "Edit Budget"
        );

        editButton.setOnClickListener(
                view -> showCategoryBudgetDialog(category, budget)
        );

        buttons.addView(editButton);

        if (budget != null) {
            Button removeButton = new Button(this);
            removeButton.setText("Remove");

            removeButton.setOnClickListener(
                    view -> confirmRemoveCategoryBudget(category)
            );

            buttons.addView(removeButton);
        }

        content.addView(buttons);

        // Divider between budget information and expenses.

        View divider = new View(this);
        divider.setBackgroundColor(0xFFE5E5E5);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.topMargin = dp(8);
        dividerParams.bottomMargin = dp(8);

        content.addView(divider, dividerParams);

        // Expense heading.

        TextView expensesHeader = new TextView(this);
        expensesHeader.setText(
                "Expenses (" + expenses.size() + ")"
        );
        expensesHeader.setTextSize(15);
        expensesHeader.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        content.addView(expensesHeader);

        // Expenses belonging to this category.

        if (expenses.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No expenses this month.");
            emptyText.setTextSize(14);
            emptyText.setTextColor(0xFF888888);
            emptyText.setPadding(0, dp(10), 0, 0);

            content.addView(emptyText);

        } else {
            for (Expense expense : expenses) {
                addExpenseRow(content, expense, currency);
            }
        }

        card.addView(content);
        categoryList.addView(card);
    }

    /**
     * Adds an individual expense to its category card.
     */
    private void addExpenseRow(
            LinearLayout parent,
            Expense expense,
            NumberFormat currency
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        TextView merchantText = new TextView(this);
        merchantText.setText(expense.getMerchantName());
        merchantText.setTextSize(15);
        merchantText.setTextColor(0xFF252525);
        merchantText.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        TextView dateText = new TextView(this);
        dateText.setText(
                expense.getPurchaseDate().toString()
        );
        dateText.setTextSize(12);
        dateText.setTextColor(0xFF888888);
        dateText.setPadding(0, dp(3), 0, 0);

        details.addView(merchantText);
        details.addView(dateText);

        TextView amountText = new TextView(this);
        amountText.setText(
                currency.format(expense.getAmount())
        );
        amountText.setTextSize(15);
        amountText.setTextColor(0xFF252525);
        amountText.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        row.addView(details, detailsParams);
        row.addView(amountText);

        parent.addView(row);
    }

    /**
     * Opens the overall budget editor.
     */
    private void showOverallBudgetDialog() {
        BigDecimal currentBudget =
                budgetService.getOverallBudget(YearMonth.now());

        showBudgetAmountDialog(
                "Overall Monthly Budget",
                currentBudget,
                amount -> {
                    budgetService.setOverallBudget(
                            YearMonth.now(),
                            amount
                    );

                    refreshScreen();
                }
        );
    }

    /**
     * Opens the category budget editor.
     */
    private void showCategoryBudgetDialog(
            Category category,
            BigDecimal currentBudget
    ) {
        showBudgetAmountDialog(
                category.getName() + " Monthly Budget",
                currentBudget,
                amount -> {
                    budgetService.setCategoryBudget(
                            YearMonth.now(),
                            category.getId(),
                            amount
                    );

                    refreshScreen();
                }
        );
    }

    /**
     * Displays a dialog for entering a budget amount.
     */
    private void showBudgetAmountDialog(
            String title,
            BigDecimal currentBudget,
            BudgetSaveAction onSave
    ) {
        EditText amountInput = new EditText(this);

        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        amountInput.setHint("Enter amount");

        if (currentBudget != null) {
            amountInput.setText(
                    currentBudget.toPlainString()
            );
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(amountInput)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        String input = amountInput.getText()
                                .toString()
                                .trim();

                        if (input.isEmpty()) {
                            throw new IllegalArgumentException(
                                    "Enter a budget amount."
                            );
                        }

                        BigDecimal amount = new BigDecimal(input);

                        onSave.save(amount);

                    } catch (NumberFormatException exception) {
                        Toast.makeText(
                                this,
                                "Enter a valid amount.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } catch (RuntimeException exception) {
                        Toast.makeText(
                                this,
                                exception.getMessage() == null
                                        ? "Unable to save budget."
                                        : exception.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Confirms removal of a category budget.
     */
    private void confirmRemoveCategoryBudget(Category category) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Category Budget")
                .setMessage(
                        "Remove the budget for "
                                + category.getName() + "?"
                )
                .setPositiveButton("Remove", (dialog, which) -> {
                    try {
                        budgetService.removeCategoryBudget(
                                YearMonth.now(),
                                category.getId()
                        );

                        refreshScreen();

                    } catch (RuntimeException exception) {
                        Toast.makeText(
                                this,
                                "Unable to remove budget.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Converts density-independent pixels to pixels.
     */
    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}