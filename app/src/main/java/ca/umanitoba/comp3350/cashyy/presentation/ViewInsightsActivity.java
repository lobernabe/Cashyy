package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.graphics.Color;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.BudgetService;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary.CategorySpending;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.BudgetDialogHelper;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.InsightsCategoryCardFactory;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

/**
 * Displays spending totals, monthly budgets, and expenses grouped by category.
 *
 * This activity coordinates application services and delegates the construction
 * of category cards and budget dialogs to presentation helpers.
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
    private TextView monthLabel;

    private LinearLayout categoryList;

    private InsightsCategoryCardFactory categoryCardFactory;
    private BudgetDialogHelper budgetDialogHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_insights, R.id.main);

        initializeServices();
        initializeViews();
        initializePresentationHelpers();
        configureNavigation();
        configureScrolling();
    }

    private void initializeServices() {
        CashyyApplication application = (CashyyApplication) getApplication();

        insightService = application.getInsightService();
        budgetService = application.getBudgetService();
        categoryService = application.getCategoryService();
        expenseService = application.getExpenseService();
    }

    private void initializeViews() {
        currentTotalText = findViewById(R.id.currentTotalText);
        previousTotalText = findViewById(R.id.previousTotalText);
        differenceText = findViewById(R.id.differenceText);

        overallBudgetText = findViewById(R.id.overallBudgetText);
        budgetSpentText = findViewById(R.id.budgetSpentText);
        budgetRemainingText = findViewById(R.id.budgetRemainingText);
        monthLabel = findViewById(R.id.monthLabel);

        categoryList = findViewById(R.id.categoryList);
    }

    private void initializePresentationHelpers() {
        categoryCardFactory = new InsightsCategoryCardFactory(
                this,
                this::showCategoryBudgetDialog,
                this::confirmRemoveCategoryBudget
        );
        budgetDialogHelper = new BudgetDialogHelper(this);
    }

    private void configureNavigation() {
        findViewById(R.id.backToMainButton)
                .setOnClickListener(view -> finish());

        findViewById(R.id.editOverallBudgetButton)
                .setOnClickListener(view -> showOverallBudgetDialog());
    }

    private void configureScrolling() {
        ScrollView scrollView = findViewById(R.id.main);
        scrollView.setFocusable(true);
        scrollView.setFocusableInTouchMode(true);

        // Preserve trackpad/mouse-wheel scrolling in the emulator.
        scrollView.setOnGenericMotionListener((view, event) -> {
            if (event.getAction() != MotionEvent.ACTION_SCROLL) {
                return false;
            }

            float verticalScroll =
                    event.getAxisValue(MotionEvent.AXIS_VSCROLL);

            if (verticalScroll == 0) {
                return false;
            }

            scrollView.scrollBy(0, (int) (-verticalScroll * dp(48)));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshScreen();
    }

    /**
     * Reloads all insight and budget information.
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

    private void displayInsights(SpendingSummary summary) {
        currentTotalText.setText(getString(
                R.string.insights_current_total,
                summary.getCurrentTotal()
        ));

        previousTotalText.setText(getString(
                R.string.insights_previous_total,
                summary.getPreviousTotal()
        ));

        BigDecimal difference = summary.getDifference();
        differenceText.setText(getString(
                R.string.insights_difference,
                difference
        ));
        differenceText.setTextColor(getDifferenceColor(difference));
    }

    private int getDifferenceColor(BigDecimal difference) {
        if (difference.signum() < 0) {
            return Color.rgb(30, 140, 75);
        }
        if (difference.signum() > 0) {
            return Color.rgb(200, 45, 45);
        }
        return Color.GRAY;
    }

    private void displayBudgets(SpendingSummary summary)
            throws StorageException {
        YearMonth month = summary.getCurrentMonth();
        BigDecimal overallBudget = budgetService.getOverallBudget(month);
        BigDecimal spent = summary.getCurrentTotal();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.CANADA);

        displayMonth(month);
        displayOverallBudget(overallBudget, spent, currency);
        displaySpentAmount(spent, currency);
        displayCategoryCards(summary, currency);
    }

    private void displayMonth(YearMonth month) {
        monthLabel.setText(
                month.getMonth().getDisplayName(
                        TextStyle.FULL,
                        Locale.getDefault()
                ) + " " + month.getYear()
        );
    }

    private void displayOverallBudget(
            BigDecimal overallBudget,
            BigDecimal spent,
            NumberFormat currency
    ) {
        if (overallBudget == null) {
            overallBudgetText.setText("Overall budget: Not set");
            budgetRemainingText.setText("SET A MONTHLY BUDGET");
            budgetRemainingText.setTextColor(Color.GRAY);
            budgetSpentText.setTextColor(Color.GRAY);
            setRemainingTextStyle();
            return;
        }

        overallBudgetText.setText("Budget: " + currency.format(overallBudget));
        BigDecimal remaining = overallBudget.subtract(spent);
        displayOverallRemaining(remaining, currency);
        setRemainingTextStyle();
    }

    private void displayOverallRemaining(
            BigDecimal remaining,
            NumberFormat currency
    ) {
        if (remaining.signum() > 0) {
            budgetRemainingText.setText(
                    "REMAINING\n" + currency.format(remaining)
            );
            budgetRemainingText.setTextColor(Color.rgb(30, 140, 75));
        } else if (remaining.signum() < 0) {
            budgetRemainingText.setText(
                    "OVER BUDGET\n" + currency.format(remaining.abs())
            );
            budgetRemainingText.setTextColor(Color.rgb(200, 45, 45));
        } else {
            budgetRemainingText.setText(
                    "NO MONEY LEFT\n" + currency.format(BigDecimal.ZERO)
            );
            budgetRemainingText.setTextColor(Color.rgb(200, 45, 45));
        }
    }

    private void setRemainingTextStyle() {
        budgetRemainingText.setTypeface(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.BOLD
        );
    }

    private void displaySpentAmount(
            BigDecimal spent,
            NumberFormat currency
    ) {
        budgetSpentText.setText("Spent: " + currency.format(spent));
    }

    /**
     * Builds the monthly category list, including categories with no expenses.
     */
    private void displayCategoryCards(
            SpendingSummary summary,
            NumberFormat currency
    ) throws StorageException {
        categoryList.removeAllViews();

        YearMonth month = summary.getCurrentMonth();
        List<Expense> monthlyExpenses = getMonthlyExpenses(month);
        Map<Long, Category> categoriesById = getCategoriesById(monthlyExpenses);
        Map<Long, List<Expense>> expensesByCategory =
                groupExpensesByCategory(monthlyExpenses);
        Map<Long, BigDecimal> categoryBudgets =
                budgetService.getCategoryBudgets(month);
        Map<Long, CategorySpending> spendingByCategory = new HashMap<>();
        for (CategorySpending spending : summary.getSpendingByCategory()) {
            spendingByCategory.put(spending.categoryId(), spending);
        }

        List<Category> categories = new ArrayList<>(categoriesById.values());
        categories.sort(Comparator.comparing(
                Category::getName,
                String.CASE_INSENSITIVE_ORDER
        ));

        for (Category category : categories) {
            List<Expense> expenses = expensesByCategory.getOrDefault(
                    category.getId(),
                    new ArrayList<>()
            );
            BigDecimal budget = categoryBudgets.get(category.getId());

            categoryList.addView(categoryCardFactory.createCard(
                    category,
                    expenses,
                    budget,
                    spendingByCategory.get(category.getId()),
                    currency
            ));
        }
    }

    private List<Expense> getMonthlyExpenses(YearMonth month)
            throws StorageException {
        List<Expense> monthlyExpenses = new ArrayList<>();

        for (Expense expense : expenseService.getExpenses()) {
            LocalDate purchaseDate = expense.getPurchaseDate();
            if (purchaseDate != null
                    && YearMonth.from(purchaseDate).equals(month)) {
                monthlyExpenses.add(expense);
            }
        }

        // Newest expenses appear first.
        monthlyExpenses.sort(Comparator.comparing(
                Expense::getPurchaseDate
        ).reversed());

        return monthlyExpenses;
    }

    private Map<Long, Category> getCategoriesById(
            List<Expense> monthlyExpenses
    ) throws StorageException {
        Map<Long, Category> categoriesById = new LinkedHashMap<>();

        for (Category category : categoryService.getCategories()) {
            categoriesById.put(category.getId(), category);
        }

        // Include a category referenced by an expense even if it was not
        // returned by the category service.
        for (Expense expense : monthlyExpenses) {
            Category category = expense.getCategory();
            if (category != null) {
                categoriesById.putIfAbsent(category.getId(), category);
            }
        }

        return categoriesById;
    }

    private Map<Long, List<Expense>> groupExpensesByCategory(
            List<Expense> monthlyExpenses
    ) {
        Map<Long, List<Expense>> expensesByCategory = new HashMap<>();

        for (Expense expense : monthlyExpenses) {
            Category category = expense.getCategory();
            if (category == null) {
                continue;
            }

            expensesByCategory
                    .computeIfAbsent(category.getId(), key -> new ArrayList<>())
                    .add(expense);
        }

        return expensesByCategory;
    }

    private void showOverallBudgetDialog() {
        YearMonth month = YearMonth.now();
        try {
            BigDecimal currentBudget = budgetService.getOverallBudget(month);
            budgetDialogHelper.showAmountDialog(
                    "Overall Monthly Budget",
                    currentBudget,
                    amount -> {
                        budgetService.setOverallBudget(month, amount);
                        refreshScreen();
                    }
            );
        } catch (StorageException exception) {
            Messages.storageLoadFailure(this, exception);
        }
    }

    private void showCategoryBudgetDialog(
            Category category,
            BigDecimal currentBudget
    ) {
        budgetDialogHelper.showAmountDialog(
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

    private void confirmRemoveCategoryBudget(Category category) {
        budgetDialogHelper.confirmRemoval(
                category.getName(),
                () -> {
                    budgetService.removeCategoryBudget(
                            YearMonth.now(),
                            category.getId()
                    );
                    refreshScreen();
                }
        );
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
