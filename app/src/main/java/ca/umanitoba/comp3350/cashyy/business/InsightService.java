package ca.umanitoba.comp3350.cashyy.business;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.Clock;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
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
     * @return the monthly totals, category totals, and category percentage changes
     * @throws StorageException if the saved expenses cannot be read
     */
    public SpendingSummary getSummary() {
        YearMonth currentMonth = YearMonth.now(clock);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        List<Expense> expenses = expenseService.getExpenses();
        Map<String, BigDecimal> currentCategoryTotals = categoryTotalsForMonth(expenses, currentMonth);
        Map<String, BigDecimal> previousCategoryTotals = categoryTotalsForMonth(expenses, previousMonth);
        Map<String, BigDecimal> percentageChanges =
                calculatePercentageChanges(currentCategoryTotals, previousCategoryTotals);

        return new SpendingSummary(
                sumCategoryTotals(currentCategoryTotals),
                sumCategoryTotals(previousCategoryTotals),
                currentMonth,
                previousMonth,
                currentCategoryTotals,
                previousCategoryTotals,
                percentageChanges);
    }

    /**
     * Groups a calendar month's expenses by trimmed, upper-case category name.
     * This includes historical expenses whose category choice was deleted.
     */
    private Map<String, BigDecimal> categoryTotalsForMonth(List<Expense> expenses, YearMonth month) {
        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        for (Expense expense : expenses) {
            if (YearMonth.from(expense.getPurchaseDate()).equals(month)) {
                String categoryName = expense.getCategory().getName().trim().toUpperCase(Locale.ROOT);
                categoryTotals.merge(categoryName, expense.getAmount(), BigDecimal::add);
            }
        }
        return categoryTotals;
    }

    /**
     * Adds the amounts already grouped by category, starting at zero cents.
     */
    private BigDecimal sumCategoryTotals(Map<String, BigDecimal> categoryTotals) {
        BigDecimal total = ZERO_AMOUNT;
        for (BigDecimal categoryTotal : categoryTotals.values()) {
            total = total.add(categoryTotal);
        }
        return total;
    }

    /**
     * Calculates changes for categories used in either month. With a zero
     * previous total, a nonzero current total has no percentage change.
     */
    private Map<String, BigDecimal> calculatePercentageChanges(
            Map<String, BigDecimal> currentCategoryTotals,
            Map<String, BigDecimal> previousCategoryTotals) {
        Map<String, BigDecimal> percentageChanges = new HashMap<>();
        Set<String> categoryNames = new HashSet<>(currentCategoryTotals.keySet());
        categoryNames.addAll(previousCategoryTotals.keySet());

        for (String categoryName : categoryNames) {
            BigDecimal currentTotal = currentCategoryTotals.getOrDefault(categoryName, ZERO_AMOUNT);
            BigDecimal previousTotal = previousCategoryTotals.getOrDefault(categoryName, ZERO_AMOUNT);
            BigDecimal percentageChange;
            if (previousTotal.signum() != 0) {
                percentageChange = currentTotal.subtract(previousTotal)
                        .movePointRight(2)
                        .divide(previousTotal, MathContext.DECIMAL128);
            } else {
                percentageChange = currentTotal.signum() == 0 ? BigDecimal.ZERO : null;
            }
            percentageChanges.put(categoryName, percentageChange);
        }

        return percentageChanges;
    }
}
