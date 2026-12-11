
package ca.umanitoba.comp3350.cashyy.persistence.stubs;

import ca.umanitoba.comp3350.cashyy.persistence.BudgetPersistence;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * In-memory implementation of monthly budget persistence.
 */
public final class BudgetPersistenceStub implements BudgetPersistence {

    private static final long OVERALL_BUDGET_ID = -1L;

    private final Map<YearMonth, Map<Long, BigDecimal>> budgets =
            new HashMap<>();

    public BudgetPersistenceStub() {
    }

    @Override
    public BigDecimal fetchOverallBudget(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");

        Map<Long, BigDecimal> monthlyBudgets = budgets.get(month);

        return monthlyBudgets == null
                ? null
                : monthlyBudgets.get(OVERALL_BUDGET_ID);
    }

    @Override
    public Map<Long, BigDecimal> fetchCategoryBudgets(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be null.");

        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        Map<Long, BigDecimal> monthlyBudgets = budgets.get(month);

        if (monthlyBudgets != null) {
            for (Map.Entry<Long, BigDecimal> entry
                    : monthlyBudgets.entrySet()) {
                if (entry.getKey() != OVERALL_BUDGET_ID) {
                    result.put(entry.getKey(), entry.getValue());
                }
            }
        }

        return result;
    }

    @Override
    public void saveOverallBudget(YearMonth month, BigDecimal amount) {
        save(month, OVERALL_BUDGET_ID, amount);
    }

    @Override
    public void saveCategoryBudget(
            YearMonth month,
            long categoryId,
            BigDecimal amount
    ) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        save(month, categoryId, amount);
    }

    @Override
    public void deleteCategoryBudget(YearMonth month, long categoryId) {
        Objects.requireNonNull(month, "Month must not be null.");

        Map<Long, BigDecimal> monthlyBudgets = budgets.get(month);

        if (monthlyBudgets != null) {
            monthlyBudgets.remove(categoryId);
        }
    }

    void deleteBudgetsForCategory(long categoryId) {
        budgets.values().forEach(monthlyBudgets -> monthlyBudgets.remove(categoryId));
    }

    private void save(
            YearMonth month,
            long id,
            BigDecimal amount
    ) {
        Objects.requireNonNull(month, "Month must not be null.");
        Objects.requireNonNull(amount, "Amount must not be null.");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Budget cannot be negative.");
        }

        budgets.computeIfAbsent(month, key -> new LinkedHashMap<>())
                .put(id, amount);
    }
}
