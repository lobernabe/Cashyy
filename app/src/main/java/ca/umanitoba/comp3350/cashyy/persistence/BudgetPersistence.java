
package ca.umanitoba.comp3350.cashyy.persistence;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

/**
 * Defines how monthly budgets are stored and retrieved.
 */
public interface BudgetPersistence {

    /**
     * Retrieves the overall budget for a month.
     *
     * @param month the budget month
     * @return the budget, or null if none exists
     */
    BigDecimal fetchOverallBudget(YearMonth month);

    /**
     * Retrieves all category budgets for a month.
     *
     * @param month the budget month
     * @return a map of category IDs to their budgets
     */
    Map<Long, BigDecimal> fetchCategoryBudgets(YearMonth month);

    /**
     * Saves or replaces the overall budget for a month.
     *
     * @param month the budget month
     * @param amount the overall budget
     */
    void saveOverallBudget(YearMonth month, BigDecimal amount);

    /**
     * Saves or replaces a category budget for a month.
     *
     * @param month the budget month
     * @param categoryId the category's storage ID
     * @param amount the category budget
     */
    void saveCategoryBudget(
            YearMonth month,
            long categoryId,
            BigDecimal amount
    );

    /**
     * Deletes a category budget for a month.
     *
     * @param month the budget month
     * @param categoryId the category's storage ID
     */
    void deleteCategoryBudget(YearMonth month, long categoryId);
}
