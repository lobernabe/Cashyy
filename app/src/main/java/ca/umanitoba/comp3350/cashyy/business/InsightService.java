package ca.umanitoba.comp3350.cashyy.business;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.Clock;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary.CategorySpending;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;

/**
 * Calculates monthly totals and spending by current category.
 */
public final class InsightService {

    private static final BigDecimal ZERO_AMOUNT = BigDecimal.ZERO.setScale(2);

    private final ExpenseService expenseService;
    private final CategoryService categoryService;
    private final Clock clock;

    /**
     * Creates an insight service using the shared expense and category
     * services.
     *
     * @param expenseService the service providing saved expenses
     * @param categoryService the service providing current categories
     * @param clock the clock used to determine the current calendar month
     * @throws NullPointerException if any argument is null
     */
    public InsightService(ExpenseService expenseService, CategoryService categoryService, Clock clock) {
        Objects.requireNonNull(expenseService, "Expense service must not be null.");
        Objects.requireNonNull(categoryService, "Category service must not be null.");
        Objects.requireNonNull(clock, "Clock must not be null.");

        this.expenseService = expenseService;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    /**
     * Summarizes saved expenses for the current and previous calendar months.
     *
     * @return monthly totals for all expenses and a breakdown for current
     * categories
     * @throws StorageException if expenses or categories cannot be read
     */
    public SpendingSummary getSummary() {
        YearMonth currentMonth = YearMonth.now(clock);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        Map<Long, BigDecimal> currentCategoryTotals = new HashMap<>();
        Map<Long, BigDecimal> previousCategoryTotals = new HashMap<>();

        for (Expense expense : expenseService.getExpenses()) {
            YearMonth purchaseMonth = YearMonth.from(expense.getPurchaseDate());
            boolean inCurrentMonth = purchaseMonth.equals(currentMonth);
            if (inCurrentMonth || purchaseMonth.equals(previousMonth)) {
                Map<Long, BigDecimal> monthTotals = inCurrentMonth ? currentCategoryTotals : previousCategoryTotals;
                monthTotals.merge(expense.getCategory().getId(), expense.getAmount(), BigDecimal::add);
            }
        }

        List<Category> categories = categoryService.getCategories();
        List<CategorySpending> spendingByCategory = new ArrayList<>(categories.size());
        for (Category category : categories) {
            long id = category.getId();
            BigDecimal current = currentCategoryTotals.getOrDefault(id, ZERO_AMOUNT);
            BigDecimal previous = previousCategoryTotals.getOrDefault(id, ZERO_AMOUNT);
            spendingByCategory.add(new CategorySpending(
                    id, category.getName(), current, previous, percentageChange(current, previous)));
        }

        // Expenses assigned to deleted categories still contribute to the monthly totals.
        BigDecimal currentTotal = currentCategoryTotals.values().stream().reduce(ZERO_AMOUNT, BigDecimal::add);
        BigDecimal previousTotal = previousCategoryTotals.values().stream().reduce(ZERO_AMOUNT, BigDecimal::add);
        return new SpendingSummary(currentTotal, previousTotal, currentMonth, previousMonth, spendingByCategory);
    }

    /**
     * Returns null for new spending when there is no previous total to compare.
     */
    private BigDecimal percentageChange(BigDecimal currentTotal, BigDecimal previousTotal) {
        BigDecimal change;
        if (previousTotal.signum() != 0) {
            change = currentTotal.subtract(previousTotal)
                    .movePointRight(2)
                    .divide(previousTotal, MathContext.DECIMAL128);
        } else {
            change = currentTotal.signum() == 0 ? BigDecimal.ZERO : null;
        }

        return change;
    }
}
