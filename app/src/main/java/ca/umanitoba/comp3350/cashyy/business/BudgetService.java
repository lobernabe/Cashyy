
package ca.umanitoba.comp3350.cashyy.business;

import ca.umanitoba.comp3350.cashyy.persistence.BudgetPersistence;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.Objects;

/**
 * Manages monthly overall and category budgets.
 */
public final class BudgetService {

    private final BudgetPersistence budgetPersistence;

    public BudgetService(BudgetPersistence budgetPersistence) {
        this.budgetPersistence = Objects.requireNonNull(
                budgetPersistence,
                "Budget persistence must not be null."
        );
    }

    /**
     * Retrieves the overall budget for a month.
     *
     * @param month the budget month
     * @return the overall budget, or null if none exists
     */
    public BigDecimal getOverallBudget(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");
        return budgetPersistence.fetchOverallBudget(month);
    }

    /**
     * Retrieves all category budgets for a month.
     *
     * @param month the budget month
     * @return category IDs mapped to their budgets
     */
    public Map<Long, BigDecimal> getCategoryBudgets(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");
        return budgetPersistence.fetchCategoryBudgets(month);
    }

    /**
     * Sets the overall budget after checking existing category budgets.
     *
     * @param month the budget month
     * @param amount the new overall budget
     */
    public void setOverallBudget(YearMonth month, BigDecimal amount) {
        validateMonthAndAmount(month, amount);

        BigDecimal categoryTotal = getCategoryBudgetTotal(month);

        if (amount.compareTo(categoryTotal) < 0) {
            throw new IllegalArgumentException(
                    "Overall budget cannot be less than the sum of category budgets."
            );
        }

        budgetPersistence.saveOverallBudget(month, amount);
    }

    /**
     * Sets or replaces a category budget after checking the overall budget.
     *
     * @param month the budget month
     * @param categoryId the category storage ID
     * @param amount the new category budget
     */
    public void setCategoryBudget(
            YearMonth month,
            long categoryId,
            BigDecimal amount
    ) {
        validateMonthAndAmount(month, amount);

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        BigDecimal overallBudget = getOverallBudget(month);

        if (overallBudget == null) {
            throw new IllegalArgumentException(
                    "Set an overall budget before setting category budgets."
            );
        }

        Map<Long, BigDecimal> categoryBudgets = getCategoryBudgets(month);

        BigDecimal existingAmount = categoryBudgets.get(categoryId);
        BigDecimal categoryTotal = getCategoryBudgetTotal(month);

        if (existingAmount != null) {
            categoryTotal = categoryTotal.subtract(existingAmount);
        }

        categoryTotal = categoryTotal.add(amount);

        if (categoryTotal.compareTo(overallBudget) > 0) {
            throw new IllegalArgumentException(
                    "Category budgets cannot exceed the overall budget."
            );
        }

        budgetPersistence.saveCategoryBudget(month, categoryId, amount);
    }

    /**
     * Removes a category budget.
     *
     * @param month the budget month
     * @param categoryId the category storage ID
     */
    public void removeCategoryBudget(YearMonth month, long categoryId) {
        Objects.requireNonNull(month, "Month must not be null.");

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        budgetPersistence.deleteCategoryBudget(month, categoryId);
    }

    private BigDecimal getCategoryBudgetTotal(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;

        for (BigDecimal amount : getCategoryBudgets(month).values()) {
            total = total.add(amount);
        }

        return total;
    }

    private void validateMonthAndAmount(
            YearMonth month,
            BigDecimal amount
    ) {
        Objects.requireNonNull(month, "Month must not be null.");
        Objects.requireNonNull(amount, "Amount must not be null.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Budget cannot be negative."
            );
        }
    }
}
