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
 * Calculates spending insights from saved expenses.
 */
public final class InsightService {

    private static final BigDecimal ZERO_AMOUNT = BigDecimal.ZERO.setScale(2);

    private final ExpenseService expenseService;
    private final Clock clock;

    /**
     * Creates an insight service using the supplied expense service and clock.
     *
     * @param expenseService the service providing saved expenses
     * @param clock the clock used to determine the current calendar month
     * @throws NullPointerException if either argument is null
     */
    public InsightService(ExpenseService expenseService, Clock clock) {
        Objects.requireNonNull(expenseService, "Expense service must not be null.");
        Objects.requireNonNull(clock, "Clock must not be null.");

        this.expenseService = expenseService;
        this.clock = clock;
    }

    /**
     * Summarizes saved expenses for the current and previous calendar months.
     *
     * @return the monthly totals, category totals, and category percentage
     * changes
     * @throws StorageException if the saved expenses cannot be read
     */
    public SpendingSummary getSummary() {
        YearMonth currentMonth = YearMonth.now(clock);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        Map<Long, String> categoryNames = new HashMap<>();
        Map<Long, BigDecimal> currentCategoryTotals = new HashMap<>();
        Map<Long, BigDecimal> previousCategoryTotals = new HashMap<>();

        for (Expense expense : expenseService.getExpenses()) {
            YearMonth purchaseMonth = YearMonth.from(expense.getPurchaseDate());
            boolean inCurrentMonth = purchaseMonth.equals(currentMonth);
            if (inCurrentMonth || purchaseMonth.equals(previousMonth)) {
                Category category = expense.getCategory();
                long id = category.getId();
                categoryNames.put(id, category.getName());
                Map<Long, BigDecimal> monthTotals
                        = inCurrentMonth ? currentCategoryTotals : previousCategoryTotals;
                monthTotals.merge(id, expense.getAmount(), BigDecimal::add);
            }
        }

        BigDecimal currentTotal = ZERO_AMOUNT;
        BigDecimal previousTotal = ZERO_AMOUNT;
        List<CategorySpending> spendingByCategory = new ArrayList<>();
        for (Map.Entry<Long, String> category : categoryNames.entrySet()) {
            long id = category.getKey();
            BigDecimal current = currentCategoryTotals.getOrDefault(id, ZERO_AMOUNT);
            BigDecimal previous = previousCategoryTotals.getOrDefault(id, ZERO_AMOUNT);
            spendingByCategory.add(new CategorySpending(id, category.getValue(), current, previous, percentageChange(current, previous)));
            currentTotal = currentTotal.add(current);
            previousTotal = previousTotal.add(previous);
        }

        return new SpendingSummary(
                currentTotal, previousTotal, currentMonth, previousMonth, spendingByCategory);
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
