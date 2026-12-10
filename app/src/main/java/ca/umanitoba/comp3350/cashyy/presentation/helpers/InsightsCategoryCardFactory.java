package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary.CategorySpending;

/**
 * Creates the category cards shown on the spending insights screen.
 *
 * This class only builds views. Budget changes and persistence remain the
 * responsibility of ViewInsightsActivity and its application services.
 */
public final class InsightsCategoryCardFactory {

    public interface CategoryBudgetEditListener {
        void onEdit(Category category, BigDecimal currentBudget);
    }

    public interface CategoryBudgetRemoveListener {
        void onRemove(Category category);
    }

    private final Activity activity;
    private final CategoryBudgetEditListener editListener;
    private final CategoryBudgetRemoveListener removeListener;

    public InsightsCategoryCardFactory(
            Activity activity,
            CategoryBudgetEditListener editListener,
            CategoryBudgetRemoveListener removeListener
    ) {
        this.activity = activity;
        this.editListener = editListener;
        this.removeListener = removeListener;
    }

    public MaterialCardView createCard(
            Category category,
            List<Expense> expenses,
            BigDecimal budget,
            CategorySpending spending,
            NumberFormat currency
    ) {
        MaterialCardView card = createCardContainer();
        LinearLayout content = createCardContent();

        addCategoryHeading(content, category);
        BigDecimal categorySpent = spending == null
                ? calculateCategorySpending(expenses)
                : spending.currentTotal();
        addSpentText(content, categorySpent, currency);
        if (spending != null) {
            addPreviousSpending(content, spending, currency);
            addBudgetText(content, budget, currency);
            addRemainingText(content, budget, categorySpent, currency);
            addBudgetButtons(content, category, budget);
        }
        addDivider(content);
        addExpensesSection(content, expenses, currency);

        card.addView(content);
        return card;
    }

    private MaterialCardView createCardContainer() {
        MaterialCardView card = new MaterialCardView(activity);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = dp(14);

        card.setLayoutParams(cardParams);
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setStrokeWidth(0);
        return card;
    }

    private LinearLayout createCardContent() {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        return content;
    }

    private void addCategoryHeading(
            LinearLayout content,
            Category category
    ) {
        TextView categoryName = new TextView(activity);
        categoryName.setText(category.getName());
        categoryName.setTextSize(19);
        categoryName.setTextColor(
                ContextCompat.getColor(activity, R.color.primary_color)
        );
        categoryName.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );
        content.addView(categoryName);
    }

    private BigDecimal calculateCategorySpending(List<Expense> expenses) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            total = total.add(expense.getAmount());
        }
        return total;
    }

    private void addBudgetText(
            LinearLayout content,
            BigDecimal budget,
            NumberFormat currency
    ) {
        TextView budgetText = new TextView(activity);
        budgetText.setText(
                budget == null
                        ? "Budget: Not set"
                        : "Budget: " + currency.format(budget)
        );
        budgetText.setTextSize(14);
        budgetText.setTextColor(
                ContextCompat.getColor(activity, R.color.secondary_color)
        );
        budgetText.setPadding(0, dp(8), 0, 0);
        content.addView(budgetText);
    }

    private void addSpentText(
            LinearLayout content,
            BigDecimal categorySpent,
            NumberFormat currency
    ) {
        TextView spentText = new TextView(activity);
        spentText.setText("Spent: " + currency.format(categorySpent));
        spentText.setTextSize(14);
        spentText.setPadding(0, dp(4), 0, 0);
        content.addView(spentText);
    }

    private void addPreviousSpending(
            LinearLayout content,
            CategorySpending spending,
            NumberFormat currency
    ) {
        BigDecimal percentage = spending.percentageChange();
        String change;
        if (percentage == null) {
            change = activity.getString(R.string.insights_new_spending);
        } else if (percentage.signum() > 0) {
            change = activity.getString(R.string.insights_percentage_increase, percentage);
        } else if (percentage.signum() < 0) {
            change = activity.getString(R.string.insights_percentage_decrease, percentage);
        } else {
            change = activity.getString(R.string.insights_percentage_unchanged, percentage);
        }

        TextView previousText = new TextView(activity);
        previousText.setText(activity.getString(
                R.string.insights_category_previous, currency.format(spending.previousTotal()), change));
        previousText.setTextSize(14);
        previousText.setPadding(0, dp(4), 0, 0);
        content.addView(previousText);
    }

    private void addRemainingText(
            LinearLayout content,
            BigDecimal budget,
            BigDecimal categorySpent,
            NumberFormat currency
    ) {
        if (budget == null) {
            return;
        }

        BigDecimal remaining = budget.subtract(categorySpent);
        TextView remainingText = new TextView(activity);

        if (remaining.signum() < 0) {
            remainingText.setText(
                    "Over budget: " + currency.format(remaining.abs())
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

    private void addBudgetButtons(
            LinearLayout content,
            Category category,
            BigDecimal budget
    ) {
        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);

        Button editButton = new Button(activity);
        editButton.setText(budget == null ? "Set Budget" : "Edit Budget");
        editButton.setOnClickListener(
                view -> editListener.onEdit(category, budget)
        );
        buttons.addView(editButton);

        if (budget != null) {
            Button removeButton = new Button(activity);
            removeButton.setText("Remove");
            removeButton.setOnClickListener(
                    view -> removeListener.onRemove(category)
            );
            buttons.addView(removeButton);
        }

        content.addView(buttons);
    }

    private void addDivider(LinearLayout content) {
        View divider = new View(activity);
        divider.setBackgroundColor(0xFFE5E5E5);

        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
        );
        dividerParams.topMargin = dp(8);
        dividerParams.bottomMargin = dp(8);

        content.addView(divider, dividerParams);
    }

    private void addExpensesSection(
            LinearLayout content,
            List<Expense> expenses,
            NumberFormat currency
    ) {
        TextView expensesHeader = new TextView(activity);
        expensesHeader.setText("Expenses (" + expenses.size() + ")");
        expensesHeader.setTextSize(15);
        expensesHeader.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );
        content.addView(expensesHeader);

        if (expenses.isEmpty()) {
            addEmptyExpensesMessage(content);
            return;
        }

        for (Expense expense : expenses) {
            addExpenseRow(content, expense, currency);
        }
    }

    private void addEmptyExpensesMessage(LinearLayout content) {
        TextView emptyText = new TextView(activity);
        emptyText.setText("No expenses this month.");
        emptyText.setTextSize(14);
        emptyText.setTextColor(0xFF888888);
        emptyText.setPadding(0, dp(10), 0, 0);
        content.addView(emptyText);
    }

    private void addExpenseRow(
            LinearLayout parent,
            Expense expense,
            NumberFormat currency
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        LinearLayout details = createExpenseDetails(expense);
        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        TextView amountText = new TextView(activity);
        amountText.setText(currency.format(expense.getAmount()));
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

    private LinearLayout createExpenseDetails(Expense expense) {
        LinearLayout details = new LinearLayout(activity);
        details.setOrientation(LinearLayout.VERTICAL);

        TextView merchantText = new TextView(activity);
        merchantText.setText(expense.getMerchantName());
        merchantText.setTextSize(15);
        merchantText.setTextColor(0xFF252525);
        merchantText.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        TextView dateText = new TextView(activity);
        dateText.setText(expense.getPurchaseDate().toString());
        dateText.setTextSize(12);
        dateText.setTextColor(0xFF888888);
        dateText.setPadding(0, dp(3), 0, 0);

        details.addView(merchantText);
        details.addView(dateText);
        return details;
    }

    private int dp(int value) {
        return (int) (
                value * activity.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}
